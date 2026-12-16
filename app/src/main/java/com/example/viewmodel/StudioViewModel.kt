package com.example.viewmodel

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GeminiPromptEnhancer
import com.example.data.VeoPipelineException
import com.example.data.VeoVideoPipelineRepository
import com.example.model.AnimationStylePreset
import com.example.model.AspectRatioOption
import com.example.model.DurationPreset
import com.example.model.GeneratedClip
import com.example.model.PipelineStage
import com.example.model.StudioTab
import com.example.model.StudioUiState
import com.example.model.VeoModelOption
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

private const val TAG = "StudioViewModel"

class StudioViewModel(
    private val promptEnhancer: GeminiPromptEnhancer = GeminiPromptEnhancer(),
    private val veoRepository: VeoVideoPipelineRepository = VeoVideoPipelineRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudioUiState())
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    private var activePipelineJob: Job? = null

    fun hasVeoApiKey(): Boolean = veoRepository.hasConfiguredApiKey()

    fun selectTab(tab: StudioTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun onImageSelected(uri: Uri?) {
        _uiState.update {
            it.copy(
                selectedImageUri = uri,
                enhancedPlan = null
            )
        }
    }

    fun onKurdishPromptChanged(text: String) {
        _uiState.update {
            it.copy(kurdishPrompt = text)
        }
    }

    fun onEditableEnglishPromptChanged(text: String) {
        _uiState.update { it.copy(editableEnglishPrompt = text) }
    }

    fun onStyleSelected(style: AnimationStylePreset) {
        _uiState.update {
            it.copy(
                selectedStyle = style,
                enhancedPlan = null
            )
        }
    }

    fun onModelSelected(model: VeoModelOption) {
        _uiState.update { it.copy(selectedModel = model) }
    }

    fun onDurationSelected(duration: DurationPreset) {
        _uiState.update {
            it.copy(
                selectedDuration = duration,
                enhancedPlan = null
            )
        }
    }

    fun onAspectRatioSelected(aspectRatio: AspectRatioOption) {
        _uiState.update { it.copy(selectedAspectRatio = aspectRatio) }
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBannerKu = null) }
    }

    fun clearError() {
        _uiState.update {
            it.copy(
                pipelineStage = if (it.pipelineStage is PipelineStage.Error) PipelineStage.Idle else it.pipelineStage
            )
        }
    }

    private fun formatApiOrUnexpectedError(t: Throwable, fallbackKu: String): String {
        val rawMessage = t.message.orEmpty()
        val className = t::class.simpleName.orEmpty()
        val causeMessage = t.cause?.message.orEmpty()

        val isApiKeyIssue = rawMessage.contains("API key", ignoreCase = true) ||
            rawMessage.contains("InvalidAPIKey", ignoreCase = true) ||
            rawMessage.contains("API_KEY_INVALID", ignoreCase = true) ||
            className.contains("InvalidAPIKey", ignoreCase = true) ||
            causeMessage.contains("API key", ignoreCase = true)

        return if (isApiKeyIssue) {
            "کلیلی APIی ڕاستەقینە دیاری نەکراوە یان نادروستە. تکایە کلیلێکی دروستی Gemini / Firebase API دابنێ."
        } else {
            t.localizedMessage?.takeIf { it.isNotBlank() } ?: fallbackKu
        }
    }

    fun enhancePromptOnly(context: Context) {
        val state = _uiState.value
        val imageUri = state.selectedImageUri
        if (imageUri == null) {
            _uiState.update {
                it.copy(
                    pipelineStage = PipelineStage.Error(
                        "تکایە سەرەتا وێنەیەک هەڵبژێرە بۆ ئەوەی Gemini شیکاری بکات.",
                        null
                    )
                )
            }
            return
        }
        if (state.isBusy) return

        activePipelineJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isEnhancingOnly = true,
                    streamingPromptPreview = "",
                    statusBannerKu = null
                )
            }
            try {
                val plan = promptEnhancer.enhanceFor2dAnimation(
                    context = context.applicationContext,
                    imageUri = imageUri,
                    kurdishPrompt = state.kurdishPrompt,
                    style = state.selectedStyle,
                    clipCount = state.selectedDuration.clipCount,
                    onStreamProgress = { partial ->
                        _uiState.update { it.copy(streamingPromptPreview = partial) }
                    }
                )
                _uiState.update {
                    it.copy(
                        isEnhancingOnly = false,
                        streamingPromptPreview = "",
                        enhancedPlan = plan,
                        editableEnglishPrompt = plan.enhancedEnglishPrompt,
                        statusBannerKu = "پلانی ٢ ڕەهەندی ئامادەکرا و وەرگیرا بۆ ئەوەی بە سەرکەوتوویی دەقەکە بدەقە بکرێت."
                    )
                }
            } catch (e: CancellationException) {
                _uiState.update {
                    it.copy(
                        isEnhancingOnly = false,
                        streamingPromptPreview = ""
                    )
                }
                throw e
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Prompt enhancement timed out", e)
                val msg = "کاتی وەڵامدانەوەی Gemini تەواو بوو. تکایە دووبارە هەوڵ بدەرەوە."
                _uiState.update {
                    it.copy(
                        isEnhancingOnly = false,
                        streamingPromptPreview = "",
                        pipelineStage = PipelineStage.Error(msg, null)
                    )
                }
            } catch (t: Throwable) {
                Log.e(TAG, "Prompt enhancement failed", t)
                val msg = formatApiOrUnexpectedError(
                    t,
                    "باشترکردنی دەق سەرکەوتوو نەبوو."
                )
                _uiState.update {
                    it.copy(
                        isEnhancingOnly = false,
                        streamingPromptPreview = "",
                        pipelineStage = PipelineStage.Error(msg, null)
                    )
                }
            }
        }
    }

    fun startGenerationPipeline(context: Context) {
        val state = _uiState.value
        val imageUri = state.selectedImageUri
        if (imageUri == null) {
            _uiState.update {
                it.copy(
                    pipelineStage = PipelineStage.Error(
                        "تکایە سەرەتا وێنەیەک باربکە بۆ دەستپێکردنی ئەنیمەیشن.",
                        null
                    )
                )
            }
            return
        }
        if (state.isBusy) return

        val appContext = context.applicationContext
        val projectId = "km_${System.currentTimeMillis()}"

        activePipelineJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    activeTab = StudioTab.PLAYBACK,
                    pipelineStage = PipelineStage.EnhancingPrompt,
                    generatedClips = emptyList(),
                    activePlaybackClipIndex = 0,
                    statusBannerKu = null
                )
            }
            try {
                val existingPlan = state.enhancedPlan
                val plan = if (existingPlan != null && state.editableEnglishPrompt.isNotBlank()) {
                    existingPlan.copy(enhancedEnglishPrompt = state.editableEnglishPrompt.trim())
                } else {
                    promptEnhancer.enhanceFor2dAnimation(
                        context = appContext,
                        imageUri = imageUri,
                        kurdishPrompt = state.kurdishPrompt,
                        style = state.selectedStyle,
                        clipCount = state.selectedDuration.clipCount,
                        onStreamProgress = { partial ->
                            _uiState.update { it.copy(streamingPromptPreview = partial) }
                        }
                    ).also { generatedPlan ->
                        _uiState.update {
                            it.copy(
                                enhancedPlan = generatedPlan,
                                editableEnglishPrompt = generatedPlan.enhancedEnglishPrompt,
                                streamingPromptPreview = ""
                            )
                        }
                    }
                }

                var currentStartFrameFile = veoRepository.prepareInitialFrameFile(
                    context = appContext,
                    sourceUri = imageUri,
                    projectId = projectId
                )

                val totalClips = state.selectedDuration.clipCount
                val clipDuration = state.selectedDuration.clipDurationSeconds

                for (clipIndex in 1..totalClips) {
                    val beatPrompt = plan.clipBeats.getOrElse(clipIndex - 1) {
                        plan.enhancedEnglishPrompt
                    }

                    _uiState.update {
                        it.copy(
                            pipelineStage = PipelineStage.GeneratingClip(
                                clipIndex = clipIndex,
                                totalClips = totalClips,
                                pollAttempt = 1,
                                elapsedSeconds = 0
                            )
                        )
                    }

                    val (clipMp4File, promptUsed) = veoRepository.generateSequentialClip(
                        context = appContext,
                        projectId = projectId,
                        clipIndex = clipIndex,
                        totalClips = totalClips,
                        startFrameFile = currentStartFrameFile,
                        enhancedBasePrompt = plan.enhancedEnglishPrompt,
                        clipBeatPrompt = beatPrompt,
                        style = state.selectedStyle,
                        veoModel = state.selectedModel,
                        aspectRatio = state.selectedAspectRatio,
                        durationSeconds = clipDuration,
                        onPollProgress = { attempt, elapsed ->
                            _uiState.update {
                                it.copy(
                                    pipelineStage = PipelineStage.GeneratingClip(
                                        clipIndex = clipIndex,
                                        totalClips = totalClips,
                                        pollAttempt = attempt,
                                        elapsedSeconds = elapsed
                                    )
                                )
                            }
                        }
                    )

                    var extractedLastFrame: File? = null
                    if (clipIndex < totalClips) {
                        _uiState.update {
                            it.copy(
                                pipelineStage = PipelineStage.ExtractingLastFrame(
                                    clipIndex = clipIndex,
                                    totalClips = totalClips
                                )
                            )
                        }
                        extractedLastFrame = veoRepository.extractLastFrame(
                            context = appContext,
                            videoFile = clipMp4File,
                            projectId = projectId,
                            clipIndex = clipIndex
                        )
                    }

                    val generatedClip = GeneratedClip(
                        clipIndex = clipIndex,
                        totalClips = totalClips,
                        videoFilePath = clipMp4File.absolutePath,
                        durationSeconds = clipDuration,
                        startFramePath = currentStartFrameFile.absolutePath,
                        lastFramePath = extractedLastFrame?.absolutePath,
                        promptUsed = promptUsed,
                        modelUsed = state.selectedModel.modelId
                    )

                    _uiState.update { current ->
                        current.copy(generatedClips = current.generatedClips + generatedClip)
                    }

                    if (extractedLastFrame != null) {
                        currentStartFrameFile = extractedLastFrame
                    }
                }

                _uiState.update {
                    it.copy(
                        pipelineStage = PipelineStage.Completed(
                            totalClips = totalClips,
                            totalSeconds = state.selectedDuration.totalGeneratedSeconds
                        ),
                        statusBannerKu = "هەموو $totalClips کلیپەکە (${state.selectedDuration.totalGeneratedSeconds} چرکە) بە سەرکەوتوویی ئامادە کران!"
                    )
                }
            } catch (e: CancellationException) {
                _uiState.update {
                    it.copy(
                        pipelineStage = PipelineStage.Idle,
                        streamingPromptPreview = "",
                        statusBannerKu = "پرۆسەی دروستکردن وەستێنرا."
                    )
                }
                throw e
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Pipeline timed out", e)
                val msg = "کاتی پەیوەندی تەواو بوو. تکایە دووبارە هەوڵ بدەرەوە."
                _uiState.update {
                    it.copy(
                        streamingPromptPreview = "",
                        pipelineStage = PipelineStage.Error(msg, null)
                    )
                }
            } catch (e: VeoPipelineException) {
                Log.e(TAG, "Veo pipeline error: ${e.technicalMessage}", e)
                _uiState.update {
                    it.copy(
                        streamingPromptPreview = "",
                        pipelineStage = PipelineStage.Error(e.userMessageKu, null)
                    )
                }
            } catch (t: Throwable) {
                Log.e(TAG, "Unexpected pipeline failure", t)
                val msg = formatApiOrUnexpectedError(
                    t,
                    "هەڵەیەکی نەخوازراو ڕوویدا."
                )
                _uiState.update {
                    it.copy(
                        streamingPromptPreview = "",
                        pipelineStage = PipelineStage.Error(msg, null)
                    )
                }
            }
        }
    }

    fun cancelGeneration() {
        activePipelineJob?.cancel()
        activePipelineJob = null
    }

    fun selectPlaybackClip(index: Int, sequentialMode: Boolean) {
        _uiState.update {
            it.copy(
                activePlaybackClipIndex = index,
                playSequentially = sequentialMode
            )
        }
    }

    fun toggleSequentialMode(sequential: Boolean) {
        _uiState.update { it.copy(playSequentially = sequential) }
    }

    fun downloadClipToGallery(context: Context, clip: GeneratedClip) {
        viewModelScope.launch {
            try {
                val uriStr = veoRepository.saveClipToDeviceGallery(
                    context = context.applicationContext,
                    videoFile = File(clip.videoFilePath),
                    clipIndex = clip.clipIndex
                )
                _uiState.update { state ->
                    state.copy(
                        generatedClips = state.generatedClips.map {
                            if (it.clipIndex == clip.clipIndex) it.copy(savedToGalleryUri = uriStr) else it
                        },
                        statusBannerKu = "کلیپی ${clip.clipIndex} بە سەرکەوتوویی لە گالەری پاشەکەوت کرا."
                    )
                }
            } catch (t: Throwable) {
                Log.e(TAG, "Failed saving clip ${clip.clipIndex}", t)
                _uiState.update {
                    it.copy(
                        pipelineStage = PipelineStage.Error(
                            t.localizedMessage ?: "نەتوانرا کلیپەکە دابگیرێت.",
                            null
                        )
                    )
                }
            }
        }
    }

    fun shareClip(context: Context, clip: GeneratedClip) {
        try {
            val file = File(clip.videoFilePath)
            if (!file.exists()) {
                _uiState.update {
                    it.copy(
                        pipelineStage = PipelineStage.Error("فایلی ڤیدیۆ نەدۆزرایەوە.", null)
                    )
                }
                return
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "video/mp4"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(
                Intent.createChooser(shareIntent, "هاوبەشکردنی کلیپی ${clip.clipIndex}")
            )
        } catch (t: Throwable) {
            Log.e(TAG, "Failed sharing clip ${clip.clipIndex}", t)
            _uiState.update {
                it.copy(
                    pipelineStage = PipelineStage.Error(
                        t.localizedMessage ?: "نەتوانرا کلیپەکە هاوبەش بکرێت.",
                        null
                    )
                )
            }
        }
    }
}
