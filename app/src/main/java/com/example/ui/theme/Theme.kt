package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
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

private val CyberLightColorScheme = lightColorScheme(
    primary = CyanDim,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6F6FF),
    onPrimaryContainer = Color(0xFF00363D),
    secondary = ElectricBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE9FF),
    onSecondaryContainer = LightTextPrimary,
    tertiary = Color(0xFF00B386),
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = Color(0xFFE8EEF5),
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    error = CrimsonAlert,
    onError = Color.White,
)

/**
 * Theme-aware semantic colors used by the shared components and screens.
 * Dark values are the existing cyber palette; light values keep the cyan
 * accent on a white background with dark text.
 */
data class AppColors(
    val background: Color,
    val surface: Color,
    val cardTop: Color,
    val cardBottom: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val border: Color,
    val isLight: Boolean,
)

val DarkAppColors = AppColors(
    background = ObsidianVoid,
    surface = SlateDeep,
    cardTop = SlateSurface,
    cardBottom = SlateDeep,
    textPrimary = IceWhite,
    textSecondary = CoolSlateText,
    border = SubtleBorder,
    isLight = false,
)

val LightAppColors = AppColors(
    background = LightBackground,
    surface = LightSurface,
    cardTop = LightCardTop,
    cardBottom = LightCardBottom,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    border = LightBorder,
    isLight = true,
)

val LocalAppColors = staticCompositionLocalOf { DarkAppColors }

private val CyberShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun TaskEarningBDTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val appColors = if (darkTheme) DarkAppColors else LightAppColors
    CompositionLocalProvider(LocalAppColors provides appColors) {
        MaterialTheme(
            colorScheme = if (darkTheme) CyberDarkColorScheme else CyberLightColorScheme,
            typography = AppTypography,
            shapes = CyberShapes,
            content = content,
        )
    }
}
