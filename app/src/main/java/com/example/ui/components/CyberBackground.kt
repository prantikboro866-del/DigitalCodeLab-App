package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import kotlin.random.Random

@Composable
fun CyberBackground(
    modifier: Modifier = Modifier,
    isDarkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val infiniteTransition = rememberInfiniteTransition(label = "matrixRain")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 15000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    // Pre-calculate column drops
    val columns = remember {
        val chars = "01010101ABCDEXY8#_<>%*+~"
        List(14) { colIndex ->
            val speed = 0.5f + Random.nextFloat() * 0.8f
            val charList = List(16) { chars[Random.nextInt(chars.length)].toString() }
            val xFraction = (colIndex + 0.5f) / 14f
            val startOffset = Random.nextFloat()
            Triple(xFraction, speed, Pair(startOffset, charList))
        }
    }

    val baseBgColor = MaterialTheme.colorScheme.background

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseBgColor)
    ) {
        // Digital grid and subtle matrix rain canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Subtle cyber grid lines
            val gridSpacing = 40.dp.toPx()
            val gridColor = if (isDarkTheme) Color(0x0C00F0FF) else Color(0x080072CE)
            var x = 0f
            while (x < width) {
                drawLine(
                    color = gridColor,
                    start = Offset(x, 0f),
                    end = Offset(x, height),
                    strokeWidth = 1f
                )
                x += gridSpacing
            }
            var y = 0f
            while (y < height) {
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(width, y),
                    strokeWidth = 1f
                )
                y += gridSpacing
            }

            // Matrix raining code drops
            drawIntoCanvas { canvas ->
                val textPaint = android.graphics.Paint().apply {
                    color = if (isDarkTheme) {
                        android.graphics.Color.argb(45, 0, 255, 136)
                    } else {
                        android.graphics.Color.argb(35, 0, 114, 206)
                    }
                    textSize = 12.dp.toPx()
                    typeface = android.graphics.Typeface.MONOSPACE
                }

                columns.forEach { (xFraction, speed, charData) ->
                    val (startOffset, charList) = charData
                    val currentY = ((phase * speed + startOffset) % 1f) * (height + 250f) - 100f
                    val posX = xFraction * width

                    charList.forEachIndexed { idx, ch ->
                        val charY = currentY - (idx * 16.dp.toPx())
                        if (charY in -20f..(height + 20f)) {
                            // First character glows brighter
                            textPaint.alpha = if (idx == 0) (if (isDarkTheme) 90 else 60) else (if (isDarkTheme) 30 else 20)
                            canvas.nativeCanvas.drawText(ch, posX, charY, textPaint)
                        }
                    }
                }
            }

            // Radial gradient glow at top corner
            val radialCenter = Offset(width * 0.8f, 0f)
            val glowColor = if (isDarkTheme) Color(0x1A00F0FF) else Color(0x0E0072CE)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glowColor, Color.Transparent),
                    center = radialCenter,
                    radius = width * 0.7f
                ),
                center = radialCenter,
                radius = width * 0.7f
            )
        }

        // Foreground content
        content()
    }
}
