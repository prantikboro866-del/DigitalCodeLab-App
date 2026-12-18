package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SpaceBar
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TranslationCategory
import com.example.data.TranslationChallenge
import com.example.data.TranslationInputMode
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
fun LazyListScope.translationTestItems(
    uiState: LabUiState,
    onStartChallenge: (TranslationCategory, Boolean) -> Unit,
    onAnswerInputChange: (String) -> Unit,
    onToggleBit: (Int) -> Unit,
    onToggleBcdBit: (Int, Int) -> Unit,
    onAppendMorse: (String) -> Unit,
    onBackspace: () -> Unit,
    onClearInput: () -> Unit,
    onPlayBeacon: () -> Unit,
    onSubmit: () -> Unit,
    onNext: () -> Unit
) {
    val isDark = uiState.isDarkTheme
    val deck = uiState.translationDeck
    val currentChallenge = deck.getOrNull(uiState.translationIndex)
    val sessionDone = uiState.translationSessionCompleted

    // --- 1. CHALLENGE CONFIGURATION & LIVE TELEMETRY ---
    item {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            accentColor = NeonCyan,
            isDarkTheme = isDark,
            testTag = "translation_arena_controls"
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TRANSLATION TEST",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = NeonCyan
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = uiState.translationTimedMode,
                            onClick = {
                                onStartChallenge(uiState.translationCategory, !uiState.translationTimedMode)
                            },
                            label = {
                                Text(
                                    text = if (uiState.translationTimedMode) "60s Sprint" else "Practice",
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Timer,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonAmber.copy(alpha = 0.2f),
                                selectedLabelColor = NeonAmber,
                                selectedLeadingIconColor = NeonAmber
                            ),
                            modifier = Modifier.testTag("translation_timed_toggle")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TranslationCategory.entries.forEach { category ->
                        val selected = uiState.translationCategory == category
                        FilterChip(
                            selected = selected,
                            onClick = { onStartChallenge(category, uiState.translationTimedMode) },
                            label = {
                                Text(
                                    text = category.label,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                                selectedLabelColor = if (isDark) NeonCyan else MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("translation_filter_${category.name.lowercase()}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LiquidWell(
                    modifier = Modifier.fillMaxWidth(),
                    isDarkTheme = isDark,
                    accentColor = NeonCyan,
                    cornerRadius = 12
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TelemetryStat(
                            label = "PROGRESS",
                            value = "${(uiState.translationIndex + 1).coerceAtMost(deck.size.coerceAtLeast(1))}/${deck.size}",
                            color = NeonCyan
                        )
                        TelemetryStat(
                            label = "STREAK",
                            value = "${uiState.translationStreak}x",
                            color = if (uiState.translationStreak >= 2) NeonGreen else NeonAmber
                        )
                        TelemetryStat(
                            label = "SESSION",
                            value = "${uiState.translationSessionScore} pts",
                            color = NeonPurple
                        )
                        if (uiState.translationTimedMode) {
                            TelemetryStat(
                                label = "TIME",
                                value = "${uiState.translationTimeLeftSec}s",
                                color = if (uiState.translationTimeLeftSec <= 10) NeonPink else NeonAmber
                            )
                        } else {
                            IconButton(
                                onClick = { onStartChallenge(uiState.translationCategory, false) },
                                modifier = Modifier.testTag("translation_new_deck_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Generate new test deck",
                                    tint = NeonCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // --- 2. COMPLETED TEST SUMMARY OR ACTIVE CHALLENGE ---
    if (sessionDone) {
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonGreen,
                isDarkTheme = isDark,
                testTag = "translation_completed_card"
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = NeonGreen,
                        modifier = Modifier.size(46.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (uiState.translationTimedMode && uiState.translationTimeLeftSec == 0)
                            "SPRINT TIME EXPIRED!"
                        else
                            "TRANSLATION TEST COMPLETE!",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace,
                        color = NeonGreen
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Score and mastery synced to your account.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        TelemetryStat(
                            label = "Score",
                            value = "${uiState.translationSessionScore} pts",
                            color = NeonCyan
                        )
                        TelemetryStat(
                            label = "Correct",
                            value = "${uiState.translationSessionCorrectCount}/${uiState.translationSessionAnsweredCount}",
                            color = NeonGreen
                        )
                        TelemetryStat(
                            label = "Best Streak",
                            value = "${uiState.translationBestStreak}x",
                            color = NeonAmber
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = { onStartChallenge(uiState.translationCategory, uiState.translationTimedMode) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonGreen,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("translation_restart_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Start Fresh Translation Test",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    } else if (currentChallenge != null) {
        item {
            ActiveTranslationChallengeCard(
                challenge = currentChallenge,
                uiState = uiState,
                isDark = isDark,
                onAnswerInputChange = onAnswerInputChange,
                onToggleBit = onToggleBit,
                onToggleBcdBit = onToggleBcdBit,
                onAppendMorse = onAppendMorse,
                onBackspace = onBackspace,
                onClearInput = onClearInput,
                onPlayBeacon = onPlayBeacon,
                onSubmit = onSubmit,
                onNext = onNext
            )
        }

        // --- 3. INSTANT TRANSLATION BREAKDOWN FEEDBACK ---
        item {
            AnimatedVisibility(visible = uiState.translationSubmitted) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentColor = if (uiState.translationCorrect) NeonGreen else NeonPink,
                    isDarkTheme = isDark,
                    testTag = "translation_feedback_card"
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (uiState.translationCorrect) Icons.Default.CheckCircle else Icons.Default.Close,
                                contentDescription = null,
                                tint = if (uiState.translationCorrect) NeonGreen else NeonPink,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (uiState.translationCorrect) {
                                    if (uiState.translationStreak > 1)
                                        "EXACT TRANSLATION! (${uiState.translationStreak}x STREAK)"
                                    else
                                        "EXACT TRANSLATION! (+15 PTS)"
                                } else {
                                    "INCORRECT — ANSWER: ${currentChallenge.canonicalAnswer}"
                                },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace,
                                color = if (uiState.translationCorrect) NeonGreen else NeonPink
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        currentChallenge.breakdownSteps.forEachIndexed { idx, step ->
                            Row(
                                modifier = Modifier.padding(vertical = 3.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "${idx + 1}.",
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = NeonAmber
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = step,
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // --- 4. CLOUD TEST HISTORY LOG ---
    if (uiState.recentQuizAttempts.isNotEmpty()) {
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonPurple,
                isDarkTheme = isDark,
                testTag = "cloud_quiz_history_card"
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = NeonPurple,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "RECENT CLOUD TEST RUNS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = NeonPurple
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    uiState.recentQuizAttempts.take(4).forEach { attempt ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = attempt.topic,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${attempt.score} pts • ${attempt.totalQuestions} Qs",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = NeonCyan
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveTranslationChallengeCard(
    challenge: TranslationChallenge,
    uiState: LabUiState,
    isDark: Boolean,
    onAnswerInputChange: (String) -> Unit,
    onToggleBit: (Int) -> Unit,
    onToggleBcdBit: (Int, Int) -> Unit,
    onAppendMorse: (String) -> Unit,
    onBackspace: () -> Unit,
    onClearInput: () -> Unit,
    onPlayBeacon: () -> Unit,
    onSubmit: () -> Unit,
    onNext: () -> Unit
) {
    var showHint by remember(challenge.id) { mutableStateOf(false) }

    val categoryColor = when (challenge.category.name) {
        "ASCII" -> NeonCyan
        "BCD" -> NeonGreen
        "MORSE" -> NeonAmber
        else -> NeonPurple
    }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        accentColor = categoryColor,
        isDarkTheme = isDark,
        testTag = "translation_challenge_card"
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CyberBadge(text = challenge.category.label.uppercase(), color = categoryColor)
                CyberBadge(text = challenge.directionLabel, color = NeonPurple)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = challenge.promptTitle,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Source Payload Display
            LiquidWell(
                modifier = Modifier.fillMaxWidth(),
                isDarkTheme = isDark,
                accentColor = categoryColor,
                cornerRadius = 12,
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = challenge.sourcePayload,
                    modifier = Modifier.padding(14.dp),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace,
                    color = categoryColor
                )
            }

            // Optional Live Morse Signal Beacon Playback (for MORSE -> TEXT decode)
            if (challenge.morsePreviewSignal != null && challenge.inputMode == TranslationInputMode.TEXT_INPUT) {
                Spacer(modifier = Modifier.height(10.dp))
                val beaconColor by animateColorAsState(
                    targetValue = if (uiState.translationBeaconLit) NeonAmber else Color(0xFF334155),
                    animationSpec = tween(80),
                    label = "beaconColor"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(beaconColor)
                            .border(1.dp, NeonAmber.copy(alpha = 0.6f), CircleShape)
                    )
                    OutlinedButton(
                        onClick = onPlayBeacon,
                        enabled = !uiState.translationBeaconPlaying,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("translation_play_beacon_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (uiState.translationBeaconPlaying) "Transmitting Signal…" else "Play Morse Signal Beacon",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // --- INTERACTIVE TRANSLATION INPUT CONTROLS ---
            when (challenge.inputMode) {
                TranslationInputMode.BINARY_BITS -> {
                    val weights = listOf(128, 64, 32, 16, 8, 4, 2, 1)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "HIGH NIBBLE (128 · 64 · 32 · 16)",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            for (i in 0..3) {
                                BitSwitch(
                                    bitValue = uiState.translationBitSwitches.getOrElse(i) { 0 },
                                    weight = weights[i],
                                    isDarkTheme = isDark,
                                    onToggle = { onToggleBit(i) },
                                    testTag = "translation_bit_$i"
                                )
                            }
                        }
                        Text(
                            text = "LOW NIBBLE (8 · 4 · 2 · 1)",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            for (i in 4..7) {
                                BitSwitch(
                                    bitValue = uiState.translationBitSwitches.getOrElse(i) { 0 },
                                    weight = weights[i],
                                    isDarkTheme = isDark,
                                    onToggle = { onToggleBit(i) },
                                    testTag = "translation_bit_$i"
                                )
                            }
                        }
                        val activeSum = uiState.translationBitSwitches.mapIndexed { idx, b ->
                            b * weights[idx]
                        }.sum()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Output: ${uiState.translationBitSwitches.joinToString("")} (Dec $activeSum)",
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = NeonCyan
                            )
                            TextButton(
                                onClick = onClearInput,
                                enabled = !uiState.translationSubmitted
                            ) {
                                Text("Reset Bits", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }

                TranslationInputMode.BCD_NIBBLES -> {
                    val weights = listOf(8, 4, 2, 1)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "TENS DIGIT 8421 NIBBLE",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = NeonGreen
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            for (i in 0..3) {
                                BitSwitch(
                                    bitValue = uiState.translationBcdNibble0.getOrElse(i) { 0 },
                                    weight = weights[i],
                                    isDarkTheme = isDark,
                                    onToggle = { onToggleBcdBit(0, i) },
                                    testTag = "translation_bcd_0_$i"
                                )
                            }
                        }
                        Text(
                            text = "ONES DIGIT 8421 NIBBLE",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = NeonGreen
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            for (i in 0..3) {
                                BitSwitch(
                                    bitValue = uiState.translationBcdNibble1.getOrElse(i) { 0 },
                                    weight = weights[i],
                                    isDarkTheme = isDark,
                                    onToggle = { onToggleBcdBit(1, i) },
                                    testTag = "translation_bcd_1_$i"
                                )
                            }
                        }
                        val n0Val = uiState.translationBcdNibble0.mapIndexed { i, b -> b * weights[i] }.sum()
                        val n1Val = uiState.translationBcdNibble1.mapIndexed { i, b -> b * weights[i] }.sum()
                        Text(
                            text = "BCD Output: ${uiState.translationBcdNibble0.joinToString("")} ${uiState.translationBcdNibble1.joinToString("")} (Nibbles: $n0Val | $n1Val)",
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = if (n0Val > 9 || n1Val > 9) NeonPink else NeonGreen
                        )
                    }
                }

                TranslationInputMode.MORSE_KEYER -> {
                    val beaconColor by animateColorAsState(
                        targetValue = if (uiState.translationBeaconLit) NeonAmber else Color(0xFF334155),
                        animationSpec = tween(70),
                        label = "keyerBeacon"
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        LiquidWell(
                            modifier = Modifier.fillMaxWidth(),
                            isDarkTheme = isDark,
                            accentColor = NeonAmber,
                            cornerRadius = 12
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(beaconColor)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = uiState.translationAnswerInput.ifEmpty { "Tap • or — below…" },
                                        fontSize = 16.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = if (uiState.translationAnswerInput.isEmpty())
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        else NeonAmber
                                    )
                                }
                                IconButton(
                                    onClick = onBackspace,
                                    enabled = !uiState.translationSubmitted && uiState.translationAnswerInput.isNotEmpty(),
                                    modifier = Modifier.testTag("morse_key_backspace")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                                        contentDescription = "Backspace",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MorseKeyButton(
                                label = "• DOT",
                                accent = NeonCyan,
                                isDark = isDark,
                                enabled = !uiState.translationSubmitted,
                                onClick = { onAppendMorse(".") },
                                modifier = Modifier.weight(1f).testTag("morse_key_dot")
                            )
                            MorseKeyButton(
                                label = "— DASH",
                                accent = NeonAmber,
                                isDark = isDark,
                                enabled = !uiState.translationSubmitted,
                                onClick = { onAppendMorse("-") },
                                modifier = Modifier.weight(1f).testTag("morse_key_dash")
                            )
                            MorseKeyButton(
                                label = "GAP",
                                accent = NeonPurple,
                                isDark = isDark,
                                enabled = !uiState.translationSubmitted,
                                onClick = { onAppendMorse(" ") },
                                modifier = Modifier.weight(0.85f).testTag("morse_key_space")
                            )
                        }
                    }
                }

                TranslationInputMode.TEXT_INPUT -> {
                    OutlinedTextField(
                        value = uiState.translationAnswerInput,
                        onValueChange = onAnswerInputChange,
                        enabled = !uiState.translationSubmitted,
                        singleLine = true,
                        label = { Text("Enter translation...") },
                        textStyle = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = categoryColor,
                            unfocusedBorderColor = if (isDark) Color(0xFF334155) else Color(0xFFCBD5E1)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("translation_text_input")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { showHint = !showHint },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("translation_hint_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = NeonAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (showHint) "Hide Hint" else "Need a Hint?",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = NeonAmber
                    )
                }

                if (challenge.inputMode == TranslationInputMode.MORSE_KEYER && !uiState.translationSubmitted) {
                    TextButton(
                        onClick = onClearInput,
                        modifier = Modifier.testTag("translation_clear_keyer_button")
                    ) {
                        Text("Clear Keyer", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    }
                }
            }

            AnimatedVisibility(visible = showHint) {
                Text(
                    text = challenge.hintText,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(NeonAmber.copy(alpha = 0.1f))
                        .padding(10.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (!uiState.translationSubmitted) {
                Button(
                    onClick = onSubmit,
                    enabled = uiState.translationAnswerInput.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = categoryColor,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("translation_submit_button")
                ) {
                    Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Check Translation",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Button(
                    onClick = onNext,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonGreen,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("translation_next_button")
                ) {
                    Text(
                        text = if (uiState.translationIndex >= uiState.translationDeck.size - 1)
                            "Finish Test"
                        else
                            "Next Translation",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun MorseKeyButton(
    label: String,
    accent: Color,
    isDark: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = accent.copy(alpha = if (isDark) 0.18f else 0.14f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold,
                color = if (isDark) accent else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun TelemetryStat(
    label: String,
    value: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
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
