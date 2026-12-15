package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CyberDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = Color(0xFF031B24),
    primaryContainer = Color(0xFF003846),
    onPrimaryContainer = NeonCyan,
    secondary = NeonGreen,
    onSecondary = Color(0xFF002210),
    secondaryContainer = Color(0xFF063B1E),
    onSecondaryContainer = NeonGreen,
    tertiary = NeonPink,
    onTertiary = Color.White,
    background = CyberBgDark,
    onBackground = TextPrimaryDark,
    surface = CyberSurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = CyberSurfaceVariantDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = CyberCardBorderDark,
    error = Color(0xFFFF5252)
)

private val CyberLightColorScheme = lightColorScheme(
    primary = TechBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E4FF),
    onPrimaryContainer = Color(0xFF001B3E),
    secondary = TechCyan,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCE8E4),
    onSecondaryContainer = Color(0xFF00201D),
    tertiary = TechPurple,
    onTertiary = Color.White,
    background = CyberBgLight,
    onBackground = TextPrimaryLight,
    surface = CyberSurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = CyberSurfaceVariantLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = CyberCardBorderLight,
    error = Color(0xFFBA1A1A)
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
