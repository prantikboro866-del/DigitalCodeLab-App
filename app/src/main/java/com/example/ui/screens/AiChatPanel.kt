package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AiModelTier
import com.example.data.ChatMessage
import com.example.data.TutorRole
import com.example.ui.components.CyberBadge
import com.example.ui.components.GlassCard
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonPurple
import com.example.ui.viewmodel.AiLabUiState
import com.example.ui.viewmodel.LabUiState

@Composable
fun AiChatPanel(
    aiState: AiLabUiState,
    labState: LabUiState,
    onSelectTier: (AiModelTier) -> Unit,
    onSelectRole: (TutorRole) -> Unit,
    onToggleSearchGrounding: () -> Unit,
    onInputChange: (String) -> Unit,
    onSend: (String?) -> Unit,
    onClearChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = labState.isDarkTheme
    val listState = rememberLazyListState()

    LaunchedEffect(aiState.chatMessages.size, aiState.chatMessages.lastOrNull()?.text?.length) {
        if (aiState.chatMessages.isNotEmpty()) {
            listState.animateScrollToItem(aiState.chatMessages.lastIndex)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // --- MODEL TIER & SYSTEM ROLE CONTROLS ---
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            accentColor = NeonPurple,
            isDarkTheme = isDark,
            enableBreathing = false,
            testTag = "chat_config_card"
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Psychology,
                            contentDescription = null,
                            tint = NeonPurple,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "MODEL TIER & TUTOR ROLE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = NeonPurple
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Public,
                            contentDescription = "Google Search Grounding",
                            tint = if (aiState.chatSearchGroundingEnabled) NeonAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Search",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = if (aiState.chatSearchGroundingEnabled) NeonAmber else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Switch(
                            checked = aiState.chatSearchGroundingEnabled,
                            onCheckedChange = { onToggleSearchGrounding() },
                            modifier = Modifier.testTag("chat_search_toggle"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = NeonAmber,
                                checkedTrackColor = NeonAmber.copy(alpha = 0.35f)
                            )
                        )
                    }
                }

                // 4 Model Tiers (Fast, General, Complex, Deep)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AiModelTier.entries.forEach { tier ->
                        val selected = aiState.selectedTier == tier
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectTier(tier) },
                            label = {
                                Text(
                                    text = "${tier.shortLabel} · ${tier.fullLabel}",
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonCyan.copy(alpha = 0.22f),
                                selectedLabelColor = if (isDark) NeonCyan else MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("tier_${tier.name.lowercase()}")
                        )
                    }
                }

                // Tutor Role System Instruction Selector + Clear button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TutorRole.entries.forEach { role ->
                        val selected = aiState.selectedRole == role
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectRole(role) },
                            label = {
                                Text(
                                    text = role.title,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonPurple.copy(alpha = 0.25f),
                                selectedLabelColor = if (isDark) NeonPurple else MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("role_${role.name.lowercase()}")
                        )
                    }

                    IconButton(
                        onClick = onClearChat,
                        modifier = Modifier.testTag("clear_chat_button")
                    ) {
                        Icon(
                            Icons.Default.DeleteSweep,
                            contentDescription = "Clear conversation",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // --- QUICK LAB CONTEXT PROMPTS ---
        val activeMatrixRowHex = labState.matrixGrid.firstOrNull()
            ?.fold(0) { acc, b -> (acc shl 1) or (if (b) 1 else 0) }
            ?.let { "0x" + it.toString(16).uppercase().padStart(if (labState.matrixSize == 16) 4 else 2, '0') }
            ?: "0x00"
        val currentBinaryDecimal = labState.binaryBits.fold(0) { acc, bit -> (acc shl 1) or bit }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val quickPrompts = listOf(
                "Explain ASCII '${labState.asciiSingleChar}'" to "Break down ASCII character '${labState.asciiSingleChar}' into Decimal, 8-bit Binary, Hex, and why bit 5 controls case.",
                "Analyze BCD ${labState.bcdInput}" to "Walk me through Binary-Coded Decimal for ${labState.bcdInput} vs pure binary, and why nibbles 1010–1111 are invalid.",
                "Inspect ${labState.matrixSize}×${labState.matrixSize} Matrix" to "I have a ${labState.matrixSize}x${labState.matrixSize} LED matrix whose top row is $activeMatrixRowHex. Explain how row multiplexing scans this.",
                "Binary $currentBinaryDecimal Lab" to "Explain how the 8-bit switchboard value $currentBinaryDecimal (${labState.binaryBits.joinToString("")}) differs in unsigned vs two's complement signed mode."
            )
            quickPrompts.forEach { (label, prompt) ->
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(enabled = !aiState.isChatLoading) { onSend(prompt) },
                    color = if (isDark) Color(0xFF1E293B) else Color(0xFFE2E8F0),
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.25f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = label,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = if (isDark) NeonCyan else MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // --- ERROR BANNER ---
        if (aiState.chatError != null) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp)
                    .testTag("chat_error_banner"),
                color = NeonPink.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, NeonPink.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Error: ${aiState.chatError}",
                    modifier = Modifier.padding(10.dp),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = NeonPink
                )
            }
        }

        // --- CHAT MESSAGE THREAD ---
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("chat_message_list"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(aiState.chatMessages, key = { it.id }) { msg ->
                ChatMessageBubble(message = msg, isDark = isDark)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // --- INPUT BAR ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = aiState.chatInput,
                onValueChange = onInputChange,
                placeholder = {
                    Text(
                        text = "Ask ${aiState.selectedRole.title} (${aiState.selectedTier.shortLabel})...",
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                },
                singleLine = false,
                maxLines = 3,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSend(null) }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = NeonCyan.copy(alpha = 0.35f)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_field")
            )

            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(enabled = !aiState.isChatLoading && aiState.chatInput.isNotBlank()) {
                        onSend(null)
                    }
                    .testTag("chat_send_button"),
                color = if (aiState.chatInput.isNotBlank() && !aiState.isChatLoading) {
                    NeonCyan
                } else {
                    if (isDark) Color(0xFF1E293B) else Color(0xFFCBD5E1)
                },
                shape = CircleShape
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (aiState.isChatLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = NeonCyan
                        )
                    } else {
                        Icon(
                            Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send message",
                            tint = if (aiState.chatInput.isNotBlank()) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChatMessageBubble(
    message: ChatMessage,
    isDark: Boolean
) {
    val uriHandler = LocalUriHandler.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        if (message.isUser) {
            Surface(
                modifier = Modifier.widthIn(max = 300.dp),
                shape = RoundedCornerShape(16.dp, 4.dp, 16.dp, 16.dp),
                color = NeonCyan.copy(alpha = if (isDark) 0.22f else 0.16f),
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f))
            ) {
                Text(
                    text = message.text,
                    modifier = Modifier.padding(12.dp),
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 18.sp
                )
            }
        } else {
            GlassCard(
                modifier = Modifier.fillMaxWidth(0.94f),
                accentColor = if (message.sources.isNotEmpty()) NeonAmber else NeonCyan,
                isDarkTheme = isDark,
                enableBreathing = message.isStreaming,
                shapeRadius = 14
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.SmartToy,
                                contentDescription = null,
                                tint = NeonCyan,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "GEMINI TUTOR",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = NeonCyan
                            )
                        }
                        if (!message.modelLabel.isNullOrBlank()) {
                            CyberBadge(
                                text = message.modelLabel,
                                color = if (message.sources.isNotEmpty()) NeonAmber else NeonPurple
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (message.text.isBlank() && message.isStreaming) {
                            "Computing response..."
                        } else {
                            message.text + if (message.isStreaming) " ▍" else ""
                        },
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 19.sp
                    )

                    // Grounding sources if Google Search was used
                    if (message.sources.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "GOOGLE SEARCH SOURCES",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = NeonAmber
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            message.sources.take(4).forEach { source ->
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            runCatching { uriHandler.openUri(source.uri) }
                                        },
                                    color = NeonAmber.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, NeonAmber.copy(alpha = 0.4f)),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = source.domain.ifBlank { source.title },
                                            fontSize = 10.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = NeonAmber
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Icon(
                                            Icons.Default.OpenInNew,
                                            contentDescription = "Open source",
                                            tint = NeonAmber,
                                            modifier = Modifier.size(10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
