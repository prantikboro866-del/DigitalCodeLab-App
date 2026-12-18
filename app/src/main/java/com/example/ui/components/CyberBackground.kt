package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Static, zero-overhead minimalist Liquid Glass backdrop with soft layered atmospheric light fields.
 * Provides subtle color depth behind frosted glass cards while keeping 60/120fps scrolling smooth.
 */
@Composable
fun CyberBackground(
    modifier: Modifier = Modifier,
    isDarkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val baseBgColor = MaterialTheme.colorScheme.background
    val topRightGlow = if (isDarkTheme) Color(0x2222D3EE) else Color(0x2238BDF8)
    val midRightGlow = if (isDarkTheme) Color(0x1234D399) else Color(0x142DD4BF)
    val bottomLeftGlow = if (isDarkTheme) Color(0x1CA78BFA) else Color(0x1A818CF8)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseBgColor)
            .drawBehind {
                val topCenter = Offset(size.width * 0.86f, size.height * 0.08f)
                val topRadius = size.maxDimension * 0.60f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(topRightGlow, Color.Transparent),
                        center = topCenter,
                        radius = topRadius
                    ),
                    center = topCenter,
                    radius = topRadius
                )

                val midCenter = Offset(size.width * 0.92f, size.height * 0.52f)
                val midRadius = size.maxDimension * 0.45f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(midRightGlow, Color.Transparent),
                        center = midCenter,
                        radius = midRadius
                    ),
                    center = midCenter,
                    radius = midRadius
                )

                val bottomCenter = Offset(size.width * 0.14f, size.height * 0.86f)
                val bottomRadius = size.maxDimension * 0.56f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(bottomLeftGlow, Color.Transparent),
                        center = bottomCenter,
                        radius = bottomRadius
                    ),
                    center = bottomCenter,
                    radius = bottomRadius
                )
            }
    ) {
        content()
    }
}
