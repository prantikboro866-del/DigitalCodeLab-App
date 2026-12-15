package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CodeRepository
import com.example.data.LabScreen
import com.example.ui.components.CyberBadge
import com.example.ui.components.GlassCard
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonPurple
import com.example.ui.viewmodel.LabUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    uiState: LabUiState,
    onNavigate: (LabScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = uiState.isDarkTheme

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            // --- HERO BANNER ---
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonCyan,
                isDarkTheme = isDark,
                testTag = "hero_banner"
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CyberBadge(
                            text = "SYSTEM ONLINE // VER 2.4",
                            color = NeonGreen,
                            icon = Icons.Default.Science
                        )
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(NeonGreen)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "DIGITAL CODE LAB",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace,
                        color = if (isDark) NeonCyan else MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Understand how computers turn characters, numbers and messages into digital signals through interactive simulations.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { onNavigate(LabScreen.ROADMAP) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDark) NeonCyan else MaterialTheme.colorScheme.primary,
                                contentColor = if (isDark) Color(0xFF031B24) else Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("start_learning_button")
                        ) {
                            Text(
                                "Start Learning",
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp
                            )
                        }

                        OutlinedButton(
                            onClick = { onNavigate(LabScreen.PLAYGROUND) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("explore_simulations_button")
                        ) {
                            Text(
                                "Playground",
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // --- DASHBOARD METRICS SUMMARY ---
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonAmber,
                isDarkTheme = isDark,
                testTag = "dashboard_metrics"
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "LAB METRICS & PROGRESS",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = NeonAmber
                        )
                        Text(
                            text = "${uiState.completedTopics.size} / 8 Completed",
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    val progressFraction = uiState.completedTopics.size / 8f
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = NeonAmber,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        MetricItem(
                            label = "Quiz Score",
                            value = "${uiState.quizScore} pts",
                            color = NeonCyan
                        )
                        MetricItem(
                            label = "Answered",
                            value = "${uiState.quizTotalAnswered}",
                            color = NeonGreen
                        )
                        MetricItem(
                            label = "Accuracy",
                            value = if (uiState.quizTotalAnswered > 0) "${(uiState.quizScore / (uiState.quizTotalAnswered * 10f) * 100).toInt()}%" else "100%",
                            color = NeonPink
                        )
                    }
                }
            }
        }

        // --- SECTION HEADER ---
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = null,
                    tint = if (isDark) NeonCyan else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "SIMULATION MODULES",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onBackground,
                    letterSpacing = 0.5.sp
                )
            }
        }

        // --- SIMULATION MODULE CARDS ---
        item {
            ModuleCard(
                title = "ASCII Code Simulator",
                badge = "7-BIT ENCODING",
                description = "Convert characters and full text into Decimal, Binary, and Hexadecimal. Inspect the full standard ASCII character table.",
                icon = Icons.Default.Code,
                accentColor = NeonCyan,
                isDark = isDark,
                onExplore = { onNavigate(LabScreen.ASCII) },
                previewText = "'A' -> 65 -> 01000001 -> 0x41"
            )
        }

        item {
            ModuleCard(
                title = "BCD (Binary-Coded Decimal)",
                badge = "4-BIT NIBBLES",
                description = "Discover how calculators and clocks store each decimal digit separately using 4-bit 8421 weights instead of pure binary.",
                icon = Icons.Default.Memory,
                accentColor = NeonGreen,
                isDark = isDark,
                onExplore = { onNavigate(LabScreen.BCD) },
                previewText = "25 -> 2 (0010) + 5 (0101) = 0010 0101"
            )
        }

        item {
            ModuleCard(
                title = "Matrix Display Simulator",
                badge = "16x16 & 8x8 LED MATRIX",
                description = "Interactive 16×16 and 8×8 glowing LED displays. Draw glyphs with touch-drag, test arcade presets, and inspect live row multiplexing.",
                icon = Icons.Default.GridOn,
                accentColor = NeonPink,
                isDark = isDark,
                onExplore = { onNavigate(LabScreen.MATRIX) },
                previewText = "Row 0: 0000001111000000 (0x03C0)"
            )
        }

        item {
            ModuleCard(
                title = "Morse Code Simulator",
                badge = "PULSE MODULATION",
                description = "Type text to generate Morse pulses with real-time glowing beacon light, audible beeps, and an interactive paddle decoder.",
                icon = Icons.Default.Radio,
                accentColor = NeonAmber,
                isDark = isDark,
                onExplore = { onNavigate(LabScreen.MORSE) },
                previewText = "HELLO -> .... . .-.. .-.. ---"
            )
        }

        item {
            ModuleCard(
                title = "Binary Number Lab",
                badge = "BASE-2 CALCULATOR",
                description = "Toggle 8-bit switches to see powers of 2 (128..1) add up in real-time. Convert effortlessly between Binary, Decimal, and Hex.",
                icon = Icons.Default.Science,
                accentColor = NeonPurple,
                isDark = isDark,
                onExplore = { onNavigate(LabScreen.BINARY) },
                previewText = "[0][1][0][0][0][0][0][1] = 65"
            )
        }

        item {
            ModuleCard(
                title = "Code Playground",
                badge = "MULTI-VIEW SANDBOX",
                description = "Multi-pane laboratory to inspect inputs across ASCII, BCD, Binary bytes, Hex representation, Morse code, and LED matrix simultaneously.",
                icon = Icons.Default.Tune,
                accentColor = NeonCyan,
                isDark = isDark,
                onExplore = { onNavigate(LabScreen.PLAYGROUND) },
                previewText = "Simultaneous live signal transformations"
            )
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun MetricItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            color = color
        )
        Text(
            text = label,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ModuleCard(
    title: String,
    badge: String,
    description: String,
    icon: ImageVector,
    accentColor: Color,
    isDark: Boolean,
    onExplore: () -> Unit,
    previewText: String
) {
    val pulseDuration = 2800 + Math.abs(title.hashCode() % 800)
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        accentColor = accentColor,
        isDarkTheme = isDark,
        pulseDurationMillis = pulseDuration,
        onClick = onExplore,
        testTag = "module_card_${badge.lowercase().replace(' ', '_')}"
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(accentColor.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                CyberBadge(text = badge, color = accentColor)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = description,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Live preview code snippet box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isDark) Color(0xFF030712) else Color(0xFFE2E8F0))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = previewText,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = accentColor,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Explore Simulation",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = accentColor
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}
