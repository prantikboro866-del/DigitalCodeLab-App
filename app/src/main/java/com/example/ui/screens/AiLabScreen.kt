package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.example.data.AiLabTab
import com.example.data.AiModelTier
import com.example.data.LiveVoiceStatus
import com.example.data.TutorRole
import com.example.ui.components.CyberBadge
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPurple
import com.example.ui.viewmodel.AiLabUiState
import com.example.ui.viewmodel.LabUiState

@Composable
fun AiLabScreen(
    aiState: AiLabUiState,
    labState: LabUiState,
    onSelectTab: (AiLabTab) -> Unit,
    onSelectTier: (AiModelTier) -> Unit,
    onSelectRole: (TutorRole) -> Unit,
    onToggleChatSearchGrounding: () -> Unit,
    onChatInputChange: (String) -> Unit,
    onSendChat: (String?) -> Unit,
    onClearChat: () -> Unit,
    onSearchInputChange: (String) -> Unit,
    onPerformSearch: (String?) -> Unit,
    onStartLiveVoice: () -> Unit,
    onStopLiveVoice: () -> Unit,
    onSendVoiceContext: (String) -> Unit,
    onClearVoiceTranscripts: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = labState.isDarkTheme

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // --- HEADER ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "GEMINI AI LABORATORY",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = if (isDark) NeonCyan else MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Multi-turn Tutor · Search Grounding · Live Voice",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            CyberBadge(
                text = if (aiState.voiceStatus == LiveVoiceStatus.ACTIVE) "LIVE AUDIO" else "AI LOGIC",
                color = if (aiState.voiceStatus == LiveVoiceStatus.ACTIVE) NeonGreen else NeonPurple,
                icon = Icons.Default.AutoAwesome
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // --- 3-MODE SEGMENTED SWITCHER ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ai_lab_tab_row"),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AiLabTab.entries.forEach { tab ->
                val isSelected = aiState.activeTab == tab
                val accent = when (tab) {
                    AiLabTab.CHAT -> NeonCyan
                    AiLabTab.SEARCH -> NeonAmber
                    AiLabTab.VOICE -> NeonGreen
                }
                val icon = when (tab) {
                    AiLabTab.CHAT -> Icons.Default.Forum
                    AiLabTab.SEARCH -> Icons.Default.Search
                    AiLabTab.VOICE -> Icons.Default.GraphicEq
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectTab(tab) }
                        .testTag("ai_tab_${tab.tag}"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) {
                        accent.copy(alpha = if (isDark) 0.20f else 0.14f)
                    } else {
                        if (isDark) Color(0x880E172A) else Color(0xCCFFFFFF)
                    },
                    border = BorderStroke(
                        width = if (isSelected) 1.25.dp else 0.9.dp,
                        color = if (isSelected) accent.copy(alpha = 0.75f)
                        else (if (isDark) Color.White.copy(alpha = 0.14f) else Color(0xFFCBD5E1))
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = tab.title,
                            tint = if (isSelected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = tab.title,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // --- TAB CONTENT ---
        when (aiState.activeTab) {
            AiLabTab.CHAT -> AiChatPanel(
                aiState = aiState,
                labState = labState,
                onSelectTier = onSelectTier,
                onSelectRole = onSelectRole,
                onToggleSearchGrounding = onToggleChatSearchGrounding,
                onInputChange = onChatInputChange,
                onSend = onSendChat,
                onClearChat = onClearChat,
                modifier = Modifier.weight(1f)
            )
            AiLabTab.SEARCH -> AiSearchPanel(
                aiState = aiState,
                isDark = isDark,
                onInputChange = onSearchInputChange,
                onSearch = onPerformSearch,
                modifier = Modifier.weight(1f)
            )
            AiLabTab.VOICE -> AiLiveVoicePanel(
                aiState = aiState,
                labState = labState,
                onStartVoice = onStartLiveVoice,
                onStopVoice = onStopLiveVoice,
                onSendVoiceContext = onSendVoiceContext,
                onClearTranscripts = onClearVoiceTranscripts,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
