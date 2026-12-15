package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    accentColor: Color = NeonCyan,
    isDarkTheme: Boolean = true,
    shapeRadius: Int = 16,
    enableBreathing: Boolean = true,
    pulseDurationMillis: Int = 3200,
    onClick: (() -> Unit)? = null,
    testTag: String = "glass_card",
    content: @Composable () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "glassCardBreathing")
    val pulseFraction by if (enableBreathing) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = pulseDurationMillis, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulseFraction"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    // Subtle breathing dynamics
    val bgAlpha = if (isDarkTheme) (0.68f - 0.05f * pulseFraction) else (0.86f - 0.03f * pulseFraction)
    val bgColor = if (isDarkTheme) Color(0xFF0F172A).copy(alpha = bgAlpha) else Color.White.copy(alpha = bgAlpha)

    // Breathing border gradient: oscillates softly in luminosity and edge shimmer
    val borderAlphaStart = (if (isDarkTheme) 0.22f else 0.32f) + (0.35f * pulseFraction)
    val borderAlphaMid = (if (isDarkTheme) 0.10f else 0.16f) + (0.20f * pulseFraction)
    val borderAlphaEnd = (if (isDarkTheme) 0.28f else 0.38f) + (0.32f * pulseFraction)

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            accentColor.copy(alpha = borderAlphaStart),
            accentColor.copy(alpha = borderAlphaMid),
            accentColor.copy(alpha = borderAlphaEnd)
        ),
        start = Offset.Zero,
        end = Offset.Infinite
    )

    val borderWidth = if (enableBreathing) {
        (1.0f + 0.35f * pulseFraction).dp
    } else {
        1.dp
    }

    val elevation = if (enableBreathing) {
        ((if (isDarkTheme) 2f else 3f) + 2.5f * pulseFraction).dp
    } else {
        if (isDarkTheme) 2.dp else 4.dp
    }

    val ambientGlowAlpha = (if (isDarkTheme) 0.035f else 0.015f) + (0.055f * pulseFraction)
    val secondaryGlowAlpha = (if (isDarkTheme) 0.015f else 0.008f) + (0.035f * pulseFraction)

    Card(
        modifier = modifier
            .testTag(testTag)
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            )
            .drawBehind {
                if (enableBreathing) {
                    val maxDim = size.maxDimension
                    // Top-left primary ambient flare pulsing with breathing rhythm
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = ambientGlowAlpha),
                                accentColor.copy(alpha = ambientGlowAlpha * 0.35f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.12f, size.height * 0.15f),
                            radius = maxDim * 0.85f
                        )
                    )
                    // Bottom-right subtle counter flare
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = secondaryGlowAlpha),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.88f, size.height * 0.85f),
                            radius = maxDim * 0.55f
                        )
                    )
                }
            },
        shape = RoundedCornerShape(shapeRadius.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(borderWidth, borderBrush),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation)
    ) {
        content()
    }
}

@Composable
fun CyberBadge(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = NeonCyan,
    icon: ImageVector? = null
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.15f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = text,
                color = color,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
fun BitSwitch(
    bitValue: Int, // 0 or 1
    weight: Int,
    isDarkTheme: Boolean = true,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "bit_switch_$weight"
) {
    val isOn = bitValue == 1
    val activeColor = if (isOn) NeonCyan else (if (isDarkTheme) Color(0xFF334155) else Color(0xFFCBD5E1))
    val textColor by animateColorAsState(
        targetValue = if (isOn) Color.Black else (if (isDarkTheme) Color.White else Color.Black),
        animationSpec = tween(150),
        label = "bitText"
    )

    Column(
        modifier = modifier.padding(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Bit weight label
        Text(
            text = weight.toString(),
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            color = if (isOn) NeonCyan else (if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)),
            fontWeight = if (isOn) FontWeight.Bold else FontWeight.Normal
        )

        // Bit toggle button
        Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .size(width = 38.dp, height = 48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    if (isOn) {
                        Brush.verticalGradient(listOf(NeonCyan, Color(0xFF00B4D8)))
                    } else {
                        Brush.verticalGradient(
                            if (isDarkTheme) listOf(Color(0xFF1E293B), Color(0xFF0F172A))
                            else listOf(Color(0xFFF1F5F9), Color(0xFFE2E8F0))
                        )
                    }
                )
                .clickable(onClick = onToggle)
                .testTag(testTag),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = bitValue.toString(),
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
                color = textColor
            )
        }
    }
}
