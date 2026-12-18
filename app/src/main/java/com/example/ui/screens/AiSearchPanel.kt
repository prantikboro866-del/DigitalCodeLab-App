package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.data.GroundingSource
import com.example.ui.components.CyberBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.LiquidWell
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.viewmodel.AiLabUiState
import com.example.ui.viewmodel.SearchUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiSearchPanel(
    aiState: AiLabUiState,
    isDark: Boolean,
    onInputChange: (String) -> Unit,
    onSearch: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonAmber,
                isDarkTheme = isDark,
                testTag = "search_grounding_input_card"
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Public,
                                contentDescription = null,
                                tint = NeonAmber,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "GOOGLE SEARCH GROUNDING",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = NeonAmber
                            )
                        }
                        CyberBadge(text = "4 HYDROGEN", color = NeonAmber)
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Query up-to-date standards, Unicode releases, LED driver hardware, and real-world telecommunications verified with live Google Search citations.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = aiState.searchInput,
                            onValueChange = onInputChange,
                            placeholder = {
                                Text(
                                    "Ask about live tech standards...",
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { onSearch(null) }),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonAmber,
                                unfocusedBorderColor = NeonAmber.copy(alpha = 0.4f)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("search_grounding_input")
                        )

                        Button(
                            onClick = { onSearch(null) },
                            enabled = aiState.searchInput.isNotBlank() && aiState.searchState !is SearchUiState.Loading,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonAmber,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("search_grounding_button")
                        ) {
                            Icon(Icons.Default.Search, contentDescription = "Search", modifier = Modifier.size(18.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "SUGGESTED RESEARCH QUERIES",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    val suggestions = listOf(
                        "What is the latest Unicode version and what new characters were added?",
                        "How are MAX7219 and HUB75 LED matrix drivers used today?",
                        "Where is Morse code still actively used in aviation and radio?",
                        "Why do modern financial mainframes still use Binary-Coded Decimal (BCD)?"
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        suggestions.forEachIndexed { idx, query ->
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onSearch(query) }
                                    .testTag("search_suggestion_$idx"),
                                color = if (isDark) Color(0x88142038) else Color(0xCCF1F5F9),
                                border = BorderStroke(1.dp, NeonAmber.copy(alpha = 0.35f)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = query,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- SEARCH RESULTS DISPLAY ---
        item {
            when (val state = aiState.searchState) {
                is SearchUiState.Idle -> {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        accentColor = NeonCyan,
                        isDarkTheme = isDark,
                        enableBreathing = false
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.Public,
                                contentDescription = null,
                                tint = NeonAmber,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Ready to Ground with Google Search",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tap a suggested query above or enter any topic to fetch verified web sources.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                is SearchUiState.Loading -> {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        accentColor = NeonAmber,
                        isDarkTheme = isDark
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                color = NeonAmber,
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Searching web & synthesizing answer...",
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                color = NeonAmber
                            )
                        }
                    }
                }

                is SearchUiState.Error -> {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        accentColor = NeonPink,
                        isDarkTheme = isDark,
                        testTag = "search_error_card"
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "SEARCH GROUNDING ERROR",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = NeonPink
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = state.message,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                is SearchUiState.Streaming -> {
                    GroundedAnswerCard(
                        answer = state.answer + " ▍",
                        modelUsed = state.modelUsed,
                        searchQueries = state.searchQueries,
                        sources = state.sources,
                        isDark = isDark,
                        onOpenSource = { uri -> runCatching { uriHandler.openUri(uri) } }
                    )
                }

                is SearchUiState.Success -> {
                    GroundedAnswerCard(
                        answer = state.answer,
                        modelUsed = state.modelUsed,
                        searchQueries = state.searchQueries,
                        sources = state.sources,
                        isDark = isDark,
                        onOpenSource = { uri -> runCatching { uriHandler.openUri(uri) } }
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GroundedAnswerCard(
    answer: String,
    modelUsed: String,
    searchQueries: List<String>,
    sources: List<GroundingSource>,
    isDark: Boolean,
    onOpenSource: (String) -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        accentColor = NeonGreen,
        isDarkTheme = isDark,
        testTag = "search_grounding_result_card"
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Verified,
                        contentDescription = null,
                        tint = NeonGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "GROUNDED RESPONSE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = NeonGreen
                    )
                }
                CyberBadge(text = modelUsed, color = NeonAmber)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = answer,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 20.sp
            )

            if (searchQueries.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "GOOGLE SEARCH QUERIES EXECUTED",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = NeonCyan
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    searchQueries.forEach { q ->
                        CyberBadge(text = q, color = NeonCyan, icon = Icons.Default.Search)
                    }
                }
            }

            if (sources.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "VERIFIED WEB SOURCES (${sources.size})",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = NeonAmber
                )
                Spacer(modifier = Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    sources.forEach { src ->
                        LiquidWell(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenSource(src.uri) },
                            isDarkTheme = isDark,
                            accentColor = NeonAmber,
                            cornerRadius = 10
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = src.title,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = src.domain.ifBlank { src.uri },
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = NeonAmber,
                                        maxLines = 1
                                    )
                                }
                                Icon(
                                    Icons.Default.OpenInNew,
                                    contentDescription = "Open web source",
                                    tint = NeonAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
