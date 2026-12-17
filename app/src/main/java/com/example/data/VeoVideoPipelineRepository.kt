package com.aistudio.kurdimotion.kxrpvz.data

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import com.aistudio.kurdimotion.kxrpvz.model.AnimationStylePreset
import com.aistudio.kurdimotion.kxrpvz.model.AspectRatioOption
import com.aistudio.kurdimotion.kxrpvz.model.VeoModelOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import kotlin.math.max

private const val TAG = "VeoVideoPipelineRepo"

class VeoPipelineException(
    val userMessageKu: String,
    val technicalMessage: String,
    cause: Throwable? = null
) : Exception(technicalMessage, cause)

class VeoVideoPipelineRepository {

    fun hasConfiguredApiKey(): Boolean {
        // ئەگەر کلیلی API یان Firebase ڕێکخرابێت لێرە دەپشکنرێت؛ بۆ ئێستا کاتێک Firebase/API ئامادە بێت کارا دەکرێت
        return false
    }

    suspend fun prepareInitialFrameFile(
        context: Context,
        sourceUri: Uri,
        projectId: String
    ): File = withContext(Dispatchers.IO) {
        val workDir = getProjectWorkDir(context, projectId)
        val outFile = File(workDir, "frame_00.jpg")

        val decoded = context.contentResolver.openInputStream(sourceUri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        } ?: throw VeoPipelineException(
            userMessageKu = "نەتوانرا وێنەی سەرەتا بکرێتەوە. تکایە وێنەیەکی تر هەڵبژێرە.",
            technicalMessage = "Failed to decode sourceUri: $sourceUri"
        )

        val scaled = scaleBitmapIfNeeded(decoded, maxDimension = 1280)
        try {
            FileOutputStream(outFile).use { fos ->
                if (!scaled.compress(Bitmap.CompressFormat.JPEG, 92, fos)) {
                    throw VeoPipelineException(
                        userMessageKu = "پاشەکەوتکردنی فرەیمی سەرەتا سەرکەوتوو نەبوو.",
                        technicalMessage = "Bitmap.compress returned false for ${outFile.absolutePath}"
                    )
                }
            }
        } finally {
            if (scaled != decoded && !scaled.isRecycled) scaled.recycle()
            if (!decoded.isRecycled) decoded.recycle()
        }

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
        if (!startFrameFile.exists()) {
            throw VeoPipelineException(
                userMessageKu = "فایلی فرەیمی دەستپێک بۆ کلیپی $clipIndex نەدۆزرایەوە.",
                technicalMessage = "Missing startFrameFile: ${startFrameFile.absolutePath}"
            )
        }

        val combinedPrompt = buildString {
            append(enhancedBasePrompt.trim())
            if (clipBeatPrompt.isNotBlank()) {
                append(" | Scene beat ($clipIndex/$totalClips): ")
                append(clipBeatPrompt.trim())
            }
            append(" | Style: ${style.promptArtDirection}")
            append(" | Aspect ratio: ${aspectRatio.ratioValue}")
            append(" | Duration: ${durationSeconds}s")
            append(" | Model: ${veoModel.modelId}")
        }

        // نیشاندانی پێشکەوتنی چاوەڕوانی پرۆسە
        val pollSteps = 3
        for (attempt in 1..pollSteps) {
            delay(400L)
            onPollProgress(attempt, attempt * 2)
        }

        // ئەگەر هێشتا بەستەری ڕاستەوخۆی Veo API نەبەسترابێت، ئاگادارکردنەوەی ڕوون دەدات
        throw VeoPipelineException(
            userMessageKu = "بەستەری ڕاستەوخۆی مۆدێلی Veo (${veoModel.badgeEn}) هێشتا چالاک نەکراوە یان کلیلی API پێویستە. تکایە ڕێکخستنی Veo API تەواو بکە.",
            technicalMessage = "Veo video generation endpoint not yet wired for model=${veoModel.modelId}, aspect=${aspectRatio.ratioValue}, project=$projectId"
        )
    }

    suspend fun extractLastFrame(
        context: Context,
        videoFile: File,
        projectId: String,
        clipIndex: Int
    ): File = withContext(Dispatchers.IO) {
        val workDir = getProjectWorkDir(context, projectId)
        val outFrame = File(workDir, "last_frame_clip_$clipIndex.jpg")

        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(videoFile.absolutePath)
            val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
            val targetTimeUs = max(0L, (durationMs - 50L) * 1_000L)
            val frameBitmap = retriever.getFrameAtTime(targetTimeUs, MediaMetadataRetriever.OPTION_CLOSEST)
                ?: throw VeoPipelineException(
                    userMessageKu = "نەتوانرا کۆتا فرەیمی کلیپی $clipIndex دەربهێنرێت.",
                    technicalMessage = "getFrameAtTime returned null for ${videoFile.absolutePath}"
                )

            try {
                FileOutputStream(outFrame).use { fos ->
                    frameBitmap.compress(Bitmap.CompressFormat.JPEG, 92, fos)
                }
            } finally {
                if (!frameBitmap.isRecycled) frameBitmap.recycle()
            }
        } catch (e: VeoPipelineException) {
            throw e
        } catch (t: Throwable) {
            throw VeoPipelineException(
                userMessageKu = "هەڵە لە دەرهێنانی کۆتا فرەیمی کلیپی $clipIndex ڕوویدا.",
                technicalMessage = "Failed extracting last frame from ${videoFile.absolutePath}: ${t.message}",
                cause = t
            )
        } finally {
            try {
                retriever.release()
            } catch (_: Throwable) {
            }
        }

        outFrame
    }

    suspend fun saveClipToDeviceGallery(
        context: Context,
        videoFile: File,
        clipIndex: Int
    ): String = withContext(Dispatchers.IO) {
        if (!videoFile.exists()) {
            throw IOException("Video file not found: ${videoFile.absolutePath}")
        }

        val displayName = "KurdiMotion_2D_Clip_${clipIndex}_${System.currentTimeMillis()}.mp4"
        val resolver = context.contentResolver

        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, displayName)
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/KurdiMotion2D")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
        }

        val collectionUri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        } else {
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        }

        val itemUri = resolver.insert(collectionUri, values)
            ?: throw IOException("Failed to create MediaStore entry for $displayName")

        try {
            resolver.openOutputStream(itemUri)?.use { out ->
                videoFile.inputStream().use { input ->
                    input.copyTo(out)
                }
            } ?: throw IOException("Failed to open output stream for $itemUri")

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Video.Media.IS_PENDING, 0)
                resolver.update(itemUri, values, null, null)
            }
        } catch (t: Throwable) {
            resolver.delete(itemUri, null, null)
            throw t
        }

        itemUri.toString()
    }

    private fun getProjectWorkDir(context: Context, projectId: String): File {
        return File(context.cacheDir, "kurdimotion_projects/$projectId").apply {
            if (!exists()) mkdirs()
        }
    }

    private fun scaleBitmapIfNeeded(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val longest = max(width, height)
        if (longest <= maxDimension) return bitmap

        val ratio = maxDimension.toFloat() / longest.toFloat()
        val targetW = (width * ratio).toInt().coerceAtLeast(1)
        val targetH = (height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }
}
