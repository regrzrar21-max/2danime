package com.example.data

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.util.Log
import com.example.BuildConfig
import com.example.model.AnimationStylePreset
import com.example.model.AspectRatioOption
import com.example.model.VeoModelOption
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

private const val TAG = "VeoVideoPipeline"
private const val GEMINI_API_BASE = "https://generativelanguage.googleapis.com/v1beta"
private const val POLL_INTERVAL_MS = 6_000L
private const val MAX_POLL_WAIT_MS = 8 * 60_000L

class VeoPipelineException(
    val userMessageKu: String,
    val technicalMessage: String? = null
) : Exception(technicalMessage ?: userMessageKu)

class VeoVideoPipelineRepository {

    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    fun hasConfiguredApiKey(): Boolean {
        val key = BuildConfig.GEMINI_API_KEY
        return key.isNotBlank() && key != "MY_GEMINI_API_KEY"
    }

    suspend fun prepareInitialFrameFile(
        context: Context,
        sourceUri: Uri,
        projectId: String
    ): File = withContext(Dispatchers.IO) {
        val clipsDir = File(context.filesDir, "kurdimotion_clips").apply { mkdirs() }
        val outFile = File(clipsDir, "${projectId}_initial_frame.jpg")
        val bitmap = context.contentResolver.openInputStream(sourceUri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        } ?: throw VeoPipelineException(
            userMessageKu = "نەتوانرا وێنەی هەڵبژێردراو بکرێتەوە.",
            technicalMessage = "Failed to decode source image Uri: $sourceUri"
        )
        val scaled = scaleBitmap(bitmap, maxEdge = 1280)
        FileOutputStream(outFile).use { fos ->
            scaled.compress(Bitmap.CompressFormat.JPEG, 92, fos)
        }
        if (scaled != bitmap) bitmap.recycle()
        scaled.recycle()
        outFile
    }

    suspend fun generateSequentialClip(
        context: Context,
        projectId: String,
        clipIndex: Int,
        totalClips: Int,
        startFrameFile: File,
        enhancedBasePrompt: String,
        clipBeatPrompt: String,
        style: AnimationStylePreset,
        veoModel: VeoModelOption,
        aspectRatio: AspectRatioOption,
        durationSeconds: Int,
        onPollProgress: (attempt: Int, elapsedSeconds: Int) -> Unit
    ): Pair<File, String> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            throw VeoPipelineException(
                userMessageKu = "کلیلی GEMINI_API_KEY لە بەشی Secrets لە AI Studio دانەنراوە. بۆ ڕێندەرکردنی ڤیدیۆ بە Veo 3.1، کلیلی API زیاد بکە.",
                technicalMessage = "Missing GEMINI_API_KEY in BuildConfig"
            )
        }

        val fullPrompt = buildClipPrompt(
            clipIndex = clipIndex,
            totalClips = totalClips,
            enhancedBasePrompt = enhancedBasePrompt,
            clipBeatPrompt = clipBeatPrompt,
            style = style
        )

        val imageBytes = startFrameFile.readBytes()
        val imageBase64 = Base64.encodeToString(imageBytes, Base64.NO_WRAP)

        val instanceObj = JSONObject().apply {
            put("prompt", fullPrompt)
            put("image", JSONObject().apply {
                put("mimeType", "image/jpeg")
                put("bytesBase64Encoded", imageBase64)
            })
        }

        val parametersObj = JSONObject().apply {
            put("aspectRatio", aspectRatio.apiValue)
            put("resolution", "720p")
            put("durationSeconds", durationSeconds)
            put("sampleCount", 1)
        }

        val requestPayload = JSONObject().apply {
            put("instances", JSONArray().put(instanceObj))
            put("parameters", parametersObj)
        }.toString()

        val startUrl = "$GEMINI_API_BASE/models/${veoModel.modelId}:predictLongRunning"
        val startRequest = Request.Builder()
            .url(startUrl)
            .addHeader("x-goog-api-key", apiKey)
            .addHeader("Content-Type", "application/json")
            .post(requestPayload.toRequestBody("application/json".toMediaType()))
            .build()

        val operationName = httpClient.newCall(startRequest).execute().use { response ->
            val bodyStr = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val apiError = parseApiErrorMessage(bodyStr) ?: "HTTP ${response.code}"
                Log.e(TAG, "Veo start failed (${response.code}): $bodyStr")
                throw VeoPipelineException(
                    userMessageKu = mapVeoHttpErrorToKurdish(response.code, apiError, veoModel),
                    technicalMessage = "HTTP ${response.code}: $apiError"
                )
            }
            val json = JSONObject(bodyStr)
            json.optString("name", "").takeIf { it.isNotBlank() }
                ?: throw VeoPipelineException(
                    userMessageKu = "وەڵامی Veo 3.1 ناونیشانی کارپێکردنی (operation name) تێدا نەبوو.",
                    technicalMessage = bodyStr
                )
        }

        val startTimeMs = System.currentTimeMillis()
        var pollAttempt = 0
        var operationResultJson: JSONObject? = null

        while (true) {
            currentCoroutineContext().ensureActive()
            val elapsedMs = System.currentTimeMillis() - startTimeMs
            if (elapsedMs > MAX_POLL_WAIT_MS) {
                throw VeoPipelineException(
                    userMessageKu = "کاتی چاوەڕوانی دروستکردنی کلیپی $clipIndex تەواو بوو.",
                    technicalMessage = "Polling timeout after ${elapsedMs / 1000}s for $operationName"
                )
            }

            pollAttempt += 1
            onPollProgress(pollAttempt, (elapsedMs / 1000L).toInt())

            val pollUrl = "$GEMINI_API_BASE/${operationName.trimStart('/')}"
            val pollRequest = Request.Builder()
                .url(pollUrl)
                .addHeader("x-goog-api-key", apiKey)
                .get()
                .build()

            val pollJson = httpClient.newCall(pollRequest).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val apiError = parseApiErrorMessage(bodyStr) ?: "HTTP ${response.code}"
                    throw VeoPipelineException(
                        userMessageKu = mapVeoHttpErrorToKurdish(response.code, apiError, veoModel),
                        technicalMessage = "Poll HTTP ${response.code}: $apiError"
                    )
                }
                JSONObject(bodyStr)
            }

            if (pollJson.optBoolean("done", false)) {
                val errorObj = pollJson.optJSONObject("error")
                if (errorObj != null) {
                    val errMsg = errorObj.optString("message", "Unknown Veo error")
                    val errCode = errorObj.optInt("code", 500)
                    throw VeoPipelineException(
                        userMessageKu = mapVeoHttpErrorToKurdish(errCode, errMsg, veoModel),
                        technicalMessage = errorObj.toString()
                    )
                }
                operationResultJson = pollJson
                break
            }

            delay(POLL_INTERVAL_MS)
        }

        val clipsDir = File(context.filesDir, "kurdimotion_clips").apply { mkdirs() }
        val clipFile = File(clipsDir, "${projectId}_clip_${clipIndex}.mp4")

        val responseObj = operationResultJson.optJSONObject("response")
            ?: throw VeoPipelineException(
                userMessageKu = "وەڵامی کۆتایی Veo بەتاڵ بوو.",
                technicalMessage = operationResultJson.toString()
            )

        val videoUri = extractVideoUri(responseObj)
        val inlineBase64 = extractInlineVideoBase64(responseObj)

        when {
            !videoUri.isNullOrBlank() -> {
                downloadMp4(videoUri, apiKey, clipFile)
            }
            !inlineBase64.isNullOrBlank() -> {
                val bytes = Base64.decode(inlineBase64, Base64.DEFAULT)
                clipFile.writeBytes(bytes)
            }
            else -> {
                throw VeoPipelineException(
                    userMessageKu = "هیچ فایلێکی MP4 لە وەڵامی Veo 3.1 نەدۆزرایەوە.",
                    technicalMessage = responseObj.toString()
                )
            }
        }

        Pair(clipFile, fullPrompt)
    }

    suspend fun extractLastFrame(
        context: Context,
        videoFile: File,
        projectId: String,
        clipIndex: Int
    ): File = withContext(Dispatchers.IO) {
        val clipsDir = File(context.filesDir, "kurdimotion_clips").apply { mkdirs() }
        val lastFrameFile = File(clipsDir, "${projectId}_clip_${clipIndex}_last_frame.jpg")

        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(videoFile.absolutePath)
            val durationMs = retriever
                .extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 8000L

            val targetTimeUs = ((durationMs - 50L).coerceAtLeast(0L)) * 1000L
            val frame = retriever.getFrameAtTime(targetTimeUs, MediaMetadataRetriever.OPTION_CLOSEST)
                ?: retriever.getFrameAtTime(targetTimeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: throw VeoPipelineException(
                    userMessageKu = "نەتوانرا کۆتا فڕەیمی کلیپی $clipIndex دەربهێندرێت بۆ بەردەوامی.",
                    technicalMessage = "MediaMetadataRetriever returned null frame for ${videoFile.name}"
                )

            val scaled = scaleBitmap(frame, maxEdge = 1280)
            FileOutputStream(lastFrameFile).use { fos ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 92, fos)
            }
            if (scaled != frame) frame.recycle()
            scaled.recycle()
            lastFrameFile
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
    }

    suspend fun saveClipToDeviceGallery(
        context: Context,
        videoFile: File,
        clipIndex: Int
    ): String = withContext(Dispatchers.IO) {
        if (!videoFile.exists()) {
            throw VeoPipelineException("فایلی کلیپی $clipIndex نەدۆزرایەوە.")
        }
        val displayName = "KurdiMotion_2D_Clip_${clipIndex}_${System.currentTimeMillis()}.mp4"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, displayName)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/KurdiMotion")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
            val itemUri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                ?: throw VeoPipelineException("نەتوانرا فایل لە گالەری دروست بکرێت.")
            resolver.openOutputStream(itemUri)?.use { out ->
                videoFile.inputStream().use { input -> input.copyTo(out) }
            } ?: throw VeoPipelineException("نەتوانرا ڤیدیۆکە بنووسرێتە گالەری.")
            values.clear()
            values.put(MediaStore.Video.Media.IS_PENDING, 0)
            resolver.update(itemUri, values, null, null)
            itemUri.toString()
        } else {
            val moviesDir = context.getExternalFilesDir(Environment.DIRECTORY_MOVIES)
                ?: File(context.filesDir, "exports").apply { mkdirs() }
            val dest = File(moviesDir, displayName)
            videoFile.copyTo(dest, overwrite = true)
            Uri.fromFile(dest).toString()
        }
    }

    private fun downloadMp4(videoUri: String, apiKey: String, destination: File) {
        val reqBuilder = Request.Builder().url(videoUri).get()
        if (videoUri.contains("generativelanguage.googleapis.com")) {
            reqBuilder.addHeader("x-goog-api-key", apiKey)
        }
        httpClient.newCall(reqBuilder.build()).execute().use { response ->
            if (!response.isSuccessful) {
                throw VeoPipelineException(
                    userMessageKu = "داگرتنی فایلی ڤیدیۆ شکستی هێنا (HTTP ${response.code}).",
                    technicalMessage = "Failed downloading $videoUri -> HTTP ${response.code}"
                )
            }
            val body = response.body ?: throw VeoPipelineException("فایلی ڤیدیۆ بەتاڵ بوو.")
            FileOutputStream(destination).use { fos ->
                body.byteStream().copyTo(fos)
            }
        }
    }

    private fun buildClipPrompt(
        clipIndex: Int,
        totalClips: Int,
        enhancedBasePrompt: String,
        clipBeatPrompt: String,
        style: AnimationStylePreset
    ): String {
        val continuityDirective = if (clipIndex == 1) {
            "OPENING CLIP (1/$totalClips): Animate directly from the provided starting image while preserving exact character design, outfit, colors, and background layout."
        } else {
            "CONTINUATION CLIP ($clipIndex/$totalClips) — STRICT VISUAL & CHARACTER CONTINUITY: Start seamlessly from the exact final frame provided. Keep the identical character face, hair, clothing, proportions, ink line weight, color palette, and environment without cuts, morphing, or style drift."
        }

        return buildString {
            appendLine(continuityDirective)
            appendLine("2D ART DIRECTION (MANDATORY): ${style.promptArtDirection}")
            appendLine("MASTER SCENE: $enhancedBasePrompt")
            appendLine("CURRENT SEGMENT ACTION: $clipBeatPrompt")
        }.trim()
    }

    private fun extractVideoUri(responseObj: JSONObject): String? {
        val genResp = responseObj.optJSONObject("generateVideoResponse")
        val samples = genResp?.optJSONArray("generatedSamples")
        if (samples != null && samples.length() > 0) {
            val uri = samples.optJSONObject(0)
                ?.optJSONObject("video")
                ?.optString("uri", "")
            if (!uri.isNullOrBlank()) return uri
        }
        val videos = responseObj.optJSONArray("videos")
        if (videos != null && videos.length() > 0) {
            val item = videos.optJSONObject(0)
            val uri = item?.optString("uri", "")?.takeIf { it.isNotBlank() }
                ?: item?.optString("gcsUri", "")?.takeIf { it.isNotBlank() }
            if (!uri.isNullOrBlank()) return uri
        }
        return null
    }

    private fun extractInlineVideoBase64(responseObj: JSONObject): String? {
        val videos = responseObj.optJSONArray("videos")
        if (videos != null && videos.length() > 0) {
            val b64 = videos.optJSONObject(0)?.optString("bytesBase64Encoded", "")
            if (!b64.isNullOrBlank()) return b64
        }
        return null
    }

    private fun parseApiErrorMessage(body: String): String? {
        return try {
            JSONObject(body).optJSONObject("error")?.optString("message")?.takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }

    private fun mapVeoHttpErrorToKurdish(
        code: Int,
        apiError: String,
        model: VeoModelOption
    ): String {
        return when (code) {
            401, 403 -> "کلیلی GEMINI_API_KEY ڕێگەپێدانی نییە یان هەڵەیە بۆ ${model.modelId}. تکایە لە Secrets پشکنینی بۆ بکە."
            404 -> "مۆدێلی ${model.modelId} لەسەر هەژمارەکەت بەردەست نییە یان لەکارخراوە. وردەکاری: $apiError"
            429 -> "سنووری داواکاری Veo 3.1 تێپەڕیوە (Quota/Rate Limit). تکایە کەمێکی تر هەوڵ بدەرەوە."
            else -> "هەڵە لە دروستکردنی ڤیدیۆ بە ${model.modelId} (کۆد $code): $apiError"
        }
    }

    private fun scaleBitmap(source: Bitmap, maxEdge: Int): Bitmap {
        val longest = maxOf(source.width, source.height)
        if (longest <= maxEdge) return source
        val scale = maxEdge.toFloat() / longest.toFloat()
        val w = (source.width * scale).toInt().coerceAtLeast(1)
        val h = (source.height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, w, h, true)
    }
}
