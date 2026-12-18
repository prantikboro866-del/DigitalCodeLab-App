package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CyberDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = Color(0xFF041C24),
    primaryContainer = Color(0xFF0B3242),
    onPrimaryContainer = NeonCyan,
    secondary = NeonGreen,
    onSecondary = Color(0xFF032116),
    secondaryContainer = Color(0xFF0A3628),
    onSecondaryContainer = NeonGreen,
    tertiary = NeonPink,
    onTertiary = Color(0xFF2B0718),
    background = CyberBgDark,
    onBackground = TextPrimaryDark,
    surface = CyberSurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = CyberSurfaceVariantDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = CyberCardBorderDark,
    error = Color(0xFFFB7185)
)

private val CyberLightColorScheme = lightColorScheme(
    primary = TechBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8EEFC),
    onPrimaryContainer = Color(0xFF082F49),
    secondary = TechCyan,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = Color(0xFF042F2E),
    tertiary = TechPurple,
    onTertiary = Color.White,
    background = CyberBgLight,
    onBackground = TextPrimaryLight,
    surface = CyberSurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = CyberSurfaceVariantLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = CyberCardBorderLight,
    error = Color(0xFFDC2626)
)

@Composable
fun DigitalCodeLabTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) CyberDarkColorScheme else CyberLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
