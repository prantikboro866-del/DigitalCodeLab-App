package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.LiveVoiceStatus
import com.example.ui.components.CyberBadge
import com.example.ui.components.GlassCard
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.viewmodel.AiLabUiState
import com.example.ui.viewmodel.LabUiState

@Composable
fun AiLiveVoicePanel(
    aiState: AiLabUiState,
    labState: LabUiState,
    onStartVoice: () -> Unit,
    onStopVoice: () -> Unit,
    onSendVoiceContext: (String) -> Unit,
    onClearTranscripts: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = labState.isDarkTheme
    val context = LocalContext.current
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionDeniedExplicitly by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        permissionDeniedExplicitly = !granted
        if (granted) {
            onStartVoice()
        }
    }

    val listState = rememberLazyListState()
    LaunchedEffect(aiState.voiceTranscripts.size, aiState.voiceTranscripts.lastOrNull()?.text?.length) {
        if (aiState.voiceTranscripts.isNotEmpty()) {
            listState.animateScrollToItem(aiState.voiceTranscripts.lastIndex)
        }
    }

    val isActive = aiState.voiceStatus == LiveVoiceStatus.ACTIVE
    val isConnecting = aiState.voiceStatus == LiveVoiceStatus.CONNECTING

    val pulse = if (isActive || isConnecting) {
        val pulseTransition = rememberInfiniteTransition(label = "voiceOrbPulse")
        val animated by pulseTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = if (isActive) 1100 else 1800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse"
        )
        animated
    } else {
        0f
    }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // --- VOICE ORB & SESSION CONTROL ---
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            accentColor = when (aiState.voiceStatus) {
                LiveVoiceStatus.ACTIVE -> NeonGreen
                LiveVoiceStatus.CONNECTING -> NeonAmber
                LiveVoiceStatus.ERROR -> NeonPink
                LiveVoiceStatus.DISCONNECTED -> NeonCyan
            },
            isDarkTheme = isDark,
            testTag = "live_voice_control_card"
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "GEMINI LIVE VOICE LAB",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = if (isActive) NeonGreen else NeonCyan
                    )
                    CyberBadge(
                        text = "GEMINI 4 LIVE",
                        color = if (isActive) NeonGreen else NeonCyan,
                        icon = Icons.Default.GraphicEq
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Acoustic Pulse Orb
                Box(
                    modifier = Modifier.size(124.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val orbColor = when {
                        isActive -> NeonGreen
                        isConnecting -> NeonAmber
                        aiState.voiceStatus == LiveVoiceStatus.ERROR -> NeonPink
                        else -> NeonCyan
                    }
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val baseRadius = size.minDimension * 0.34f
                        val outerRadius = baseRadius + (if (isActive || isConnecting) 22f * pulse else 8f * pulse)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    orbColor.copy(alpha = if (isActive) 0.32f else 0.14f),
                                    Color.Transparent
                                )
                            ),
                            radius = outerRadius
                        )
                        drawCircle(
                            color = orbColor.copy(alpha = if (isActive) 0.7f else 0.3f),
                            radius = baseRadius + 10f * pulse,
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .clickable(enabled = !isConnecting) {
                                if (isActive) {
                                    onStopVoice()
                                } else {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    hasMicPermission = granted
                                    if (granted) {
                                        onStartVoice()
                                    } else {
                                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            }
                            .testTag("live_voice_orb_button"),
                        shape = CircleShape,
                        color = orbColor.copy(alpha = if (isActive) 0.28f else 0.18f),
                        border = BorderStroke(2.dp, orbColor)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            when {
                                isConnecting -> CircularProgressIndicator(
                                    modifier = Modifier.size(28.dp),
                                    color = NeonAmber,
                                    strokeWidth = 2.5.dp
                                )
                                isActive -> Icon(
                                    Icons.Default.Mic,
                                    contentDescription = "Live microphone active, tap to stop",
                                    tint = NeonGreen,
                                    modifier = Modifier.size(32.dp)
                                )
                                !hasMicPermission -> Icon(
                                    Icons.Default.MicOff,
                                    contentDescription = "Grant microphone permission",
                                    tint = NeonAmber,
                                    modifier = Modifier.size(30.dp)
                                )
                                else -> Icon(
                                    Icons.Default.Mic,
                                    contentDescription = "Start voice conversation",
                                    tint = NeonCyan,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = when (aiState.voiceStatus) {
                        LiveVoiceStatus.DISCONNECTED ->
                            if (hasMicPermission) "Tap to start real-time voice conversation"
                            else "Microphone permission required for real-time voice"
                        LiveVoiceStatus.CONNECTING -> "Connecting to Gemini 4 Live audio stream..."
                        LiveVoiceStatus.ACTIVE -> "Listening live — speak freely or interrupt anytime"
                        LiveVoiceStatus.ERROR -> "Voice connection failed"
                    },
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (permissionDeniedExplicitly && !hasMicPermission) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Microphone access was denied. Enable Microphone permission in Android settings or tap below to retry.",
                        fontSize = 11.sp,
                        color = NeonAmber,
                        textAlign = TextAlign.Center
                    )
                }

                if (aiState.voiceError != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = aiState.voiceError,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = NeonPink,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("live_voice_error_text")
                    )
                }

                if (aiState.voiceInfoBanner != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = aiState.voiceInfoBanner,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = NeonGreen,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (isActive) {
                                onStopVoice()
                            } else {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                hasMicPermission = granted
                                if (granted) onStartVoice()
                                else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        },
                        enabled = !isConnecting,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isActive) NeonPink else NeonGreen,
                            contentColor = if (isActive) Color.White else Color.Black
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("live_voice_primary_button")
                    ) {
                        Icon(
                            imageVector = if (isActive) Icons.Default.CallEnd else Icons.Default.Mic,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                isActive -> "End Conversation"
                                isConnecting -> "Connecting..."
                                else -> "Start Live Voice"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // Live context injection chips while voice session is active
                if (isActive) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "SHARE LAB STATE WITH VOICE TUTOR",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val binaryVal = labState.binaryBits.fold(0) { acc, b -> (acc shl 1) or b }
                        val chips = listOf(
                            "ASCII '${labState.asciiSingleChar}'" to "I am looking at ASCII character '${labState.asciiSingleChar}' in the lab. Quiz me briefly on its binary value.",
                            "BCD ${labState.bcdInput}" to "Explain my current BCD value ${labState.bcdInput} out loud.",
                            "Morse '${labState.morseTextInput}'" to "Talk me through the Morse timing for '${labState.morseTextInput}'.",
                            "Binary $binaryVal" to "Explain how $binaryVal is formed on my 8-bit switchboard."
                        )
                        chips.forEach { (label, prompt) ->
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onSendVoiceContext(prompt) },
                                color = NeonGreen.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.4f)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = label,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = NeonGreen
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- LIVE TRANSCRIPTION FEED ---
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            accentColor = NeonCyan,
            isDarkTheme = isDark,
            enableBreathing = false,
            testTag = "live_voice_transcript_card"
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "REAL-TIME TRANSCRIPT",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = NeonCyan
                    )
                    IconButton(
                        onClick = onClearTranscripts,
                        modifier = Modifier.testTag("live_voice_clear_button")
                    ) {
                        Icon(
                            Icons.Default.DeleteSweep,
                            contentDescription = "Clear transcripts",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                if (aiState.voiceTranscripts.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Start a live voice session to see real-time speech & AI transcriptions here.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(aiState.voiceTranscripts, key = { it.id }) { entry ->
                            val isModel = entry.speaker == "Gemini 4 Live"
                            val accent = when (entry.speaker) {
                                "Gemini 4 Live" -> NeonGreen
                                "Lab Context" -> NeonAmber
                                else -> NeonCyan
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(accent.copy(alpha = if (isDark) 0.1f else 0.08f))
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = entry.speaker.uppercase(),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = accent
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = entry.text,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
    }
}
