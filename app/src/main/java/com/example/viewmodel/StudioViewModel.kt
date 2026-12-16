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
                enhancedPlan = null,
                errorMessageKu = null
            )
        }
    }

    fun onKurdishPromptChanged(text: String) {
        _uiState.update {
            it.copy(
                kurdishPrompt = text,
                errorMessageKu = null
            )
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
                errorMessageKu = null,
                pipelineStage = if (it.pipelineStage is PipelineStage.Error) PipelineStage.
