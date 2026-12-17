package com.aistudio.kurdimotion.kxrpvz.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aistudio.kurdimotion.kxrpvz.model.AnimationStylePreset
import com.aistudio.kurdimotion.kxrpvz.model.AspectRatioOption
import com.aistudio.kurdimotion.kxrpvz.model.DurationPreset
import com.aistudio.kurdimotion.kxrpvz.model.StudioTab
import com.aistudio.kurdimotion.kxrpvz.model.StudioUiState
import com.aistudio.kurdimotion.kxrpvz.model.VeoModelOption
import com.aistudio.kurdimotion.kxrpvz.ui.components.GenerateActionButton
import com.aistudio.kurdimotion.kxrpvz.ui.components.ImageUploadCard
import com.aistudio.kurdimotion.kxrpvz.ui.components.KurdishPromptCard
import com.aistudio.kurdimotion.kxrpvz.ui.components.ModelAndFormatSection
import com.aistudio.kurdimotion.kxrpvz.ui.components.StudioHeroBanner
import com.aistudio.kurdimotion.kxrpvz.ui.components.StyleSelectorSection
import com.aistudio.kurdimotion.kxrpvz.ui.components.VideoPlaybackPanel
import com.aistudio.kurdimotion.kxrpvz.ui.theme.CelAmberPrimary
import com.aistudio.kurdimotion.kxrpvz.ui.theme.CelTealTertiary
import com.aistudio.kurdimotion.kxrpvz.ui.theme.StudioDeepBg
import com.aistudio.kurdimotion.kxrpvz.ui.theme.StudioErrorContainer
import com.aistudio.kurdimotion.kxrpvz.ui.theme.StudioErrorRed
import com.aistudio.kurdimotion.kxrpvz.ui.theme.StudioSurface
import com.aistudio.kurdimotion.kxrpvz.viewmodel.StudioViewModel

@Composable
fun KurdiMotionApp(
    studioViewModel: StudioViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val state by studioViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                studioViewModel.onImageSelected(uri)
            }
        }
    )

    val openPhotoPicker = {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    BackHandler(enabled = state.activeTab == StudioTab.PLAYBACK) {
        studioViewModel.selectTab(StudioTab.CREATE)
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isExpandedLayout = maxWidth >= 840.dp

        if (isExpandedLayout) {
            Scaffold(
                containerColor = StudioDeepBg,
                contentWindowInsets = WindowInsets.safeDrawing
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavigationRail(
                        containerColor = StudioSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.height(16.dp))
                        NavigationRailItem(
                            selected = state.activeTab == StudioTab.CREATE,
                            onClick = { studioViewModel.selectTab(StudioTab.CREATE) },
                            icon = {
                                Icon(
                                    imageVector = if (state.activeTab == StudioTab.CREATE) {
                                        Icons.Filled.Brush
                                    } else {
                                        Icons.Outlined.Brush
                                    },
                                    contentDescription = StudioTab.CREATE.titleKu
                                )
                            },
                            label = { Text(StudioTab.CREATE.titleKu) }
                        )
                        NavigationRailItem(
                            selected = state.activeTab == StudioTab.PLAYBACK,
                            onClick = { studioViewModel.selectTab(StudioTab.PLAYBACK) },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (state.generatedClips.isNotEmpty()) {
                                            Badge(containerColor = CelAmberPrimary) {
                                                Text(state.generatedClips.size.toString())
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (state.activeTab == StudioTab.PLAYBACK) {
                                            Icons.Filled.PlayCircle
                                        } else {
                                            Icons.Outlined.PlayCircle
                                        },
                                        contentDescription = StudioTab.PLAYBACK.titleKu
                                    )
                                }
                            },
                            label = { Text(StudioTab.PLAYBACK.titleKu) }
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            FeedbackBanners(
                                errorMessage = state.errorMessageKu,
                                statusMessage = state.statusBannerKu,
                                onDismissError = studioViewModel::clearError,
                                onDismissStatus = studioViewModel::clearStatusBanner
                            )
                            StudioConfigColumn(
                                state = state,
                                hasVeoApiKey = studioViewModel.hasVeoApiKey(),
                                onPickImage = openPhotoPicker,
                                onKurdishPromptChanged = studioViewModel::onKurdishPromptChanged,
                                onEnhanceClick = { studioViewModel.enhancePromptOnly(context) },
                                onEditableEnglishPromptChanged = studioViewModel::onEditableEnglishPromptChanged,
                                onStyleSelected = studioViewModel::onStyleSelected,
                                onModelSelected = studioViewModel::onModelSelected,
                                onDurationSelected = studioViewModel::onDurationSelected,
                                onAspectRatioSelected = studioViewModel::onAspectRatioSelected,
                                onGenerateClick = { studioViewModel.startGenerationPipeline(context) },
                                onCancelClick = studioViewModel::cancelGeneration
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            VideoPlaybackPanel(
                                pipelineStage = state.pipelineStage,
                                generatedClips = state.generatedClips,
                                activeClipIndex = state.activePlaybackClipIndex,
                                playSequentially = state.playSequentially,
                                aspectRatio = state.selectedAspectRatio,
                                onSelectClip = studioViewModel::selectPlaybackClip,
                                onToggleSequential = studioViewModel::toggleSequentialMode,
                                onDownloadClip = { clip -> studioViewModel.downloadClipToGallery(context, clip) },
                                onShareClip = { clip -> studioViewModel.shareClip(context, clip) },
                                onCancelGeneration = studioViewModel::cancelGeneration
                            )
                        }
                    }
                }
            }
        } else {
            Scaffold(
                containerColor = StudioDeepBg,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    NavigationBar(containerColor = StudioSurface) {
                        NavigationBarItem(
                            selected = state.activeTab == StudioTab.CREATE,
                            onClick = { studioViewModel.selectTab(StudioTab.CREATE) },
                            modifier = Modifier.testTag("nav_studio_tab"),
                            icon = {
                                Icon(
                                    imageVector = if (state.activeTab == StudioTab.CREATE) {
                                        Icons.Filled.Brush
                                    } else {
                                        Icons.Outlined.Brush
                                    },
                                    contentDescription = StudioTab.CREATE.titleKu
                                )
                            },
                            label = { Text(StudioTab.CREATE.titleKu) }
                        )
                        NavigationBarItem(
                            selected = state.activeTab == StudioTab.PLAYBACK,
                            onClick = { studioViewModel.selectTab(StudioTab.PLAYBACK) },
                            modifier = Modifier.testTag("nav_playback_tab"),
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (state.generatedClips.isNotEmpty()) {
                                            Badge(containerColor = CelAmberPrimary) {
                                                Text(state.generatedClips.size.toString())
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (state.activeTab == StudioTab.PLAYBACK) {
                                            Icons.Filled.PlayCircle
                                        } else {
                                            Icons.Outlined.PlayCircle
                                        },
                                        contentDescription = StudioTab.PLAYBACK.titleKu
                                    )
                                }
                            },
                            label = { Text(StudioTab.PLAYBACK.titleKu) }
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(PaddingValues(horizontal = 16.dp, vertical = 14.dp)),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        FeedbackBanners(
                            errorMessage = state.errorMessageKu,
                            statusMessage = state.statusBannerKu,
                            onDismissError = studioViewModel::clearError,
                            onDismissStatus = studioViewModel::clearStatusBanner
                        )

                        when (state.activeTab) {
                            StudioTab.CREATE -> {
                                StudioConfigColumn(
                                    state = state,
                                    hasVeoApiKey = studioViewModel.hasVeoApiKey(),
                                    onPickImage = openPhotoPicker,
                                    onKurdishPromptChanged = studioViewModel::onKurdishPromptChanged,
                                    onEnhanceClick = { studioViewModel.enhancePromptOnly(context) },
                                    onEditableEnglishPromptChanged = studioViewModel::onEditableEnglishPromptChanged,
                                    onStyleSelected = studioViewModel::onStyleSelected,
                                    onModelSelected = studioViewModel::onModelSelected,
                                    onDurationSelected = studioViewModel::onDurationSelected,
                                    onAspectRatioSelected = studioViewModel::onAspectRatioSelected,
                                    onGenerateClick = { studioViewModel.startGenerationPipeline(context) },
                                    onCancelClick = studioViewModel::cancelGeneration
                                )
                            }

                            StudioTab.PLAYBACK -> {
                                VideoPlaybackPanel(
                                    pipelineStage = state.pipelineStage,
                                    generatedClips = state.generatedClips,
                                    activeClipIndex = state.activePlaybackClipIndex,
                                    playSequentially = state.playSequentially,
                                    aspectRatio = state.selectedAspectRatio,
                                    onSelectClip = studioViewModel::selectPlaybackClip,
                                    onToggleSequential = studioViewModel::toggleSequentialMode,
                                    onDownloadClip = { clip -> studioViewModel.downloadClipToGallery(context, clip) },
                                    onShareClip = { clip -> studioViewModel.shareClip(context, clip) },
                                    onCancelGeneration = studioViewModel::cancelGeneration
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioConfigColumn(
    state: StudioUiState,
    hasVeoApiKey: Boolean,
    onPickImage: () -> Unit,
    onKurdishPromptChanged: (String) -> Unit,
    onEnhanceClick: () -> Unit,
    onEditableEnglishPromptChanged: (String) -> Unit,
    onStyleSelected: (AnimationStylePreset) -> Unit,
    onModelSelected: (VeoModelOption) -> Unit,
    onDurationSelected: (DurationPreset) -> Unit,
    onAspectRatioSelected: (AspectRatioOption) -> Unit,
    onGenerateClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    StudioHeroBanner(hasVeoApiKey = hasVeoApiKey)

    ImageUploadCard(
        selectedImageUri = state.selectedImageUri,
        onPickImageClick = onPickImage
    )

    KurdishPromptCard(
        kurdishPrompt = state.kurdishPrompt,
        onKurdishPromptChanged = onKurdishPromptChanged,
        isEnhancing = state.isEnhancingOnly,
        streamingPreview = state.streamingPromptPreview,
        enhancedPlan = state.enhancedPlan,
        editableEnglishPrompt = state.editableEnglishPrompt,
        onEditableEnglishPromptChanged = onEditableEnglishPromptChanged,
        onEnhanceClick = onEnhanceClick,
        hasImage = state.selectedImageUri != null
    )

    StyleSelectorSection(
        selectedStyle = state.selectedStyle,
        onStyleSelected = onStyleSelected
    )

    ModelAndFormatSection(
        selectedModel = state.selectedModel,
        onModelSelected = onModelSelected,
        selectedDuration = state.selectedDuration,
        onDurationSelected = onDurationSelected,
        selectedAspectRatio = state.selectedAspectRatio,
        onAspectRatioSelected = onAspectRatioSelected
    )

    GenerateActionButton(
        isBusy = state.isBusy,
        hasImage = state.selectedImageUri != null,
        duration = state.selectedDuration,
        onGenerateClick = onGenerateClick,
        onCancelClick = onCancelClick
    )

    Spacer(Modifier.height(12.dp))
}

@Composable
private fun FeedbackBanners(
    errorMessage: String?,
    statusMessage: String?,
    onDismissError: () -> Unit,
    onDismissStatus: () -> Unit
) {
    AnimatedVisibility(visible = !errorMessage.isNullOrBlank()) {
        Surface(
            color = StudioErrorContainer,
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, StudioErrorRed)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = errorMessage.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismissError) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "داخستن",
                        tint = StudioErrorRed
                    )
                }
            }
        }
    }

    AnimatedVisibility(visible = !statusMessage.isNullOrBlank()) {
        Surface(
            color = CelTealTertiary.copy(alpha = 0.14f),
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, CelTealTertiary.copy(alpha = 0.6f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = statusMessage.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismissStatus) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "داخستن",
                        tint = CelTealTertiary
                    )
                }
            }
        }
    }
}
