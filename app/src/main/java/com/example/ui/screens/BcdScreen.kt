package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CodeRepository
import com.example.ui.components.CyberBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.LiquidWell
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonPurple
import com.example.ui.viewmodel.LabUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BcdScreen(
    uiState: LabUiState,
    onBcdInputChange: (String) -> Unit,
    onSubmitPractice: (String) -> Unit,
    onNextPractice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = uiState.isDarkTheme
    val input = uiState.bcdInput.ifEmpty { "0" }
    val bcdDigits = androidx.compose.runtime.remember(input) { CodeRepository.decimalToBcd(input) }
    val pureBinary = androidx.compose.runtime.remember(input) {
        try {
            input.toInt().toString(2).padStart(8, '0')
        } catch (e: Exception) {
            "0"
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "BCD SIMULATOR",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = if (isDark) NeonGreen else MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Binary-Coded Decimal (8421 code)",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                CyberBadge(text = "4-BIT NIBBLE", color = NeonGreen, icon = Icons.Default.Memory)
            }
        }

        // --- CONCEPT INTRO CARD ---
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonGreen,
                isDarkTheme = isDark,
                testTag = "bcd_concept_card"
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "WHAT IS BCD?",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = NeonGreen
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "In Binary-Coded Decimal (BCD), each decimal digit (0-9) is encoded into its own distinct 4-bit binary nibble using weights 8-4-2-1. Unlike pure binary, decimal digits are never combined into a single continuous power-of-two sum.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // --- INTERACTIVE NUMBER INPUT & CONVERSION ---
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonCyan,
                isDarkTheme = isDark,
                testTag = "bcd_converter_card"
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "INTERACTIVE BCD DECOMPOSITION",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = NeonCyan
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = uiState.bcdInput,
                        onValueChange = { onBcdInputChange(it) },
                        label = { Text("Enter decimal number (e.g. 25)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bcd_number_input"),
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = if (isDark) Color(0xFF334155) else Color(0xFFCBD5E1)
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Animated breakdown stage
                    Text(
                        text = "Step 1: Decimal Digits -> 4-Bit Nibbles",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        bcdDigits.forEach { bcd ->
                            LiquidWell(
                                isDarkTheme = isDark,
                                accentColor = NeonCyan,
                                cornerRadius = 12
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Digit '${bcd.digit}'",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        color = NeonCyan
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "↓",
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = bcd.bcd4Bit,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = FontFamily.Monospace,
                                        color = NeonGreen
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    // 8421 weight formula
                                    Text(
                                        text = "8 4 2 1",
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Final BCD result
                    LiquidWell(
                        modifier = Modifier.fillMaxWidth(),
                        isDarkTheme = isDark,
                        accentColor = NeonGreen,
                        cornerRadius = 12
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "FINAL BCD ENCODING:",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = bcdDigits.joinToString(" ") { it.bcd4Bit },
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace,
                                color = NeonGreen
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Bits count: ${bcdDigits.size * 4} bits (${bcdDigits.size} nibbles)",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // --- COMPARISON: BCD VS PURE BINARY ---
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonAmber,
                isDarkTheme = isDark,
                testTag = "bcd_vs_binary_card"
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "BCD vs PURE BINARY COMPARISON",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = NeonAmber
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LiquidWell(
                            modifier = Modifier.weight(1f),
                            isDarkTheme = isDark,
                            accentColor = NeonGreen,
                            cornerRadius = 10
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "BCD ($input)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = NeonGreen
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = bcdDigits.joinToString(" ") { it.bcd4Bit },
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "• Easy 7-segment display\n• No rounding drift\n• Uses more memory",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        LiquidWell(
                            modifier = Modifier.weight(1f),
                            isDarkTheme = isDark,
                            accentColor = NeonCyan,
                            cornerRadius = 10
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "Pure Binary ($input)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = NeonCyan
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = pureBinary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "• Optimal ALU arithmetic\n• Compact bit storage\n• Harder to print decimal",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- BCD PRACTICE QUESTIONS ---
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonPurple,
                isDarkTheme = isDark,
                testTag = "bcd_practice_card"
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "BCD PRACTICE CHALLENGE",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = NeonPurple
                        )
                        IconButton(
                            onClick = onNextPractice,
                            modifier = Modifier.testTag("bcd_practice_refresh")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "New question", tint = NeonPurple)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "What is the BCD representation for decimal ${uiState.bcdPracticeTarget}?",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    val target = uiState.bcdPracticeTarget
                    val d1 = target / 10
                    val d2 = target % 10
                    val options = androidx.compose.runtime.remember(target) {
                        val correctBcd = "${d1.toString(2).padStart(4, '0')} ${d2.toString(2).padStart(4, '0')}"
                        val wrong1 = "${((d1 + 1) % 10).toString(2).padStart(4, '0')} ${d2.toString(2).padStart(4, '0')}"
                        val wrong2 = "${d1.toString(2).padStart(4, '0')} ${((d2 + 2) % 10).toString(2).padStart(4, '0')}"
                        val wrong3 = target.toString(2).padStart(8, '0')
                        listOf(correctBcd, wrong1, wrong2, wrong3).distinct().take(3).shuffled()
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        options.forEachIndexed { idx, opt ->
                            val isSelected = uiState.bcdPracticeSelected == opt
                            OutlinedButton(
                                onClick = { onSubmitPractice(opt) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("bcd_practice_option_$idx"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (isSelected) NeonPurple.copy(alpha = 0.16f) else Color.Transparent
                                )
                            ) {
                                Text(
                                    text = opt,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    if (uiState.bcdPracticeResult != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        val isCorrect = uiState.bcdPracticeResult
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isCorrect) NeonGreen.copy(alpha = 0.2f) else NeonPink.copy(alpha = 0.2f)
                                )
                                .padding(10.dp)
                                .testTag("bcd_practice_feedback")
                        ) {
                            Icon(
                                imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Close,
                                contentDescription = null,
                                tint = if (isCorrect) NeonGreen else NeonPink
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = if (isCorrect) "Correct! Excellent job." else "Try Again!",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (isCorrect) NeonGreen else NeonPink
                                )
                                Text(
                                    text = "Digit $d1 -> ${d1.toString(2).padStart(4, '0')} and Digit $d2 -> ${d2.toString(2).padStart(4, '0')}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
