package com.aistudio.kurdimotion.kxrpvz.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val KurdiMotionDarkColorScheme = darkColorScheme(
    primary = CelAmberPrimary,
    onPrimary = CelAmberOnPrimary,
    primaryContainer = CelAmberContainer,
    onPrimaryContainer = CelAmberOnContainer,
    secondary = CelCoralSecondary,
    onSecondary = CelCoralOnSecondary,
    secondaryContainer = CelCoralContainer,
    onSecondaryContainer = CelCoralOnContainer,
    tertiary = CelTealTertiary,
    onTertiary = CelTealOnTertiary,
    tertiaryContainer = CelTealContainer,
    onTertiaryContainer = CelTealOnContainer,
    background = StudioDeepBg,
    onBackground = StudioTextPrimary,
    surface = StudioSurface,
    onSurface = StudioTextPrimary,
    surfaceVariant = StudioSurfaceElevated,
    onSurfaceVariant = StudioTextSecondary,
    surfaceContainerLowest = StudioDeepBg,
    surfaceContainerLow = StudioSurface,
    surfaceContainer = StudioSurfaceElevated,
    surfaceContainerHigh = StudioSurfaceHighlight,
    outline = StudioOutline,
    outlineVariant = StudioOutline.copy(alpha = 0.55f),
    error = StudioErrorRed,
    errorContainer = StudioErrorContainer,
    onErrorContainer = StudioTextPrimary
)

private val StudioShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KurdiMotionTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = KurdiMotionDarkColorScheme,
            typography = StudioTypography,
            shapes = StudioShapes,
            content = content
        )
    }
}
