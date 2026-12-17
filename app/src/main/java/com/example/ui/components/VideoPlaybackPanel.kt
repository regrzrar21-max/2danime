package com.aistudio.kurdimotion.kxrpvz.ui.components

import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.aistudio.kurdimotion.kxrpvz.R
import com.aistudio.kurdimotion.kxrpvz.model.AspectRatioOption
import com.aistudio.kurdimotion.kxrpvz.model.GeneratedClip
import com.aistudio.kurdimotion.kxrpvz.model.PipelineStage
import com.aistudio.kurdimotion.kxrpvz.ui.theme.CelAmberPrimary
import com.aistudio.kurdimotion.kxrpvz.ui.theme.CelCoralSecondary
import com.aistudio.kurdimotion.kxrpvz.ui.theme.CelTealTertiary
import com.aistudio.kurdimotion.kxrpvz.ui.theme.JetBrainsMonoFontFamily
import com.aistudio.kurdimotion.kxrpvz.ui.theme.StudioDeepBg
import com.aistudio.kurdimotion.kxrpvz.ui.theme.StudioOutline
import com.aistudio.kurdimotion.kxrpvz.ui.theme.StudioSurface
import com.aistudio.kurdimotion.kxrpvz.ui.theme.StudioSurfaceElevated
import java.io.File

private val ErrorRed = Color(0xFFEF5350)
private val ErrorContainer = Color(0xFF2E1518)

private fun AspectRatioOption.toComposeAspectRatio(): Float {
    return when (this) {
        AspectRatioOption.LANDSCAPE_16_9 -> 16f / 9f
        AspectRatioOption.PORTRAIT_9_16 -> 9f / 16f
        AspectRatioOption.PORTRAIT_4_5 -> 4f / 5f
        AspectRatioOption.SQUARE_1_1 -> 1f
        AspectRatioOption.CLASSIC_4_3 -> 4f / 3f
    }
}

@Composable
fun VideoPlaybackPanel(
    pipelineStage: PipelineStage,
    generatedClips: List<GeneratedClip>,
    activeClipIndex: Int,
    playSequentially: Boolean,
    aspectRatio: AspectRatioOption,
    onSelectClip: (Int, Boolean) -> Unit,
    onToggleSequential: (Boolean) -> Unit,
    onDownloadClip: (GeneratedClip) -> Unit,
    onShareClip: (GeneratedClip) -> Unit,
    onCancelGeneration: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        PipelineProgressCard(
            stage = pipelineStage,
            completedClips = generatedClips.size,
            onCancelClick = onCancelGeneration
        )

        if (generatedClips.isNotEmpty()) {
            SequentialExoPlayerCard(
                clips = generatedClips,
                activeClipIndex = activeClipIndex,
                playSequentially = playSequentially,
                aspectRatio = aspectRatio,
                onActiveClipChanged = { idx -> onSelectClip(idx, playSequentially) },
                onToggleSequential = onToggleSequential
            )

            Text(
                text = "زنجیرەی کلیپە ٢ ڕەهەندییەکان (${generatedClips.size} کلیپ)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            generatedClips.forEachIndexed { idx, clip ->
                ClipContinuityCard(
                    clip = clip,
                    isPlaying = idx == activeClipIndex,
                    onPlayClick = { onSelectClip(idx, playSequentially) },
                    onDownloadClick = { onDownloadClip(clip) },
                    onShareClick = { onShareClip(clip) }
                )
            }
        } else if (pipelineStage is PipelineStage.Idle) {
            PlaybackEmptyState()
        }
    }
}

@Composable
fun PipelineProgressCard(
    stage: PipelineStage,
    completedClips: Int,
    onCancelClick: () -> Unit
) {
    if (stage is PipelineStage.Idle) return

    val (title, subtitle, accent, progressFraction, showSpinner) = when (stage) {
        PipelineStage.EnhancingPrompt -> Tuple5(
            "باشترکردنی دەق بە Gemini",
            "وەرگێڕانی داواکارییە کوردییەکە بۆ پلان و هێڵکاری ٢ ڕەهەندی...",
            CelTealTertiary,
            0.12f,
            true
        )
        is PipelineStage.GeneratingClip -> {
            val base = (stage.clipIndex - 1).toFloat() / stage.totalClips.toFloat()
            val slice = 1f / stage.totalClips.toFloat()
            val anim = (stage.elapsedSeconds.coerceAtMost(90) / 90f) * slice * 0.85f
            Tuple5(
                "ڕێندەرکردنی کلیپی ${stage.clipIndex} لە ${stage.totalClips}",
                "پشکنینی ژمارە ${stage.pollAttempt} • کاتی تێپەڕبوو: ${stage.elapsedSeconds} چرکە",
                CelAmberPrimary,
                (base + anim).coerceIn(0.05f, 0.98f),
                true
            )
        }
        is PipelineStage.ExtractingLastFrame -> Tuple5(
            "دەرهێنانی کۆتا فڕەیم (کلیپی ${stage.clipIndex})",
            "ئامادەکردنی کۆتا وێنە وەک فڕەیمی سەرەتا بۆ کلیپی داهاتوو بەبێ پچڕان...",
            CelTealTertiary,
            stage.clipIndex.toFloat() / stage.totalClips.toFloat(),
            true
        )
        is PipelineStage.Completed -> Tuple5(
            "تەواو بوو! ${stage.totalClips} کلیپ (${stage.totalSeconds} چرکە)",
            "هەموو کلیپەکان بە بەردەوامی وێنە-بە-وێنە ئامادەکران بۆ پەخش و داگرتن.",
            CelTealTertiary,
            1f,
            false
        )
        is PipelineStage.Error -> Tuple5(
            "پڕۆسە وەستا",
            stage.messageKu,
            ErrorRed,
            0f,
            false
        )
        PipelineStage.Idle -> Tuple5("", "", CelAmberPrimary, 0f, false)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pipeline_progress_card"),
        colors = CardDefaults.cardColors(
            containerColor = if (stage is PipelineStage.Error) ErrorContainer else StudioSurface
        ),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (showSpinner) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.5.dp,
                        color = accent
                    )
                } else {
                    Icon(
                        imageVector = if (stage is PipelineStage.Error) {
                            Icons.Filled.ErrorOutline
                        } else {
                            Icons.Filled.CheckCircle
                        },
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (completedClips > 0 && showSpinner) {
                    Surface(
                        color = accent.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = "$completedClips ئامادەیە",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (stage !is PipelineStage.Error) {
                LinearProgressIndicator(
                    progress = { progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = accent,
                    trackColor = StudioSurfaceElevated
                )
            }

            if (stage is PipelineStage.Error && !stage.technicalDetail.isNullOrBlank()) {
                Text(
                    text = stage.technicalDetail,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (showSpinner) {
                OutlinedButton(
                    onClick = onCancelClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("progress_cancel_button"),
                    border = BorderStroke(1.dp, CelCoralSecondary.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = "وەستاندنی پرۆسە",
                        color = CelCoralSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun SequentialExoPlayerCard(
    clips: List<GeneratedClip>,
    activeClipIndex: Int,
    playSequentially: Boolean,
    aspectRatio: AspectRatioOption,
    onActiveClipChanged: (Int) -> Unit,
    onToggleSequential: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val safeIndex = activeClipIndex.coerceIn(0, (clips.size - 1).coerceAtLeast(0))
    var currentMediaIndex by remember { mutableIntStateOf(safeIndex) }

    val exoPlayer = remember(context) {
        ExoPlayer.Builder(context).build()
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                val idx = exoPlayer.currentMediaItemIndex
                if (idx in clips.indices) {
                    currentMediaIndex = idx
                    onActiveClipChanged(idx)
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    val playlistSignature = clips.joinToString("|") { it.videoFilePath }
    LaunchedEffect(playlistSignature, playSequentially) {
        val items = clips.map { MediaItem.fromUri(Uri.fromFile(File(it.videoFilePath))) }
        val startIdx = safeIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0))
        exoPlayer.setMediaItems(items, startIdx, 0L)
        exoPlayer.repeatMode = if (playSequentially) Player.REPEAT_MODE_ALL else Player.REPEAT_MODE_ONE
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    LaunchedEffect(safeIndex) {
        if (exoPlayer.currentMediaItemIndex != safeIndex && safeIndex in clips.indices) {
            exoPlayer.seekToDefaultPosition(safeIndex)
            exoPlayer.playWhenReady = true
            currentMediaIndex = safeIndex
        }
    }

    val isPortrait = aspectRatio == AspectRatioOption.PORTRAIT_9_16 || aspectRatio == AspectRatioOption.PORTRAIT_4_5
    val composeRatio = aspectRatio.toComposeAspectRatio()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("exo_player_card"),
        colors = CardDefaults.cardColors(containerColor = StudioSurface),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, CelAmberPrimary.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlaylistPlay,
                        contentDescription = null,
                        tint = CelAmberPrimary
                    )
                    Text(
                        text = "پەخشکردنی کلیپی ${currentMediaIndex + 1} لە ${clips.size}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = {
                            val prev = (currentMediaIndex - 1).coerceAtLeast(0)
                            onActiveClipChanged(prev)
                        },
                        enabled = currentMediaIndex > 0,
                        modifier = Modifier.testTag("player_prev_clip")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipPrevious,
                            contentDescription = "کلیپی پێشوو"
                        )
                    }
                    IconButton(
                        onClick = {
                            val next = (currentMediaIndex + 1).coerceAtMost(clips.lastIndex)
                            onActiveClipChanged(next)
                        },
                        enabled = currentMediaIndex < clips.lastIndex,
                        modifier = Modifier.testTag("player_next_clip")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipNext,
                            contentDescription = "کلیپی داهاتوو"
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (isPortrait) Modifier.heightIn(max = 420.dp) else Modifier)
                    .aspectRatio(composeRatio, matchHeightConstraintsFirst = isPortrait)
                    .clip(MaterialTheme.shapes.medium)
                    .background(StudioDeepBg)
                    .border(1.dp, StudioOutline, MaterialTheme.shapes.medium),
                contentAlignment = Alignment.Center
            ) {
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            player = exoPlayer
                            useController = true
                            layoutParams = FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        }
                    },
                    update = { playerView ->
                        if (playerView.player !== exoPlayer) {
                            playerView.player = exoPlayer
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "پەخشی یەک لە دوای یەک بەبێ وەستان",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Switch(
                    checked = playSequentially,
                    onCheckedChange = onToggleSequential,
                    modifier = Modifier.testTag("sequential_playback_switch")
                )
            }
        }
    }
}

@Composable
fun ClipContinuityCard(
    clip: GeneratedClip,
    isPlaying: Boolean,
    onPlayClick: () -> Unit,
    onDownloadClick: () -> Unit,
    onShareClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("clip_card_${clip.clipIndex}"),
        colors = CardDefaults.cardColors(
            containerColor = if (isPlaying) CelAmberPrimary.copy(alpha = 0.09f) else StudioSurface
        ),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(
            if (isPlaying) 1.5.dp else 1.dp,
            if (isPlaying) CelAmberPrimary else StudioOutline
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = if (isPlaying) CelAmberPrimary else StudioSurfaceElevated,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "کلیپی ${clip.clipIndex}",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isPlaying) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = "${clip.durationSeconds} چرکە • ${clip.modelUsed}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onPlayClick,
                    modifier = Modifier.testTag("play_clip_${clip.clipIndex}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "پەخشکردنی کلیپی ${clip.clipIndex}",
                        tint = CelAmberPrimary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FrameThumb(
                    filePath = clip.startFramePath,
                    label = if (clip.clipIndex == 1) "وێنەی سەرەتا" else "فرەیمی بەردەوام",
                    modifier = Modifier.weight(1f)
                )

                if (clip.lastFramePath != null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = CelTealTertiary,
                            modifier = Modifier.size(20.dp)
                        )
                        Icon(
                            imageVector = Icons.Filled.Link,
                            contentDescription = "بەردەوامی وێنە",
                            tint = CelTealTertiary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    FrameThumb(
                        filePath = clip.lastFramePath,
                        label = "کۆتا فرەیم -> کلیپی ${clip.clipIndex + 1}",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onDownloadClick,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("download_clip_${clip.clipIndex}"),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (clip.savedToGalleryUri != null) CelTealTertiary else CelAmberPrimary,
                        contentColor = StudioDeepBg
                    )
                ) {
                    Icon(
                        imageVector = if (clip.savedToGalleryUri != null) Icons.Filled.CheckCircle else Icons.Filled.Download,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (clip.savedToGalleryUri != null) "پاشەکەوتکرا" else "داگرتنی MP4",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                OutlinedButton(
                    onClick = onShareClick,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("share_clip_${clip.clipIndex}"),
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, StudioOutline)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = "هاوبەشکردن",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(text = "هاوبەشکردن")
                }
            }
        }
    }
}

@Composable
private fun FrameThumb(
    filePath: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(StudioDeepBg)
                .border(1.dp, StudioOutline, RoundedCornerShape(10.dp))
        ) {
            AsyncImage(
                model = File(filePath),
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun PlaybackEmptyState() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = StudioSurface),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, StudioOutline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_studio_hero),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(MaterialTheme.shapes.medium)
            )
            Icon(
                imageVector = Icons.Filled.Movie,
                contentDescription = null,
                tint = CelAmberPrimary,
                modifier = Modifier.size(34.dp)
            )
            Text(
                text = "هێشتا هیچ کلیپێک دروست نەکراوە",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "لە بەشی ستۆدیۆ وێنە و وەسفەکەت دابنێ و کلیپە ٢ ڕەهەندییەکان دروست بکە.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private data class Tuple5<A, B, C, D, E>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E
)
