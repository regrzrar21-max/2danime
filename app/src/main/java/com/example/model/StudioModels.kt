package com.aistudio.kurdimotion.kxrpvz.model

import android.net.Uri

enum class StudioTab(val titleKu: String) {
    CREATE("ستۆدیۆ"),
    PLAYBACK("پەخش و کلیپەکان")
}

enum class AnimationStylePreset(
    val titleKu: String,
    val titleEn: String,
    val subtitleKu: String,
    val promptArtDirection: String
) {
    HAND_DRAWN_2D_ANIME(
        titleKu = "ئەنیمێی دەستی ٢ ڕەهەندی",
        titleEn = "Hand-Drawn 2D Anime",
        subtitleKu = "هێڵی قەڵەمی پاک، سێبەری سێڵ و جووڵەی ٢ ڕەهەندی شل",
        promptArtDirection = "Hand-drawn 2D anime art style, clean ink lineart, cel shading, fluid 2D character motion, no 3D CGI"
    ),
    CLASSIC_CEL_CARTOON(
        titleKu = "کارتۆنی کلاسیکی سێڵ-شەید",
        titleEn = "Classic Cel-Shaded Cartoon",
        subtitleKu = "هێڵی تۆخ و ڕەنگی گەش و سێبەری کلاسیکی دوو-تۆن",
        promptArtDirection = "Classic 2D cel-shaded cartoon style, bold dark outlines, vibrant flat colors, two-tone shading, expressive 2D motion"
    ),
    STORYBOOK_2D(
        titleKu = "کتێبی چیرۆکی ٢ ڕەهەندی",
        titleEn = "2D Storybook Illustration",
        subtitleKu = "نیگارکێشانی نەرمی گواش و پێنووسی ڕەنگاوڕەنگ بە ڕووکاری کاغەز",
        promptArtDirection = "2D storybook illustration style, soft gouache and colored pencil texture, paper grain feel, warm hand-crafted 2D animation"
    ),
    STUDIO_CINEMATIC_2D(
        titleKu = "سینەمای ستۆدیۆی ٢ ڕەهەندی",
        titleEn = "Studio Cinematic 2D",
        subtitleKu = "ئاستی فیلمی سینەمایی ٢ ڕەهەندی ٢٤ فرەیم بە ڕووناکی دراماتیک",
        promptArtDirection = "Cinematic 2D studio animation, 24fps hand-crafted feel, dramatic 2D lighting and depth, rich painted backgrounds"
    )
}

enum class VeoModelOption(
    val titleKu: String,
    val badgeEn: String,
    val modelId: String,
    val descriptionKu: String
) {
    VEO_3_1_ULTRA(
        titleKu = "Veo 3.1 کوالێتی زۆر بەرز",
        badgeEn = "Ultra",
        modelId = "veo-3.1-generate-preview",
        descriptionKu = "وردەکاری ناوازە، هێڵکاری پاک و جووڵەی سینەمایی ٢ ڕەهەندی (بنەڕەتی)"
    ),
    VEO_3_1_FAST(
        titleKu = "Veo 3.1 خێرا",
        badgeEn = "Fast",
        modelId = "veo-3.1-fast-generate-preview",
        descriptionKu = "خێراتر بۆ تاقیکردنەوە و ئامادەکردنی کلیپی ٢ ڕەهەندی"
    )
}

enum class DurationPreset(
    val labelKu: String,
    val clipSummaryKu: String,
    val clipCount: Int,
    val clipDurationSeconds: Int,
    val totalGeneratedSeconds: Int
) {
    SEC_30("٣٠ چرکە", "4 کلیپ (32 چرکە)", clipCount = 4, clipDurationSeconds = 8, totalGeneratedSeconds = 32),
    SEC_40("٤٠ چرکە", "5 کلیپ (40 چرکە)", clipCount = 5, clipDurationSeconds = 8, totalGeneratedSeconds = 40),
    SEC_50("٥٠ چرکە", "7 کلیپ (56 چرکە)", clipCount = 7, clipDurationSeconds = 8, totalGeneratedSeconds = 56),
    SEC_60_PLUS("+٦٠ چرکە", "8 کلیپ (64 چرکە)", clipCount = 8, clipDurationSeconds = 8, totalGeneratedSeconds = 64)
}

enum class AspectRatioOption(
    val labelKu: String,
    val ratioValue: String
) {
    LANDSCAPE_16_9("16:9 یوتیوب / ئاسۆیی", "16:9"),
    PORTRAIT_9_16("9:16 تیکتۆک / ڕیلز", "9:16"),
    PORTRAIT_4_5("4:5 فەیسبووک / ئینستاگرام", "4:5"),
    SQUARE_1_1("1:1 چوارگۆشە", "1:1"),
    CLASSIC_4_3("4:3 کلاسیکی", "4:3")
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
    val selectedStyle: AnimationStylePreset = AnimationStylePreset.HAND_DRAWN_2D_ANIME,
    val selectedModel: VeoModelOption = VeoModelOption.VEO_3_1_ULTRA,
    val selectedDuration: DurationPreset = DurationPreset.SEC_30,
    val selectedAspectRatio: AspectRatioOption = AspectRatioOption.LANDSCAPE_16_9,
    val pipelineStage: PipelineStage = PipelineStage.Idle,
    val generatedClips: List<GeneratedClip> = emptyList(),
    val activePlaybackClipIndex: Int = 0,
    val playSequentially: Boolean = true,
    val isEnhancingOnly: Boolean = false,
    val statusBannerKu: String? = null,
    val errorMessageKu: String? = null
) {
    val isBusy: Boolean
        get() = isEnhancingOnly ||
            pipelineStage is PipelineStage.EnhancingPrompt ||
            pipelineStage is PipelineStage.GeneratingClip ||
            pipelineStage is PipelineStage.ExtractingLastFrame
}
