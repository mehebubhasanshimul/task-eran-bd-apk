package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CyberDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = ObsidianVoid,
    primaryContainer = SlateElevated,
    onPrimaryContainer = NeonCyan,
    secondary = ElectricBlue,
    onSecondary = IceWhite,
    secondaryContainer = SlateSurface,
    onSecondaryContainer = IceWhite,
    tertiary = CyberEmerald,
    onTertiary = ObsidianVoid,
    background = ObsidianVoid,
    onBackground = IceWhite,
    surface = SlateDeep,
    onSurface = IceWhite,
    surfaceVariant = SlateSurface,
    onSurfaceVariant = CoolSlateText,
    outline = SubtleBorder,
    error = CrimsonAlert,
    onError = IceWhite,
)

private val CyberShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun TaskEarningBDTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = CyberDarkColorScheme,
        typography = AppTypography,
        shapes = CyberShapes,
        content = content,
    )
}
