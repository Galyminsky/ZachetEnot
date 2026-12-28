package com.galyaminsky.zachetenot.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Material role adapter: reuse ENOT colours without generating tonal palettes.
// Fixed/inverse/container fallbacks are not additional design tokens.
private val EnotLightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = Surface,
    primaryContainer = Selected,
    onPrimaryContainer = Primary,
    inversePrimary = Selected,
    secondary = Secondary,
    onSecondary = TextPrimary,
    secondaryContainer = Warm,
    onSecondaryContainer = TextPrimary,
    tertiary = Accent,
    onTertiary = TextPrimary,
    tertiaryContainer = Warm,
    onTertiaryContainer = TextPrimary,
    background = Background,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary,
    surfaceVariant = Disabled,
    onSurfaceVariant = TextSecondary,
    surfaceTint = Color.Transparent,
    inverseSurface = TextPrimary,
    inverseOnSurface = Surface,
    error = Error,
    onError = Surface,
    errorContainer = ErrorContainer,
    onErrorContainer = TextPrimary,
    outline = Border,
    outlineVariant = Border,
    scrim = Scrim,
    surfaceBright = Surface,
    surfaceContainer = Surface,
    surfaceContainerHigh = Surface,
    surfaceContainerHighest = Surface,
    surfaceContainerLow = Surface,
    surfaceContainerLowest = Surface,
    surfaceDim = Background,
    primaryFixed = Selected,
    primaryFixedDim = Selected,
    onPrimaryFixed = Primary,
    onPrimaryFixedVariant = Primary,
    secondaryFixed = Warm,
    secondaryFixedDim = Warm,
    onSecondaryFixed = TextPrimary,
    onSecondaryFixedVariant = TextPrimary,
    tertiaryFixed = Warm,
    tertiaryFixedDim = Warm,
    onTertiaryFixed = TextPrimary,
    onTertiaryFixedVariant = TextPrimary,
)

/** Light-only: wallpaper and system night mode cannot change the ENOT palette. */
@Composable
fun ZachetEnotTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EnotLightColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
