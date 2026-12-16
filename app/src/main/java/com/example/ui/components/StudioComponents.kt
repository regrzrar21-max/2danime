package com.example.ui.components

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Crop169
import androidx.compose.material.icons.filled.CropPortrait
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Theaters
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AnimationStylePreset
import com.example.model.AspectRatioOption
import com.example.model.DurationPreset
import com.example.model.EnhancedPromptPlan
import com.example.model.VeoModelOption
import com.example.ui.theme.CelAmberPrimary
import com.example.ui.theme.CelCoralSecondary
import com.example.ui.theme.CelTealTertiary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StudioDeepBg
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioSurfaceHighlight

@Composable
fun StudioHeroBanner(
    hasVeoApiKey: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, StudioOutline)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_studio_hero),
                contentDescription = stringResource(R.string.app_name),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                StudioDeepBg.copy(alpha = 0.25f),
                                StudioDeepBg.copy(alpha = 0.85f),
                                StudioDeepBg.copy(alpha = 0.96f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = CelAmberPrimary.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, CelAmberPrimary.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Animation,
                                contentDescription = null,
                                tint = CelAmberPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "٢ ڕەهەندی • ٣٠–٦٠+ چرکە",
                                style = MaterialTheme.typography.labelMedium,
                                color = CelAmberPrimary
                            )
                        }
                    }

                    Surface(
                        color = if (hasVeoApiKey) {
                            CelTealTertiary.copy(alpha = 0.18f)
                        } else {
                            CelCoralSecondary.copy(alpha = 0.2f)
                        },
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = if (hasVeoApiKey) Icons.Filled.CheckCircle else Icons.Filled.WarningAmber,
                                contentDescription = null,
                                tint = if (hasVeoApiKey) CelTealTertiary else CelCoralSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (hasVeoApiKey) "Veo 3.1 ئامادەیە" else "کلیلی Veo پێویستە",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (hasVeoApiKey) CelTealTertiary else CelCoralSecondary
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "KurdiMotion 2D Studio",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.studio_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun ImageUploadCard(
    selectedImageUri: Uri?,
    onPickImageClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = StudioSurface),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, StudioOutline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionHeader(
                icon = Icons.Filled.AddPhotoAlternate,
                title = stringResource(R.string.upload_section_title),
                accent = CelAmberPrimary
            )

            if (selectedImageUri != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 180.dp, max = 260.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(StudioDeepBg)
                        .border(1.dp, StudioOutline, MaterialTheme.shapes.medium)
                ) {
                    AsyncImage(
                        model = selectedImageUri,
                        contentDescription = stringResource(R.string.upload_section_title),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        color = StudioDeepBg.copy(alpha = 0.82f),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "فڕەیمی سەرەتا",
                            style = MaterialTheme.typography.labelMedium,
                            color = CelTealTertiary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                OutlinedButton(
                    onClick = onPickImageClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("pick_image_button"),
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, CelAmberPrimary.copy(alpha = 0.6f))
                ) {
                    Icon(
                        imageVector = Icons.Filled.SwapHoriz,
                        contentDescription = null,
                        tint = CelAmberPrimary
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.replace_image_cta),
                        color = CelAmberPrimary
                    )
                }
            } else {
                Surface(
                    onClick = onPickImageClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 156.dp)
                        .testTag("pick_image_button"),
                    color = StudioSurfaceElevated,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.5.dp, CelAmberPrimary.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(CelAmberPrimary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AddPhotoAlternate,
                                contentDescription = stringResource(R.string.upload_image_cta),
                                tint = CelAmberPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Text(
                            text = stringResource(R.string.upload_image_cta),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.upload_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KurdishPromptCard(
    kurdishPrompt: String,
    onKurdishPromptChanged: (String) -> Unit,
    isEnhancing: Boolean,
    streamingPreview: String,
    enhancedPlan: EnhancedPromptPlan?,
    editableEnglishPrompt: String,
    onEditableEnglishPromptChanged: (String) -> Unit,
    onEnhanceClick: () -> Unit,
    hasImage: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = StudioSurface),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, StudioOutline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionHeader(
                icon = Icons.Filled.AutoAwesome,
                title = stringResource(R.string.prompt_section_title),
                accent = CelTealTertiary
            )

            OutlinedTextField(
                value = kurdishPrompt,
                onValueChange = onKurdishPromptChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("kurdish_prompt_input"),
                minLines = 3,
                maxLines = 5,
                placeholder = {
                    Text(
                        text = stringResource(R.string.prompt_placeholder),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                },
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = StudioSurfaceElevated,
                    unfocusedContainerColor = StudioSurfaceElevated,
                    focusedBorderColor = CelTealTertiary,
                    unfocusedBorderColor = StudioOutline
                )
            )

            OutlinedButton(
                onClick = onEnhanceClick,
                enabled = hasImage && !isEnhancing,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("enhance_prompt_button"),
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(
                    1.dp,
                    if (hasImage) CelTealTertiary.copy(alpha = 0.7f) else StudioOutline
                )
            ) {
                if (isEnhancing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = CelTealTertiary
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.enhancing_prompt_label),
                        color = CelTealTertiary
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = if (hasImage) CelTealTertiary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.enhance_prompt_btn),
                        color = if (hasImage) CelTealTertiary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedVisibility(visible = isEnhancing && streamingPreview.isNotBlank()) {
                Surface(
                    color = StudioDeepBg,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, CelTealTertiary.copy(alpha = 0.4f))
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = streamingPreview.takeLast(280),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            color = CelTealTertiary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = enhancedPlan != null) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!enhancedPlan?.kurdishSummary.isNullOrBlank()) {
                        Surface(
                            color = CelTealTertiary.copy(alpha = 0.12f),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = enhancedPlan?.kurdishSummary.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp)
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.enhanced_english_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        OutlinedTextField(
                            value = editableEnglishPrompt,
                            onValueChange = onEditableEnglishPromptChanged,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("enhanced_english_prompt_input"),
                            minLines = 3,
                            maxLines = 6,
                            textStyle = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            shape = MaterialTheme.shapes.medium,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = StudioDeepBg,
                                unfocusedContainerColor = StudioDeepBg,
                                focusedBorderColor = CelAmberPrimary,
                                unfocusedBorderColor = StudioOutline
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StyleSelectorSection(
    selectedStyle: AnimationStylePreset,
    onStyleSelected: (AnimationStylePreset) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = StudioSurface),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, StudioOutline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionHeader(
                icon = Icons.Filled.ColorLens,
                title = stringResource(R.string.style_section_title),
                accent = CelCoralSecondary
            )

            AnimationStylePreset.entries.forEach { preset ->
                val isSelected = preset == selectedStyle
                val borderColor by animateColorAsState(
                    targetValue = if (isSelected) preset.accentColor else StudioOutline,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "styleBorder"
                )
                val bgColor by animateColorAsState(
                    targetValue = if (isSelected) preset.accentColor.copy(alpha = 0.14f) else StudioSurfaceElevated,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "styleBg"
                )

                val styleIcon = when (preset) {
                    AnimationStylePreset.HAND_DRAWN_ANIME -> Icons.Filled.Brush
                    AnimationStylePreset.CLASSIC_CEL_CARTOON -> Icons.Filled.Animation
                    AnimationStylePreset.STORYBOOK_2D -> Icons.Filled.MenuBook
                    AnimationStylePreset.STUDIO_CINEMATIC_2D -> Icons.Filled.Theaters
                }

                Surface(
                    onClick = { onStyleSelected(preset) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("style_${preset.name.lowercase()}"),
                    shape = MaterialTheme.shapes.medium,
                    color = bgColor,
                    border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(preset.accentColor.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = styleIcon,
                                contentDescription = preset.titleKu,
                                tint = preset.accentColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = preset.titleKu,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = preset.titleEn,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = SpaceGroteskFontFamily
                                ),
                                color = preset.accentColor
                            )
                            Text(
                                text = preset.descriptionKu,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = preset.accentColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ModelAndFormatSection(
    selectedModel: VeoModelOption,
    onModelSelected: (VeoModelOption) -> Unit,
    selectedDuration: DurationPreset,
    onDurationSelected: (DurationPreset) -> Unit,
    selectedAspectRatio: AspectRatioOption,
    onAspectRatioSelected: (AspectRatioOption) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Video Model Selector Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = StudioSurface),
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.dp, StudioOutline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(
                    icon = Icons.Filled.MovieCreation,
                    title = stringResource(R.string.model_section_title),
                    accent = CelAmberPrimary
                )

                VeoModelOption.entries.forEach { model ->
                    val isSelected = model == selectedModel
                    val accent = if (model == VeoModelOption.VEO_ULTRA) CelAmberPrimary else CelTealTertiary

                    Surface(
                        onClick = { onModelSelected(model) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("model_${model.name.lowercase()}"),
                        shape = MaterialTheme.shapes.medium,
                        color = if (isSelected) accent.copy(alpha = 0.14f) else StudioSurfaceElevated,
                        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) accent else StudioOutline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = if (model == VeoModelOption.VEO_ULTRA) Icons.Filled.HighQuality else Icons.Filled.Bolt,
                                contentDescription = model.titleKu,
                                tint = accent,
                                modifier = Modifier.size(26.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = model.titleKu,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Surface(
                                        color = accent.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = model.badgeKu,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = accent,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = model.modelId,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily
                                    ),
                                    color = accent.copy(alpha = 0.9f)
                                )
                                Text(
                                    text = model.subtitleKu,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = accent
                                )
                            }
                        }
                    }
                }
            }
        }

        // Duration & Aspect Ratio Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = StudioSurface),
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.dp, StudioOutline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SectionHeader(
                    icon = Icons.Filled.Schedule,
                    title = stringResource(R.string.duration_section_title),
                    accent = CelAmberPrimary
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DurationPreset.entries.forEach { preset ->
                        val selected = preset == selectedDuration
                        Surface(
                            onClick = { onDurationSelected(preset) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("duration_${preset.targetSeconds}"),
                            shape = MaterialTheme.shapes.medium,
                            color = if (selected) CelAmberPrimary else StudioSurfaceElevated,
                            border = BorderStroke(1.dp, if (selected) CelAmberPrimary else StudioOutline)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = preset.labelKu,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${preset.clipCount} کلیپ (${preset.totalGeneratedSeconds} چرکە)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AspectRatioOption.entries.forEach { ratio ->
                        val selected = ratio == selectedAspectRatio
                        Surface(
                            onClick = { onAspectRatioSelected(ratio) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 52.dp)
                                .testTag("aspect_${ratio.apiValue.replace(":", "_")}"),
                            shape = MaterialTheme.shapes.medium,
                            color = if (selected) CelTealTertiary.copy(alpha = 0.16f) else StudioSurfaceElevated,
                            border = BorderStroke(
                                if (selected) 1.5.dp else 1.dp,
                                if (selected) CelTealTertiary else StudioOutline
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (ratio == AspectRatioOption.LANDSCAPE_16_9) {
                                        Icons.Filled.Crop169
                                    } else {
                                        Icons.Filled.CropPortrait
                                    },
                                    contentDescription = ratio.labelKu,
                                    tint = if (selected) CelTealTertiary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = ratio.labelKu,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) CelTealTertiary else MaterialTheme.colorScheme.onSurface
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
fun GenerateActionButton(
    isBusy: Boolean,
    hasImage: Boolean,
    duration: DurationPreset,
    onGenerateClick: () -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (isBusy) {
        OutlinedButton(
            onClick = onCancelClick,
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .testTag("cancel_generation_button"),
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.5.dp, CelCoralSecondary)
        ) {
            Text(
                text = stringResource(R.string.cancel_generation_cta),
                style = MaterialTheme.typography.titleMedium,
                color = CelCoralSecondary
            )
        }
    } else {
        Button(
            onClick = onGenerateClick,
            enabled = hasImage,
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .testTag("generate_animation_button"),
            shape = MaterialTheme.shapes.large,
            colors = ButtonDefaults.buttonColors(
                containerColor = CelAmberPrimary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                disabledContainerColor = StudioSurfaceHighlight,
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        ) {
            Icon(
                imageVector = Icons.Filled.MovieCreation,
                contentDescription = null,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "${stringResource(R.string.generate_cta)} (${duration.totalGeneratedSeconds} چرکە)",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
fun SectionHeader(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    accent: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
