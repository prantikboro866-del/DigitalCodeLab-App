package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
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
fun MorseScreen(
    uiState: LabUiState,
    onTextInputChange: (String) -> Unit,
    onAddMorseSymbol: (String) -> Unit,
    onClearPaddle: () -> Unit,
    onPlayTransmission: () -> Unit,
    onStopTransmission: () -> Unit,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = uiState.isDarkTheme
    val morseCode = CodeRepository.textToMorse(uiState.morseTextInput)
    val decodedPaddleText = CodeRepository.morseToText(uiState.morsePaddleInput)
    val beaconActive = uiState.morseBeaconActive
    val signalType = uiState.morseSignalType
    val isPlaying = uiState.isMorsePlaying
    val soundOn = uiState.soundEnabled

    val beaconGlowColor by animateColorAsState(
        targetValue = when {
            beaconActive && signalType == "DOT" -> NeonAmber
            beaconActive && signalType == "DASH" -> NeonPink
            else -> if (isDark) Color(0xFF1E293B) else Color(0xFFCBD5E1)
        },
        animationSpec = tween(50),
        label = "beaconColor"
    )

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
                        text = "MORSE CODE LAB",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = if (isDark) NeonAmber else MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Serial pulse-width modulation & visual beacon",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                CyberBadge(text = "SERIAL PULSE", color = NeonAmber, icon = Icons.Default.Radio)
            }
        }

        // --- ANIMATED VISUAL SIGNAL BEACON & TRANSMITTER ---
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonAmber,
                isDarkTheme = isDark,
                testTag = "morse_beacon_card"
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
                            text = "OPTICAL SIGNAL TRANSMITTER",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = NeonAmber
                        )

                        // Sound Toggle Button
                        IconButton(
                            onClick = onToggleSound,
                            modifier = Modifier.testTag("morse_sound_toggle")
                        ) {
                            Icon(
                                imageVector = if (soundOn) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                                contentDescription = "Toggle sound",
                                tint = if (soundOn) NeonGreen else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Glowing Beacon Bulb
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(
                                if (beaconActive) {
                                    Brush.radialGradient(
                                        listOf(Color.White, beaconGlowColor, beaconGlowColor.copy(alpha = 0.5f))
                                    )
                                } else {
                                    Brush.radialGradient(
                                        listOf(beaconGlowColor, Color.Transparent)
                                    )
                                }
                            )
                            .border(2.dp, if (beaconActive) beaconGlowColor else Color(0x33888888), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (beaconActive) signalType else "IDLE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            color = if (beaconActive) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Pulse wave indicator bar
                    LiquidWell(
                        modifier = Modifier.fillMaxWidth(),
                        isDarkTheme = isDark,
                        accentColor = NeonAmber,
                        cornerRadius = 10
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isPlaying) "SIGNAL: TRANSMITTING [ $signalType ]" else "SIGNAL: STANDBY",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = if (isPlaying) NeonAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (soundOn) "AUDIO: 750Hz ON" else "AUDIO: MUTED",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = if (soundOn) NeonGreen else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // --- TEXT TO MORSE ENCODER & PLAYER ---
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonCyan,
                isDarkTheme = isDark,
                testTag = "text_to_morse_card"
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "TEXT -> MORSE ENCODER",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = NeonCyan
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = uiState.morseTextInput,
                        onValueChange = { onTextInputChange(it) },
                        label = { Text("Type text to encode (e.g. SOS)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("morse_text_input"),
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = if (isDark) Color(0xFF334155) else Color(0xFFCBD5E1)
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Morse Output Box
                    LiquidWell(
                        modifier = Modifier.fillMaxWidth(),
                        isDarkTheme = isDark,
                        accentColor = NeonCyan,
                        cornerRadius = 12
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "MORSE CODE STREAM:",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (morseCode.isEmpty()) "(Type text above)" else morseCode,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = NeonAmber,
                                letterSpacing = 2.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Play / Stop Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                if (isPlaying) onStopTransmission() else onPlayTransmission()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isPlaying) NeonPink else NeonAmber,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("play_morse_button")
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPlaying) "Stop Signal" else "Transmit Signal",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // --- INTERACTIVE MORSE PADDLE DECODER (MORSE -> TEXT) ---
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonGreen,
                isDarkTheme = isDark,
                testTag = "morse_paddle_card"
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "INTERACTIVE PADDLE (MORSE -> TEXT DECODER)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = NeonGreen
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Tap the paddle buttons to enter dots and dashes:",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Paddle Display Screen
                    LiquidWell(
                        modifier = Modifier.fillMaxWidth(),
                        isDarkTheme = isDark,
                        accentColor = NeonGreen,
                        cornerRadius = 12
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "RAW MORSE BUFFER: ${uiState.morsePaddleInput.ifEmpty { "[EMPTY]" }}",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = NeonGreen
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "DECODED TEXT: ${decodedPaddleText.ifEmpty { "..." }}",
                                fontSize = 16.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Paddle Buttons: Dot, Dash, Space, Clear
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = { onAddMorseSymbol(".") },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("morse_dot_button")
                        ) {
                            Text("DOT ( . )", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        }

                        FilledTonalButton(
                            onClick = { onAddMorseSymbol("-") },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("morse_dash_button")
                        ) {
                            Text("DASH ( - )", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onAddMorseSymbol(" ") },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("morse_space_button")
                        ) {
                            Text("Space (Letter)", fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                        }

                        OutlinedButton(
                            onClick = onClearPaddle,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("morse_clear_button")
                        ) {
                            Icon(Icons.Default.Backspace, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Clear", fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // --- MORSE REFERENCE DICTIONARY ---
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonPurple,
                isDarkTheme = isDark,
                testTag = "morse_cheat_sheet_card"
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "INTERNATIONAL MORSE CODE REFERENCE",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = NeonPurple
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CodeRepository.morseMap.entries.take(26).forEach { (char, morse) ->
                            LiquidWell(
                                isDarkTheme = isDark,
                                accentColor = NeonPurple,
                                cornerRadius = 8
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "$char",
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 12.sp,
                                        color = NeonCyan
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = morse,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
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
