package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AiLabTab
import com.example.data.LabScreen
import com.example.data.TranslationCategory
import com.example.ui.components.GlassCard
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonPurple
import com.example.ui.viewmodel.LabUiState

@Composable
fun HomeScreen(
    uiState: LabUiState,
    onNavigate: (LabScreen) -> Unit,
    onOpenAiTab: (AiLabTab) -> Unit = { onNavigate(LabScreen.AI_LAB) },
    onOpenTranslationTest: (TranslationCategory) -> Unit = { onNavigate(LabScreen.QUIZ) },
    modifier: Modifier = Modifier
) {
    val isDark = uiState.isDarkTheme

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // --- CLEAN MINIMAL HERO ---
        item(key = "hero") {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonCyan,
                isDarkTheme = isDark,
                testTag = "hero_banner"
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "DIGITAL CODE LAB",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace,
                        color = if (isDark) NeonCyan else MaterialTheme.colorScheme.primary,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "Explore how computers encode characters, numbers, and signals.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 19.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onNavigate(LabScreen.ROADMAP) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDark) NeonCyan else MaterialTheme.colorScheme.primary,
                                contentColor = if (isDark) Color(0xFF041C24) else Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("start_learning_button")
                        ) {
                            Text(
                                text = "Roadmap",
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp
                            )
                        }

                        OutlinedButton(
                            onClick = { onNavigate(LabScreen.PLAYGROUND) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("explore_simulations_button")
                        ) {
                            Text(
                                text = "Playground",
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // --- COMPACT PROGRESS STRIP ---
        item(key = "metrics") {
            val progressFraction = uiState.completedTopics.size / 8f
            val accuracy = if (uiState.quizTotalAnswered > 0) {
                ((uiState.quizTotalCorrect.toFloat() / uiState.quizTotalAnswered) * 100).toInt().coerceIn(0, 100)
            } else 100

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonAmber,
                isDarkTheme = isDark,
                testTag = "dashboard_metrics"
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MetricItem(label = "MODULES", value = "${uiState.completedTopics.size}/8", color = NeonAmber)
                        MetricItem(label = "SCORE", value = "${uiState.quizScore} pts", color = NeonCyan)
                        MetricItem(label = "ANSWERED", value = "${uiState.quizTotalAnswered}", color = NeonGreen)
                        MetricItem(label = "ACCURACY", value = "$accuracy%", color = NeonPink)
                    }
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = NeonAmber,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }

        // --- TRANSLATION TEST ARENA ---
        item(key = "translation_test") {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonAmber,
                isDarkTheme = isDark,
                testTag = "translation_quiz_featured_card"
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = null,
                            tint = NeonAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "TRANSLATION TEST",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = if (isDark) NeonAmber else MaterialTheme.colorScheme.primary
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickChip(
                            label = "Mixed",
                            icon = Icons.Default.School,
                            accent = NeonAmber,
                            isDark = isDark,
                            onClick = { onOpenTranslationTest(TranslationCategory.MIXED) },
                            modifier = Modifier.weight(1f).testTag("home_test_mixed_chip")
                        )
                        QuickChip(
                            label = "ASCII",
                            icon = Icons.Default.Code,
                            accent = NeonCyan,
                            isDark = isDark,
                            onClick = { onOpenTranslationTest(TranslationCategory.ASCII) },
                            modifier = Modifier.weight(1f).testTag("home_test_ascii_chip")
                        )
                        QuickChip(
                            label = "BCD",
                            icon = Icons.Default.Memory,
                            accent = NeonGreen,
                            isDark = isDark,
                            onClick = { onOpenTranslationTest(TranslationCategory.BCD) },
                            modifier = Modifier.weight(1f).testTag("home_test_bcd_chip")
                        )
                        QuickChip(
                            label = "Morse",
                            icon = Icons.Default.Radio,
                            accent = NeonPink,
                            isDark = isDark,
                            onClick = { onOpenTranslationTest(TranslationCategory.MORSE) },
                            modifier = Modifier.weight(1f).testTag("home_test_morse_chip")
                        )
                    }
                }
            }
        }

        // --- AI LAB QUICK ACCESS ---
        item(key = "ai_lab") {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonPurple,
                isDarkTheme = isDark,
                testTag = "ai_lab_featured_card"
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = NeonPurple,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "AI LABORATORY",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = if (isDark) NeonPurple else MaterialTheme.colorScheme.primary
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickChip(
                            label = "Tutor Chat",
                            icon = Icons.Default.Forum,
                            accent = NeonCyan,
                            isDark = isDark,
                            onClick = { onOpenAiTab(AiLabTab.CHAT) },
                            modifier = Modifier.weight(1f).testTag("home_ai_chat_chip")
                        )
                        QuickChip(
                            label = "Web Search",
                            icon = Icons.Default.Public,
                            accent = NeonAmber,
                            isDark = isDark,
                            onClick = { onOpenAiTab(AiLabTab.SEARCH) },
                            modifier = Modifier.weight(1f).testTag("home_ai_search_chip")
                        )
                        QuickChip(
                            label = "Live Voice",
                            icon = Icons.Default.GraphicEq,
                            accent = NeonGreen,
                            isDark = isDark,
                            onClick = { onOpenAiTab(AiLabTab.VOICE) },
                            modifier = Modifier.weight(1f).testTag("home_ai_voice_chip")
                        )
                    }
                }
            }
        }

        // --- SECTION HEADER ---
        item(key = "modules_header") {
            Text(
                text = "SIMULATORS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 4.dp, start = 2.dp)
            )
        }

        // --- CLEAN MINIMALIST MODULE LIST ---
        item(key = "mod_ascii") {
            ModuleRowCard(
                title = "ASCII Code",
                subtitle = "Char ↔ Decimal, Binary & Hex",
                icon = Icons.Default.Code,
                accentColor = NeonCyan,
                isDark = isDark,
                testTag = "module_card_7-bit_encoding",
                onClick = { onNavigate(LabScreen.ASCII) }
            )
        }

        item(key = "mod_bcd") {
            ModuleRowCard(
                title = "BCD Converter",
                subtitle = "Decimal digits to 4-bit 8421 nibbles",
                icon = Icons.Default.Memory,
                accentColor = NeonGreen,
                isDark = isDark,
                testTag = "module_card_4-bit_nibbles",
                onClick = { onNavigate(LabScreen.BCD) }
            )
        }

        item(key = "mod_matrix") {
            ModuleRowCard(
                title = "LED Matrix",
                subtitle = "16×16 & 8×8 pixel canvas + scan mode",
                icon = Icons.Default.GridOn,
                accentColor = NeonPink,
                isDark = isDark,
                testTag = "module_card_16x16_&_8x8_led_matrix",
                onClick = { onNavigate(LabScreen.MATRIX) }
            )
        }

        item(key = "mod_morse") {
            ModuleRowCard(
                title = "Morse Code",
                subtitle = "Text ↔ optical pulses & paddle keyer",
                icon = Icons.Default.Radio,
                accentColor = NeonAmber,
                isDark = isDark,
                testTag = "module_card_pulse_modulation",
                onClick = { onNavigate(LabScreen.MORSE) }
            )
        }

        item(key = "mod_binary") {
            ModuleRowCard(
                title = "Binary Switches",
                subtitle = "8-bit switchboard, 2's complement & hex",
                icon = Icons.Default.Science,
                accentColor = NeonPurple,
                isDark = isDark,
                testTag = "module_card_base-2_calculator",
                onClick = { onNavigate(LabScreen.BINARY) }
            )
        }

        item(key = "mod_playground") {
            ModuleRowCard(
                title = "Code Playground",
                subtitle = "Live multi-view sandbox & logic gates",
                icon = Icons.Default.Tune,
                accentColor = NeonCyan,
                isDark = isDark,
                testTag = "module_card_multi-view_sandbox",
                onClick = { onNavigate(LabScreen.PLAYGROUND) }
            )
        }

        item(key = "bottom_spacer") {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun MetricItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            color = color
        )
        Text(
            text = label,
            fontSize = 9.sp,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun QuickChip(
    label: String,
    icon: ImageVector,
    accent: Color,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = if (isDark) 0.16f else 0.11f),
        border = BorderStroke(
            1.dp,
            if (isDark) Color.White.copy(alpha = 0.24f) else accent.copy(alpha = 0.30f)
        ),
        shadowElevation = if (isDark) 0.dp else 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = if (isDark) accent else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ModuleRowCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    isDark: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        accentColor = accentColor,
        isDarkTheme = isDark,
        onClick = onClick,
        testTag = testTag
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(42.dp),
                shape = RoundedCornerShape(12.dp),
                color = accentColor.copy(alpha = if (isDark) 0.16f else 0.12f),
                border = BorderStroke(0.9.dp, Color.White.copy(alpha = if (isDark) 0.22f else 0.8f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
