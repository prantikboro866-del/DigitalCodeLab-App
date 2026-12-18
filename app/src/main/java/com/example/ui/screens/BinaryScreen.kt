package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.BitSwitch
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
fun BinaryScreen(
    uiState: LabUiState,
    onToggleBit: (Int) -> Unit,
    onSetDecimal: (Int) -> Unit,
    onToggleSigned: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = uiState.isDarkTheme
    val bits = uiState.binaryBits
    val bitWeights = listOf(128, 64, 32, 16, 8, 4, 2, 1)

    // Compute unsigned value
    val unsignedDec = bits.fold(0) { acc, bit -> (acc shl 1) or bit }
    // Compute signed value (two's complement 8-bit)
    val signedDec = if (uiState.binarySignedMode && bits[0] == 1) {
        unsignedDec - 256
    } else {
        unsignedDec
    }

    val hexString = unsignedDec.toString(16).uppercase().padStart(2, '0')
    val octalString = unsignedDec.toString(8)
    val asciiChar = if (unsignedDec in 32..126) "'${unsignedDec.toChar()}'" else "(Non-printable)"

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
                        text = "BINARY NUMBER LAB",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = if (isDark) NeonCyan else MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Interactive 8-bit switchboard & Base conversions",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                CyberBadge(text = "8-BIT SWITCHES", color = NeonCyan, icon = Icons.Default.Science)
            }
        }

        // --- INTERACTIVE BIT SWITCHES CARD ---
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonCyan,
                isDarkTheme = isDark,
                testTag = "binary_switchboard_card"
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "8-BIT TOGGLE SWITCHBOARD",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = NeonCyan
                        )

                        // Signed mode switch
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Signed 2's Comp",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Switch(
                                checked = uiState.binarySignedMode,
                                onCheckedChange = { onToggleSigned() },
                                modifier = Modifier.testTag("binary_signed_switch"),
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = NeonCyan,
                                    checkedTrackColor = NeonCyan.copy(alpha = 0.5f)
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // The 8 interactive bit switches (2 balanced nibbles on mobile, 1 row on wide screens)
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        if (maxWidth >= 460.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                bits.forEachIndexed { idx, bitVal ->
                                    val weight = if (idx == 0 && uiState.binarySignedMode) -128 else bitWeights[idx]
                                    BitSwitch(
                                        bitValue = bitVal,
                                        weight = weight,
                                        isDarkTheme = isDark,
                                        onToggle = { onToggleBit(idx) },
                                        testTag = "bit_toggle_$idx"
                                    )
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    for (idx in 0..3) {
                                        val weight = if (idx == 0 && uiState.binarySignedMode) -128 else bitWeights[idx]
                                        BitSwitch(
                                            bitValue = bits[idx],
                                            weight = weight,
                                            isDarkTheme = isDark,
                                            onToggle = { onToggleBit(idx) },
                                            testTag = "bit_toggle_$idx"
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    for (idx in 4..7) {
                                        BitSwitch(
                                            bitValue = bits[idx],
                                            weight = bitWeights[idx],
                                            isDarkTheme = isDark,
                                            onToggle = { onToggleBit(idx) },
                                            testTag = "bit_toggle_$idx"
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Mathematical Summation Formula Display
                    LiquidWell(
                        modifier = Modifier.fillMaxWidth(),
                        isDarkTheme = isDark,
                        accentColor = NeonGreen,
                        cornerRadius = 12
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "MATHEMATICAL SUMMATION:",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))

                            val terms = bits.mapIndexedNotNull { idx, b ->
                                if (b == 1) {
                                    val w = if (idx == 0 && uiState.binarySignedMode) -128 else bitWeights[idx]
                                    "$w"
                                } else null
                            }
                            val formula = if (terms.isEmpty()) "0 = 0" else terms.joinToString(" + ") + " = $signedDec"

                            Text(
                                text = formula,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = NeonGreen
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Decimal slider to rapidly test numbers
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Slide to adjust decimal value:",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "$unsignedDec",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = NeonCyan
                            )
                        }
                        Slider(
                            value = unsignedDec.toFloat(),
                            onValueChange = { onSetDecimal(it.toInt()) },
                            valueRange = 0f..255f,
                            colors = SliderDefaults.colors(
                                thumbColor = NeonCyan,
                                activeTrackColor = NeonCyan,
                                inactiveTrackColor = if (isDark) Color(0xFF1E293B) else Color(0xFFCBD5E1)
                            )
                        )
                    }
                }
            }
        }

        // --- MULTI-BASE CONVERSION READOUT CARD ---
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonAmber,
                isDarkTheme = isDark,
                testTag = "multi_base_card"
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "SIMULTANEOUS NUMERICAL BASES",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = NeonAmber
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BaseDisplayItem(
                            label = "BASE 10 (DEC)",
                            value = "$signedDec",
                            color = NeonCyan,
                            isDark = isDark
                        )
                        BaseDisplayItem(
                            label = "BASE 2 (BIN)",
                            value = bits.joinToString(""),
                            color = NeonGreen,
                            isDark = isDark
                        )
                        BaseDisplayItem(
                            label = "BASE 16 (HEX)",
                            value = "0x$hexString",
                            color = NeonPink,
                            isDark = isDark
                        )
                        BaseDisplayItem(
                            label = "BASE 8 (OCT)",
                            value = octalString,
                            color = NeonPurple,
                            isDark = isDark
                        )
                        BaseDisplayItem(
                            label = "ASCII CHAR",
                            value = asciiChar,
                            color = NeonAmber,
                            isDark = isDark
                        )
                    }
                }
            }
        }

        // --- QUICK NUMBER PRESETS ---
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonGreen,
                isDarkTheme = isDark,
                testTag = "binary_presets_card"
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "QUICK BENCHMARK VALUES",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = NeonGreen
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val testValues = listOf(0, 1, 42, 65, 97, 127, 128, 255)
                        testValues.forEach { v ->
                            Button(
                                onClick = { onSetDecimal(v) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isDark) Color(0x991E293B) else Color(0xCCE2E8F0),
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("binary_preset_$v")
                            ) {
                                Text("$v", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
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

@Composable
private fun BaseDisplayItem(label: String, value: String, color: Color, isDark: Boolean) {
    LiquidWell(
        isDarkTheme = isDark,
        accentColor = color,
        cornerRadius = 10
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(
                text = label,
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace,
                color = color,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
