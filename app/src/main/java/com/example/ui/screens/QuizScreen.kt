package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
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
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Surface
import com.example.data.CodeRepository
import com.example.data.QuestionType
import com.example.data.QuizQuestion
import com.example.data.QuizSectionTab
import com.example.data.TranslationCategory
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
fun QuizScreen(
    uiState: LabUiState,
    filteredQuestions: List<QuizQuestion>,
    onSelectSectionTab: (QuizSectionTab) -> Unit,
    onStartTranslationChallenge: (TranslationCategory, Boolean) -> Unit,
    onTranslationAnswerChange: (String) -> Unit,
    onToggleTranslationBit: (Int) -> Unit,
    onToggleTranslationBcdBit: (Int, Int) -> Unit,
    onAppendTranslationMorse: (String) -> Unit,
    onBackspaceTranslation: () -> Unit,
    onClearTranslationInput: () -> Unit,
    onPlayTranslationBeacon: () -> Unit,
    onSubmitTranslation: () -> Unit,
    onNextTranslation: () -> Unit,
    onSelectTopic: (String) -> Unit,
    onSelectOption: (Int) -> Unit,
    onFillInBlankChange: (String) -> Unit,
    onSubmitAnswer: () -> Unit,
    onNextQuestion: () -> Unit,
    onRestartSession: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = uiState.isDarkTheme
    val totalInTopic = filteredQuestions.size
    val currentQuestion = filteredQuestions.getOrNull(uiState.currentQuizIndex)
    val selectedOption = uiState.quizSelectedOption
    val isSubmitted = uiState.quizSubmitted
    val isCorrect = uiState.quizCorrect
    val sessionDone = uiState.quizSessionCompleted

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "QUIZ & TESTING",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = if (isDark) NeonAmber else MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (uiState.quizSectionTab == QuizSectionTab.TRANSLATION_TEST) {
                            "ASCII, BCD & Morse translation challenges"
                        } else if (!sessionDone && currentQuestion != null) {
                            "Question ${uiState.currentQuizIndex + 1} of $totalInTopic · ${uiState.selectedQuizTopic}"
                        } else "Topic Complete",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                CyberBadge(
                    text = "${uiState.quizScore} PTS",
                    color = NeonAmber,
                    icon = Icons.Default.School
                )
            }
        }

        // --- SECTION MODE SWITCHER (TRANSLATION TEST vs MODULE QUIZZES) ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuizSectionTab.entries.forEach { tab ->
                    val isSelected = uiState.quizSectionTab == tab
                    val accent = if (tab == QuizSectionTab.TRANSLATION_TEST) NeonCyan else NeonAmber
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectSectionTab(tab) }
                            .testTag("quiz_mode_${tab.name.lowercase()}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) {
                            accent.copy(alpha = if (isDark) 0.20f else 0.14f)
                        } else {
                            if (isDark) Color(0x660E172A) else Color(0x99FFFFFF)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) accent.copy(alpha = 0.7f)
                            else (if (isDark) Color.White.copy(alpha = 0.14f) else Color(0xFFCBD5E1))
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = tab.label,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) accent else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        if (uiState.quizSectionTab == QuizSectionTab.TRANSLATION_TEST) {
            translationTestItems(
                uiState = uiState,
                onStartChallenge = onStartTranslationChallenge,
                onAnswerInputChange = onTranslationAnswerChange,
                onToggleBit = onToggleTranslationBit,
                onToggleBcdBit = onToggleTranslationBcdBit,
                onAppendMorse = onAppendTranslationMorse,
                onBackspace = onBackspaceTranslation,
                onClearInput = onClearTranslationInput,
                onPlayBeacon = onPlayTranslationBeacon,
                onSubmit = onSubmitTranslation,
                onNext = onNextTranslation
            )
        } else {
            // --- MODULE TOPIC SELECTOR TABS ---
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentColor = NeonCyan,
                    isDarkTheme = isDark,
                    testTag = "quiz_topic_selector_card"
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "SELECT LEARNING MODULE TO TEST",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = NeonCyan
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        ScrollableTabRow(
                            selectedTabIndex = CodeRepository.quizTopics.indexOf(uiState.selectedQuizTopic).coerceAtLeast(0),
                            edgePadding = 0.dp,
                            containerColor = Color.Transparent,
                            contentColor = NeonCyan
                        ) {
                            CodeRepository.quizTopics.forEach { topic ->
                                val isSelected = uiState.selectedQuizTopic.equals(topic, ignoreCase = true)
                                val topicScore = uiState.topicScores[topic]
                                Tab(
                                    selected = isSelected,
                                    onClick = { onSelectTopic(topic) },
                                    modifier = Modifier.testTag("quiz_topic_${topic.lowercase().replace(" ", "_")}"),
                                    text = {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = topic,
                                                fontSize = 11.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                            )
                                            if (topicScore != null) {
                                                Text(
                                                    text = "${topicScore.first}pts (${topicScore.second} ans)",
                                                    fontSize = 9.sp,
                                                    color = if (isSelected) NeonGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // --- SESSION SUMMARY CARD (WHEN FINISHED) ---
            if (sessionDone) {
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        accentColor = NeonGreen,
                        isDarkTheme = isDark,
                        testTag = "quiz_completed_card"
                    ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = NeonGreen,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "MODULE QUIZ COMPLETED!",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            color = NeonGreen
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Results synced to your cloud account and local cache.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${uiState.quizCurrentSessionScore} pts",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Monospace,
                                    color = NeonCyan
                                )
                                Text("Session Score", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${uiState.quizCurrentSessionTotal} / $totalInTopic",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Monospace,
                                    color = NeonPink
                                )
                                Text("Completed", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                val acc = if (uiState.quizCurrentSessionTotal > 0)
                                    (uiState.quizCurrentSessionScore / (uiState.quizCurrentSessionTotal * 10f) * 100).toInt().coerceIn(0, 100)
                                else 100
                                Text(
                                    text = "$acc%",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Monospace,
                                    color = NeonAmber
                                )
                                Text("Accuracy", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = onRestartSession,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonGreen,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("restart_quiz_button")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Retake Quiz / Practice Again",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        } else if (currentQuestion != null) {
            // --- ACTIVE QUESTION CARD ---
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentColor = NeonCyan,
                    isDarkTheme = isDark,
                    testTag = "quiz_question_card"
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CyberBadge(
                                text = "TOPIC: ${currentQuestion.topic.uppercase()}",
                                color = NeonPurple
                            )
                            val typeLabel = when (currentQuestion.questionType) {
                                QuestionType.MULTIPLE_CHOICE -> "MULTIPLE CHOICE"
                                QuestionType.TRUE_FALSE -> "TRUE / FALSE"
                                QuestionType.FILL_IN_BLANK -> "FILL-IN-THE-BLANK"
                                QuestionType.PATTERN_IDENTIFICATION -> "PATTERN MATRIX"
                            }
                            CyberBadge(
                                text = typeLabel,
                                color = NeonAmber
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = currentQuestion.question,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 22.sp
                        )

                        if (currentQuestion.codeSnippet != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            LiquidWell(
                                modifier = Modifier.fillMaxWidth(),
                                isDarkTheme = isDark,
                                accentColor = NeonCyan,
                                cornerRadius = 10
                            ) {
                                Text(
                                    text = currentQuestion.codeSnippet,
                                    modifier = Modifier.padding(10.dp),
                                    fontSize = 13.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = NeonCyan,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        // --- PATTERN IDENTIFICATION 8x8 LED MATRIX PREVIEW (SINGLE CANVAS) ---
                        if (currentQuestion.questionType == QuestionType.PATTERN_IDENTIFICATION && currentQuestion.matrixPatternRows != null) {
                            Spacer(modifier = Modifier.height(14.dp))
                            val offLedColor = if (isDark) Color(0xFF1E293B) else Color(0xFFCBD5E1)
                            LiquidWell(
                                modifier = Modifier.fillMaxWidth(),
                                isDarkTheme = isDark,
                                accentColor = NeonPink,
                                cornerRadius = 12,
                                contentAlignment = Alignment.Center
                            ) {
                                androidx.compose.foundation.Canvas(
                                    modifier = Modifier
                                        .padding(12.dp)
                                        .size(152.dp)
                                ) {
                                    val step = size.width / 8f
                                    val rPx = step * 0.36f
                                    for (r in 0 until 8) {
                                        val rowVal = currentQuestion.matrixPatternRows.getOrElse(r) { 0 }
                                        val cy = r * step + step * 0.5f
                                        for (c in 0 until 8) {
                                            val isLit = ((rowVal shr (7 - c)) and 1) == 1
                                            drawCircle(
                                                color = if (isLit) NeonPink else offLedColor,
                                                radius = rPx,
                                                center = androidx.compose.ui.geometry.Offset(c * step + step * 0.5f, cy)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // --- QUESTION INTERFACE ACCORDING TO TYPE ---
                        when (currentQuestion.questionType) {
                            QuestionType.FILL_IN_BLANK -> {
                                Column {
                                    OutlinedTextField(
                                        value = uiState.quizFillInBlankInput,
                                        onValueChange = onFillInBlankChange,
                                        enabled = !isSubmitted,
                                        label = { Text("Type your answer here...") },
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("quiz_fill_in_blank_input"),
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
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Example: Type the binary, decimal, or character directly.",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            QuestionType.MULTIPLE_CHOICE,
                            QuestionType.TRUE_FALSE,
                            QuestionType.PATTERN_IDENTIFICATION -> {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    currentQuestion.options.forEachIndexed { index, optionText ->
                                        val isSelected = selectedOption == index
                                        val isCorrectOption = index == currentQuestion.correctIndex

                                        val borderColor = when {
                                            isSubmitted && isCorrectOption -> NeonGreen
                                            isSubmitted && isSelected && !isCorrectOption -> NeonPink
                                            isSelected -> NeonCyan
                                            else -> if (isDark) Color(0xFF334155) else Color(0xFFCBD5E1)
                                        }

                                        val bgColor = when {
                                            isSubmitted && isCorrectOption -> NeonGreen.copy(alpha = 0.15f)
                                            isSubmitted && isSelected && !isCorrectOption -> NeonPink.copy(alpha = 0.15f)
                                            isSelected -> NeonCyan.copy(alpha = 0.15f)
                                            else -> if (isDark) Color(0x880B1426) else Color(0xCCF8FAFC)
                                        }

                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(bgColor)
                                                .border(1.dp, borderColor, RoundedCornerShape(8.dp))
                                                .clickable(enabled = !isSubmitted) { onSelectOption(index) }
                                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                                .testTag("quiz_option_$index")
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(24.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (isSelected) NeonCyan else Color.Transparent
                                                        )
                                                        .border(1.dp, borderColor, CircleShape),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = ('A' + index).toString(),
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        fontFamily = FontFamily.Monospace,
                                                        color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface
                                                    )
                                                }

                                                Spacer(modifier = Modifier.width(12.dp))

                                                Text(
                                                    text = optionText,
                                                    fontSize = 13.sp,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.weight(1f)
                                                )

                                                if (isSubmitted) {
                                                    if (isCorrectOption) {
                                                        Icon(
                                                            imageVector = Icons.Default.CheckCircle,
                                                            contentDescription = null,
                                                            tint = NeonGreen,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    } else if (isSelected) {
                                                        Icon(
                                                            imageVector = Icons.Default.Close,
                                                            contentDescription = null,
                                                            tint = NeonPink,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Submit or Next Button
                        val canSubmit = when (currentQuestion.questionType) {
                            QuestionType.FILL_IN_BLANK -> uiState.quizFillInBlankInput.isNotBlank()
                            else -> selectedOption != null
                        }

                        if (!isSubmitted) {
                            Button(
                                onClick = onSubmitAnswer,
                                enabled = canSubmit,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isDark) NeonCyan else MaterialTheme.colorScheme.primary,
                                    contentColor = if (isDark) Color(0xFF041C24) else Color.White
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("submit_quiz_button")
                            ) {
                                Text(
                                    "Submit Answer",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Button(
                                onClick = onNextQuestion,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NeonGreen,
                                    contentColor = Color(0xFF032116)
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("next_quiz_button")
                            ) {
                                Text(
                                    if (uiState.currentQuizIndex >= totalInTopic - 1) "View Final Score" else "Next Question",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            // --- IMMEDIATE DETAILED EXPLANATION FEEDBACK CARD ---
            item {
                AnimatedVisibility(visible = isSubmitted) {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        accentColor = if (isCorrect) NeonGreen else NeonPink,
                        isDarkTheme = isDark,
                        testTag = "quiz_feedback_card"
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Close,
                                    contentDescription = null,
                                    tint = if (isCorrect) NeonGreen else NeonPink,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isCorrect) "CORRECT! (+10 POINTS)" else "INCORRECT / TRY AGAIN",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (isCorrect) NeonGreen else NeonPink
                                )
                            }

                            if (currentQuestion.questionType == QuestionType.FILL_IN_BLANK && !isCorrect) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Accepted Answer: ${currentQuestion.acceptedAnswers.firstOrNull() ?: ""}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = NeonAmber
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Default.Lightbulb,
                                    contentDescription = null,
                                    tint = NeonAmber,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = currentQuestion.explanation,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 18.sp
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
