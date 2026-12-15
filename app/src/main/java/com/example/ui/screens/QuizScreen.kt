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
import com.example.data.CodeRepository
import com.example.data.QuestionType
import com.example.data.QuizQuestion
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
fun QuizScreen(
    uiState: LabUiState,
    filteredQuestions: List<QuizQuestion>,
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
                        text = "INTERACTIVE QUIZ SYSTEM",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = if (isDark) NeonAmber else MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (!sessionDone && currentQuestion != null)
                            "Question ${uiState.currentQuizIndex + 1} of $totalInTopic (${uiState.selectedQuizTopic})"
                        else "Topic Complete!",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                CyberBadge(
                    text = "${uiState.quizScore} TOTAL PTS",
                    color = NeonAmber,
                    icon = Icons.Default.School
                )
            }
        }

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
                            text = "Results saved to local storage (SharedPreferences).",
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
                                    (uiState.quizCurrentSessionScore / (uiState.quizCurrentSessionTotal * 10f) * 100).toInt()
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
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isDark) Color(0xFF030712) else Color(0xFFF1F5F9))
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = currentQuestion.codeSnippet,
                                    fontSize = 13.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = NeonCyan,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        // --- PATTERN IDENTIFICATION 8x8 LED MATRIX PREVIEW ---
                        if (currentQuestion.questionType == QuestionType.PATTERN_IDENTIFICATION && currentQuestion.matrixPatternRows != null) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isDark) Color(0xFF030712) else Color(0xFFE2E8F0))
                                    .padding(12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    for (r in 0 until 8) {
                                        val rowVal = currentQuestion.matrixPatternRows.getOrElse(r) { 0 }
                                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                            for (c in 0 until 8) {
                                                val isLit = ((rowVal shr (7 - c)) and 1) == 1
                                                Box(
                                                    modifier = Modifier
                                                        .size(16.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (isLit) NeonPink else (if (isDark) Color(0xFF1E293B) else Color(0xFFCBD5E1))
                                                        )
                                                )
                                            }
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
                                            else -> if (isDark) Color(0xFF0F172A) else Color(0xFFF8FAFC)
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
                                    contentColor = Color.Black
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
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
                                    contentColor = Color.Black
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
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

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
