package com.example.model

import android.net.Uri
import androidx.compose.ui.graphics.Color

enum class VeoModelOption(
    val modelId: String,
    val titleKu: String,
    val subtitleKu: String,
    val badgeKu: String
) {
    VEO_ULTRA(
        modelId = "veo-3.1-generate-preview",
        titleKu = "Veo 3.1 کوالێتی زۆر بەرز",
        subtitleKu = "وردەکاری ناوازە، هێڵکاری پاک و جووڵەی سینەمایی ٢ ڕەهەندی (بنەڕەتی)",
        badgeKu = "Ultra"
    ),
    VEO_FAST(
        modelId = "veo-3.1-fast-generate-preview",
        titleKu = "Veo 3.1 خێرا",
        subtitleKu = "ڕێندەری خێراتر بۆ تاقیکردنەوە و ئامادەکردنی کلیپی ٢ ڕەهەندی",
        badgeKu = "Fast"
    )
}

enum class AnimationStylePreset(
    val titleKu: String,
    val titleEn: String,
    val descriptionKu: String,
    val promptArtDirection: String,
    val accentColor: Color
) {
    HAND_DRAWN_ANIME(
        titleKu = "ئەنیمیی دەستی ٢ ڕەهەندی",
        titleEn = "Hand-Drawn 2D Anime",
        descriptionKu = "هێڵی قەڵەمی پاک، سێبەری سێڵ و جووڵەی ٢ ڕەهەندی شل",
        promptArtDirection = "Hand-drawn 2D anime animation, crisp ink lineart, Studio Ghibli & Makoto Shinkai inspired flat cel shading, painted gouache 2D backgrounds, expressive frame-by-frame 2D sakuga motion, strictly flat 2D animation, NO 3D CGI, NO 3D render, NO photorealism.",
        accentColor = Color(0xFFF7B733)
    ),
    CLASSIC_CEL_CARTOON(
        titleKu = "کارتۆنی کلاسیکی سێڵ-شەید",
        titleEn = "Classic Cel-Shaded Cartoon",
        descriptionKu = "هێڵی تۆخ و ڕەنگی گەش و سێبەری کلاسیکی دوو-تۆن",
        promptArtDirection = "Classic 1990s hand-inked cel-shaded 2D cartoon animation, bold clean outlines, flat vibrant color fills, crisp two-tone cel shadows, expressive squash-and-stretch 2D keyframe animation, strictly flat 2D cel animation, NO 3D CGI, NO volumetric 3D shading.",
        accentColor = Color(0xFFFF6B5B)
    ),
    STORYBOOK_2D(
        titleKu = "کتێبی چیرۆکی ٢ ڕەهەندی",
        titleEn = "2D Storybook Illustration",
        descriptionKu = "نیگارکێشانی نەرمی گواش و پێنووسی ڕەنگاوڕەنگ بە ڕووکاری کاغەز",
        promptArtDirection = "2D illustrated children's storybook animation, soft watercolor & gouache brush textures, charming hand-crafted ink outlines, layered 2D illustrated depth, warm atmospheric lighting, strictly 2D illustrated animation, NO 3D CGI, NO plastic textures.",
        accentColor = Color(0xFF36D6C3)
    ),
    STUDIO_CINEMATIC_2D(
        titleKu = "سینەمای ستۆدیۆی ٢ ڕەهەندی",
        titleEn = "Studio Cinematic 2D",
        descriptionKu = "ئاستی فیلمی سینەمایی ٢ ڕەهەندی ٢٤ فڕەیم بە ڕووناکی دراماتیک",
        promptArtDirection = "Theatrical feature-film 2D animation, ultra-clean variable-weight ink lineart, dramatic rim-lit flat cel shading, fluid 24fps hand-drawn 2D camera pan and character acting, strictly 2D traditional animation, NO 3D CGI, NO photorealistic render.",
        accentColor = Color(0xFF9B8CFF)
    )
}

enum class DurationPreset(
    val labelKu: String,
    val targetSeconds: Int,
    val clipCount: Int,
    val clipDurationSeconds: Int = 8
) {
    SEC_30(labelKu = "٣٠ چرکە", targetSeconds = 30, clipCount = 4),
    SEC_40(labelKu = "٤٠ چرکە", targetSeconds = 40, clipCount = 5),
    SEC_50(labelKu = "٥٠ چرکە", targetSeconds = 50, clipCount = 7),
    SEC_60_PLUS(labelKu = "٦٠+ چرکە", targetSeconds = 64, clipCount = 8);

    val totalGeneratedSeconds: Int
        get() = clipCount * clipDurationSeconds
}

enum class AspectRatioOption(
    val apiValue: String,
    val labelKu: String,
    val ratioFloat: Float
) {
    LANDSCAPE_16_9(apiValue = "16:9", labelKu = "16:9 ئاسۆیی", ratioFloat = 16f / 9f),
    PORTRAIT_9_16(apiValue = "9:16", labelKu = "9:16 ستوونی", ratioFloat = 9f / 16f)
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
    data class ExtractingLastFrame(val clipIndex: Int, val totalClips: Int) : PipelineStage
    data class Completed(val totalClips: Int, val totalSeconds: Int) : PipelineStage
    data class Error(val messageKu: String, val technicalDetails: String? = null) : PipelineStage
}

enum class StudioTab {
    STUDIO,
    PLAYBACK
}

data class StudioUiState(
    val activeTab: StudioTab = StudioTab.STUDIO,
    val selectedImageUri: Uri? = null,
    val kurdishPrompt: String = "",
    val selectedStyle: AnimationStylePreset = AnimationStylePreset.HAND_DRAWN_ANIME,
    val selectedModel: VeoModelOption = VeoModelOption.VEO_ULTRA,
    val selectedDuration: DurationPreset = DurationPreset.SEC_30,
    val selectedAspectRatio: AspectRatioOption = AspectRatioOption.LANDSCAPE_16_9,
    val isEnhancingOnly: Boolean = false,
    val streamingPromptPreview: String = "",
    val enhancedPlan: EnhancedPromptPlan? = null,
    val editableEnglishPrompt: String = "",
    val pipelineStage: PipelineStage = PipelineStage.Idle,
    val generatedClips: List<GeneratedClip> = emptyList(),
    val activePlaybackClipIndex: Int = 0,
    val playSequentially: Boolean = true,
    val statusBannerKu: String? = null,
    val errorMessageKu: String? = null
) {
    val isBusy: Boolean
        get() = isEnhancingOnly ||
            pipelineStage is PipelineStage.EnhancingPrompt ||
            pipelineStage is PipelineStage.GeneratingClip ||
            pipelineStage is PipelineStage.ExtractingLastFrame
}
