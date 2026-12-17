package com.example.model

import android.net.Uri

enum class StudioTab(val titleKu: String) {
    CREATE("دروستکردن"),
    PLAYBACK("بینین و پەخش")
}

enum class AnimationStylePreset(
    val titleKu: String,
    val titleEn: String,
    val subtitleKu: String,
    val promptArtDirection: String
) {
    KURDISH_STORYBOOK(
        titleKu = "چیرۆکی کوردی ٢D",
        titleEn = "Kurdish 2D Storybook",
        subtitleKu = "هێڵی ڕوون و ڕەنگی گەرم بە شێوازی چیرۆکی کوردی",
        promptArtDirection = "2D hand-drawn Kurdish storybook illustration style, clean ink outlines, warm earthy tones, cel shading, expressive 2D character motion"
    ),
    CLASSIC_ANIME_2D(
        titleKu = "ئەنیمێی کلاسیکی ٢D",
        titleEn = "Classic 2D Anime",
        subtitleKu = "جوڵەی نەرمی ئەنیمێ و سێبەری تەختی ٢ ڕەهەندی",
        promptArtDirection = "Classic 2D cel-shaded anime art style, crisp lineart, hand-painted background, fluid 2D keyframe animation"
    ),
    INK_WATERCOLOR_2D(
        titleKu = "قەڵەم و ئاوارەنگی ٢D",
        titleEn = "2D Ink & Watercolor",
        subtitleKu = "هێڵی حبر لەگەڵ ڕەنگی ئاویی ناسک و هونەری",
        promptArtDirection = "2D ink and watercolor wash animation style, delicate linework, textured 2D background, gentle hand-drawn movement"
    ),
    COMIC_CEL_2D(
        titleKu = "کۆمیک و سێبەری تەخت",
        titleEn = "2D Comic Cel",
        subtitleKu = "کۆنتراستی دیار و شێوازی کۆمیکی ٢ ڕەهەندی",
        promptArtDirection = "Bold 2D comic book and cel animation style, strong ink contours, flat vibrant colors, dynamic 2D poses"
    )
}

enum class VeoModelOption(
    val titleKu: String,
    val modelId: String,
    val descriptionKu: String
) {
    VEO_FAST(
        titleKu = "Veo خێرا",
        modelId = "veo-3.0-fast-generate-001",
        descriptionKu = "خێراتر بۆ دروستکردنی کلیپە یەک لە دوای یەکەکان"
    ),
    VEO_STANDARD(
        titleKu = "Veo کوالێتی بەرز",
        modelId = "veo-3.0-generate-001",
        descriptionKu = "وردەکاری زیاتر بۆ دیمەنە ٢ ڕەهەندییەکان"
    )
}

enum class DurationPreset(
    val labelKu: String,
    val clipCount: Int,
    val clipDurationSeconds: Int,
    val totalGeneratedSeconds: Int
) {
    SHORT_8S("٨ چرکە (١ کلیپ)", clipCount = 1, clipDurationSeconds = 8, totalGeneratedSeconds = 8),
    MEDIUM_16S("١٦ چرکە (٢ کلیپ)", clipCount = 2, clipDurationSeconds = 8, totalGeneratedSeconds = 16),
    LONG_24S("٢٤ چرکە (٣ کلیپ)", clipCount = 3, clipDurationSeconds = 8, totalGeneratedSeconds = 24)
}

enum class AspectRatioOption(
    val label: String,
    val ratioValue: String
) {
    PORTRAIT_9_16("9:16 (تیکتۆک / ڕیلز)", "9:16"),
    LANDSCAPE_16_9("16:9 (یوتیوب / ئاسۆیی)", "16:9"),
    SQUARE_1_1("1:1 (چوارگۆشە)", "1:1")
}

data class EnhancedPromptPlan(
    val enhancedEnglishPrompt: String,
    val kurdishSummary: String,
    val clipBeats: List<String>
)

data class GeneratedClip(
    val clipIndex: Int,
    val totalClips: Int,
    val videoFilePath: String,
    val durationSeconds: Int,
    val startFramePath: String,
    val lastFramePath: String?,
    val promptUsed: String,
    val modelUsed: String,
    val savedToGalleryUri: String? = null
)

sealed interface PipelineStage {
    data object Idle : PipelineStage
    data object EnhancingPrompt : PipelineStage
    data class GeneratingClip(
        val clipIndex: Int,
        val totalClips: Int,
        val pollAttempt: Int,
        val elapsedSeconds: Int
    ) : PipelineStage

    data class ExtractingLastFrame(
        val clipIndex: Int,
        val totalClips: Int
    ) : PipelineStage

    data class Completed(
        val totalClips: Int,
        val totalSeconds: Int
    ) : PipelineStage

    data class Error(
        val messageKu: String,
        val technicalDetail: String? = null
    ) : PipelineStage
}

data class StudioUiState(
    val activeTab: StudioTab = StudioTab.CREATE,
    val selectedImageUri: Uri? = null,
    val kurdishPrompt: String = "",
    val editableEnglishPrompt: String = "",
    val streamingPromptPreview: String = "",
    val enhancedPlan: EnhancedPromptPlan? = null,
    val selectedStyle: AnimationStylePreset = AnimationStylePreset.KURDISH_STORYBOOK,
    val selectedModel: VeoModelOption = VeoModelOption.VEO_FAST,
    val selectedDuration: DurationPreset = DurationPreset.SHORT_8S,
    val selectedAspectRatio: AspectRatioOption = AspectRatioOption.PORTRAIT_9_16,
    val pipelineStage: PipelineStage = PipelineStage.Idle,
    val generatedClips: List<GeneratedClip> = emptyList(),
    val activePlaybackClipIndex: Int = 0,
    val playSequentially: Boolean = true,
    val isEnhancingOnly: Boolean = false,
    val statusBannerKu: String? = null,
    val errorMessageKu: String? = null
) {
    val isBusy: Boolean
        get() = isEnhancingOnly || pipelineStage is PipelineStage.EnhancingPrompt ||
            pipelineStage is PipelineStage.GeneratingClip ||
            pipelineStage is PipelineStage.ExtractingLastFrame
}
