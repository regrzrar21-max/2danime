package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import com.example.model.AnimationStylePreset
import com.example.model.EnhancedPromptPlan
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import kotlin.math.maxOf

private const val TAG = "GeminiPromptEnhancer"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class GeminiPromptEnhancer {

    private val planSchema = Schema.obj(
        properties = mapOf(
            "enhancedEnglishPrompt" to Schema.string(
                description = "Master English 2D animation prompt describing the subject, mood, lighting, and strict 2D art direction."
            ),
            "kurdishSummary" to Schema.string(
                description = "Brief Sorani Kurdish summary explaining how the scene will be animated in 2D."
            ),
            "clipBeats" to Schema.array(
                items = Schema.string(),
                description = "Sequential English motion prompts, one per 8-second clip, ensuring continuous action and strict character/visual continuity from the end of the previous clip."
            )
        )
    )

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = planSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isInvalidApiKeyError(t: Throwable): Boolean {
        val text = buildString {
            append(t.message.orEmpty())
            append(" ")
            append(t::class.simpleName.orEmpty())
            append(" ")
            append(t.cause?.message.orEmpty())
        }
        return text.contains("API key", ignoreCase = true) ||
            text.contains("InvalidAPIKey", ignoreCase = true) ||
            text.contains("API_KEY_INVALID", ignoreCase = true)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        return try {
            withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
            withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (isInvalidApiKeyError(e)) {
                throw IllegalStateException(
                    "کلیلی APIی ڕاستەقینە دیاری نەکراوە یان نادروستە. تکایە کلیلێکی دروستی API دابنێ."
                )
            }
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
            try {
                withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
            } catch (fallbackError: Exception) {
                if (isInvalidApiKeyError(fallbackError)) {
                    throw IllegalStateException(
                        "کلیلی APIی ڕاستەقینە دیاری نەکراوە یان نادروستە. تکایە کلیلێکی دروستی API دابنێ."
                    )
                }
                throw fallbackError
            }
        }
    }

    suspend fun enhanceFor2dAnimation(
        context: Context,
        imageUri: Uri,
        kurdishPrompt: String,
        style: AnimationStylePreset,
        clipCount: Int,
        onStreamProgress: (String) -> Unit
    ): EnhancedPromptPlan {
        val scaledBitmap = loadScaledBitmap(context, imageUri, maxDimension = 1024)
            ?: throw IllegalStateException("نەتوانرا وێنەکە بخوێندرێتەوە. تکایە وێنەیەکی تر هەڵبژێرە.")

        val userActionText = kurdishPrompt.trim().ifBlank {
            "کارەکتەر و دیمەنەکەی ناو وێنەکە بە شێوازێکی نەرم و سروشتی بجووڵێنە"
        }

        val instruction = """
            You are an expert 2D animation director and Sorani Kurdish-to-English prompt engineer for Veo 3.1.
            Analyze the attached reference image carefully (character appearance, outfit, hair, colors, background, lighting, and framing).
            Translate and expand the user's Sorani Kurdish animation request into a rich, cohesive English 2D animation plan.

            Sorani Kurdish user prompt: "$userActionText"
            Selected 2D Style: "${style.titleEn}"
            Mandatory 2D Art Direction to weave into prompts: "${style.promptArtDirection}"
            Total sequential clips needed: $clipCount (each clip is 8 seconds, sequentially stitched using last-frame-to-first-frame continuity).

            Rules:
            1. Keep the exact character design, clothing, proportions, and color palette from the attached image.
            2. Strictly enforce 2D animation aesthetics: clean ink lineart, flat cel shading, expressive 2D frame-by-frame motion, NO 3D CGI, NO photorealism.
            3. In `clipBeats`, return exactly $clipCount strings. Beat 1 starts directly from the attached image. Each subsequent beat explicitly continues the motion smoothly from the exact ending pose and framing of the previous beat without scene cuts.
            4. In `kurdishSummary`, write 1-2 natural Sorani Kurdish sentences summarizing the planned 2D animation for the user.
        """.trimIndent()

        val promptContent = content {
            image(scaledBitmap)
            text(instruction)
        }

        val jsonText = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onStreamProgress(buffer.toString())
                }
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("هیچ ئەنجامێکی نەگەڕاندەوە مۆدێلی Gemini.")
        }

        val json = JSONObject(jsonText)
        val enhancedEnglish = json.getString("enhancedEnglishPrompt").trim()
        val kurdishSummary = json.optString("kurdishSummary", "").trim()
        val beatsArray = json.optJSONArray("clipBeats")
        val rawBeats = buildList {
            if (beatsArray != null) {
                for (i in 0 until beatsArray.length()) {
                    val beat = beatsArray.optString(i, "").trim()
                    if (beat.isNotEmpty()) add(beat)
                }
            }
        }

        val normalizedBeats = (0 until clipCount).map { idx ->
            rawBeats.getOrElse(idx) {
                "$enhancedEnglish - Continuation segment ${idx + 1} of $clipCount, smooth 2D animation continuation from previous frame."
            }
        }

        return EnhancedPromptPlan(
            enhancedEnglishPrompt = enhancedEnglish,
            kurdishSummary = kurdishSummary,
            clipBeats = normalizedBeats
        )
    }

    private suspend fun loadScaledBitmap(
        context: Context,
        uri: Uri,
        maxDimension: Int
    ): Bitmap? = withContext(Dispatchers.IO) {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            val original = BitmapFactory.decodeStream(stream) ?: return@use null
            val width = original.width
            val height = original.height
            val longest = maxOf(width, height)
            if (longest <= maxDimension) {
                return@use original
            }
            val scale = maxDimension.toFloat() / longest.toFloat()
            val targetW = (width * scale).toInt().coerceAtLeast(1)
            val targetH = (height * scale).toInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(original, targetW, targetH, true).also {
                if (it != original) original.recycle()
            }
        }
    }
}
