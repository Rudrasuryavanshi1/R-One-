package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RIndiaDarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = ObsidianVoid,
    primaryContainer = GoldMuted,
    onPrimaryContainer = GoldBright,
    secondary = GoldBright,
    onSecondary = ObsidianVoid,
    secondaryContainer = ObsidianSurfaceHigh,
    onSecondaryContainer = IvoryPrimary,
    tertiary = RoseGoldLine,
    onTertiary = ObsidianVoid,
    background = ObsidianBase,
    onBackground = IvoryPrimary,
    surface = ObsidianSurface,
    onSurface = IvoryPrimary,
    surfaceVariant = ObsidianSurfaceElevated,
    onSurfaceVariant = WarmSilver,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = ObsidianBase,
    surfaceContainer = ObsidianSurface,
    surfaceContainerHigh = ObsidianSurfaceElevated,
    surfaceContainerHighest = ObsidianSurfaceHigh,
    outline = ObsidianBorder,
    outlineVariant = ColorAlpha.OutlineSoft,
    error = StatusCrimson,
    onError = IvoryPrimary,
    errorContainer = StatusCrimsonDim,
    onErrorContainer = IvoryPrimary
)

private object ColorAlpha {
    val OutlineSoft = ObsidianBorder.copy(alpha = 0.55f)
}

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RIndiaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RIndiaDarkColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
