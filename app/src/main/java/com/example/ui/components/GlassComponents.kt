package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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

/**
 * Liquid Glass primary card surface with translucent fill, directional refraction rim,
 * top-edge specular sheen, and soft ambient accent tint.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    accentColor: Color = NeonCyan,
    isDarkTheme: Boolean = true,
    shapeRadius: Int = 22,
    enableBreathing: Boolean = false,
    pulseDurationMillis: Int = 3200,
    onClick: (() -> Unit)? = null,
    testTag: String = "glass_card",
    content: @Composable () -> Unit
) {
    val containerColor = if (isDarkTheme) {
        Color(0x8E0D172B)
    } else {
        Color(0xC2FFFFFF)
    }
    val borderBrush = if (isDarkTheme) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.36f),
                accentColor.copy(alpha = 0.28f),
                Color.White.copy(alpha = 0.12f),
                Color.White.copy(alpha = 0.05f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.98f),
                accentColor.copy(alpha = 0.26f),
                Color(0xFFCBD5E1).copy(alpha = 0.45f)
            )
        )
    }
    val topSheen = if (isDarkTheme) Color.White.copy(alpha = 0.11f) else Color.White.copy(alpha = 0.72f)
    val bottomBounce = accentColor.copy(alpha = if (isDarkTheme) 0.06f else 0.05f)
    val specularLineColor = if (isDarkTheme) Color.White.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.92f)

    val shape = RoundedCornerShape(shapeRadius.dp)
    Surface(
        modifier = modifier
            .testTag(testTag)
            .clip(shape)
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            ),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderBrush),
        tonalElevation = 0.dp,
        shadowElevation = if (isDarkTheme) 0.dp else 3.dp
    ) {
        Box(
            modifier = Modifier.drawBehind {
                // Soft vertical frosted glass refraction wash
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(topSheen, Color.Transparent, bottomBounce),
                        startY = 0f,
                        endY = size.height
                    )
                )
                // Top-left liquid specular highlight
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(topSheen, Color.Transparent),
                        center = Offset(size.width * 0.14f, 0f),
                        radius = size.width * 0.60f
                    ),
                    center = Offset(size.width * 0.14f, 0f),
                    radius = size.width * 0.60f
                )
                // Subtle top inner glass meniscus rim
                val inset = shapeRadius.dp.toPx() * 0.55f
                if (size.width > inset * 2f) {
                    drawLine(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, specularLineColor, Color.Transparent),
                            startX = inset,
                            endX = size.width - inset
                        ),
                        start = Offset(inset, 1.dp.toPx()),
                        end = Offset(size.width - inset, 1.dp.toPx()),
                        strokeWidth = 0.8.dp.toPx()
                    )
                }
            }
        ) {
            content()
        }
    }
}

/**
 * Frosted inset Liquid Glass well for telemetry strips, numeric readouts, and code snippets.
 */
@Composable
fun LiquidWell(
    modifier: Modifier = Modifier,
    isDarkTheme: Boolean = true,
    accentColor: Color = NeonCyan,
    cornerRadius: Int = 12,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit
) {
    val bgBrush = if (isDarkTheme) {
        Brush.verticalGradient(
            listOf(Color(0x9A060D1B), Color(0x7A0C1629))
        )
    } else {
        Brush.verticalGradient(
            listOf(Color(0xB8F8FAFC), Color(0x94E2E8F0))
        )
    }
    val rimColor = if (isDarkTheme) {
        accentColor.copy(alpha = 0.24f)
    } else {
        Color.White.copy(alpha = 0.85f)
    }
    val shape = RoundedCornerShape(cornerRadius.dp)

    Box(
        modifier = modifier
            .clip(shape)
            .background(bgBrush)
            .border(0.9.dp, rimColor, shape),
        contentAlignment = contentAlignment,
        content = content
    )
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
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.13f),
        border = BorderStroke(0.85.dp, color.copy(alpha = 0.34f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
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
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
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
    val boxBg = when {
        isOn -> Brush.verticalGradient(listOf(NeonCyan.copy(alpha = 0.95f), NeonCyan.copy(alpha = 0.72f)))
        isDarkTheme -> Brush.verticalGradient(listOf(Color(0x9E1E293B), Color(0x7A0F172A)))
        else -> Brush.verticalGradient(listOf(Color(0xF5FFFFFF), Color(0xD8E2E8F0)))
    }
    val borderColor = when {
        isOn -> Color.White.copy(alpha = 0.75f)
        isDarkTheme -> Color.White.copy(alpha = 0.18f)
        else -> Color(0xFFCBD5E1)
    }
    val textColor = when {
        isOn -> Color(0xFF041C24)
        isDarkTheme -> Color(0xFFE2E8F0)
        else -> Color(0xFF0F172A)
    }

    Column(
        modifier = modifier.padding(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = weight.toString(),
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            color = if (isOn) NeonCyan else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (isOn) FontWeight.Bold else FontWeight.Normal
        )

        Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .minimumInteractiveComponentSize()
                .size(width = 38.dp, height = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(boxBg)
                .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                .clickable(onClick = onToggle)
                .testTag(testTag),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = bitValue.toString(),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = textColor
            )
        }
    }
}
