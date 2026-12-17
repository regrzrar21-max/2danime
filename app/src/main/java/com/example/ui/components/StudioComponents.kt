package com.aistudio.kurdimotion.kxrpvz.ui.components

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Crop169
import androidx.compose.material.icons.filled.CropPortrait
import androidx.compose.material.icons.filled.CropSquare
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.aistudio.kurdimotion.kxrpvz.R
import com.aistudio.kurdimotion.kxrpvz.model.AnimationStylePreset
import com.aistudio.kurdimotion.kxrpvz.model.AspectRatioOption
import com.aistudio.kurdimotion.kxrpvz.model.DurationPreset
import com.aistudio.kurdimotion.kxrpvz.model.EnhancedPromptPlan
import com.aistudio.kurdimotion.kxrpvz.model.VeoModelOption
import com.aistudio.kurdimotion.kxrpvz.ui.theme.CelAmberPrimary
import com.aistudio.kurdimotion.kxrpvz.ui.theme.CelCoralSecondary
import com.aistudio.kurdimotion.kxrpvz.ui.theme.CelTealTertiary
import com.aistudio.kurdimotion.kxrpvz.ui.theme.JetBrainsMonoFontFamily
import com.aistudio.kurdimotion.kxrpvz.ui.theme.SpaceGroteskFontFamily
import com.aistudio.kurdimotion.kxrpvz.ui.theme.StudioDeepBg
import com.aistudio.kurdimotion.kxrpvz.ui.theme.StudioOutline
import com.aistudio.kurdimotion.kxrpvz.ui.theme.StudioSurface
import com.aistudio.kurdimotion.kxrpvz.ui.theme.StudioSurfaceElevated
import com.aistudio.kurdimotion.kxrpvz.ui.theme.StudioSurfaceHighlight

private val ErrorRed = Color(0xFFEF5350)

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
                contentDescription = "KurdiMotion 2D Studio",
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
                        text = "ستۆدیۆی ئەنیمەیشنی ٢ ڕەهەندی بە زیرەکی دەستکرد",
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
                title = "١. وێنەی بنەڕەتی هەڵبژێرە",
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
                        contentDescription = "وێنەی هەڵبژێردراو",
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
                            text = "فرەیمی سەرەتا",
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
                        text = "گۆڕینی وێنە",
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
                                contentDescription = "هەڵبژاردنی وێنە لە گالەری",
                                tint = CelAmberPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Text(
                            text = "هەڵبژاردنی وێنە لە گالەری",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "وێنەی کارەکتەر یان دیمەنەکە باربکە بۆ دەستپێکردنی جووڵەی ٢ ڕەهەندی",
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
                title = "٢. وەسفی جووڵە بە کوردی (سۆرانی)",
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
                        text = "نموونە: کارەکتەرەکە بە هێمنی لە دارستانێکی پڕ لە گەڵای زێڕین دەڕوات، با قژ و جلەکانی دەجووڵێنێت و کامیرا بە نەرمی لەگەڵیدا دەڕوات...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                },
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = StudioSurfaceElevated,
