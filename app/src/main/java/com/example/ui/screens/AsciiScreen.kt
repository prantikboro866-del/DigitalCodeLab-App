package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AsciiEntry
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
fun AsciiScreen(
    uiState: LabUiState,
    onSingleCharChange: (String) -> Unit,
    onMultiTextChange: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = uiState.isDarkTheme
    var selectedFilterTab by remember { mutableIntStateOf(0) } // 0: All, 1: Printable, 2: Control
    val singleChar = uiState.asciiSingleChar.ifEmpty { "A" }
    val entry = CodeRepository.charToAscii(singleChar[0])

    val filteredAsciiList = remember(uiState.asciiSearchQuery, selectedFilterTab) {
        CodeRepository.asciiEntries.filter { item ->
            val matchesFilter = when (selectedFilterTab) {
                1 -> item.isPrintable
                2 -> !item.isPrintable
                else -> true
            }
            val q = uiState.asciiSearchQuery.trim().lowercase()
            val matchesSearch = q.isEmpty() ||
                item.charLabel.lowercase().contains(q) ||
                item.decimal.toString().contains(q) ||
                item.hex.lowercase().contains(q) ||
                item.description.lowercase().contains(q)
            matchesFilter && matchesSearch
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
            // Lab Title Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ASCII CODE SIMULATOR",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = if (isDark) NeonCyan else MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "7-bit character encoding pipeline",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                CyberBadge(text = "STANDARD 128", color = NeonGreen, icon = Icons.Default.Code)
            }
        }

        // --- SINGLE CHARACTER PIPELINE ---
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonCyan,
                isDarkTheme = isDark,
                testTag = "ascii_pipeline_card"
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "INTERACTIVE CONVERSION PIPELINE",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = NeonCyan
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Enter a character:",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = uiState.asciiSingleChar,
                            onValueChange = { onSingleCharChange(it) },
                            singleLine = true,
                            maxLines = 1,
                            modifier = Modifier
                                .width(80.dp)
                                .testTag("ascii_char_input"),
                            textStyle = androidx.compose.ui.text.TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = if (isDark) Color(0xFF334155) else Color(0xFFCBD5E1)
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Step-by-Step animated pipeline cards
                    Text(
                        text = "Transformation Pipeline:",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontFamily = FontFamily.Monospace
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PipelineStep(
                            stage = "1. CHAR",
                            value = "'${entry.charLabel}'",
                            color = NeonCyan,
                            isVisible = uiState.asciiPipelineStep >= 0,
                            isDark = isDark
                        )
                        PipelineStep(
                            stage = "2. ASCII",
                            value = "Code ${entry.decimal}",
                            color = NeonGreen,
                            isVisible = uiState.asciiPipelineStep >= 1,
                            isDark = isDark
                        )
                        PipelineStep(
                            stage = "3. DECIMAL",
                            value = "${entry.decimal}",
                            color = NeonAmber,
                            isVisible = uiState.asciiPipelineStep >= 2,
                            isDark = isDark
                        )
                        PipelineStep(
                            stage = "4. BINARY",
                            value = entry.binary,
                            color = NeonPink,
                            isVisible = uiState.asciiPipelineStep >= 3,
                            isDark = isDark
                        )
                        PipelineStep(
                            stage = "5. HEX",
                            value = "0x${entry.hex}",
                            color = NeonPurple,
                            isVisible = uiState.asciiPipelineStep >= 4,
                            isDark = isDark
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Educational Bit Inspection
                    LiquidWell(
                        modifier = Modifier.fillMaxWidth(),
                        isDarkTheme = isDark,
                        accentColor = NeonGreen,
                        cornerRadius = 12
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "BIT BREAKDOWN (8-BIT BYTE)",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = NeonGreen
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                val weights = listOf(128, 64, 32, 16, 8, 4, 2, 1)
                                entry.binary.forEachIndexed { i, bit ->
                                    val isBit1 = bit == '1'
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "${weights[i]}",
                                            fontSize = 9.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(
                                                    if (isBit1) NeonCyan.copy(alpha = 0.85f)
                                                    else (if (isDark) Color(0x881E293B) else Color(0xCCE2E8F0))
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = bit.toString(),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace,
                                                color = if (isBit1) Color.Black else (if (isDark) Color.White else Color.Black)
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

        // --- FULL TEXT MESSAGE ENCODER ---
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonGreen,
                isDarkTheme = isDark,
                testTag = "ascii_multi_encoder_card"
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "MULTI-CHARACTER MESSAGE STREAM",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = NeonGreen
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = uiState.asciiMultiText,
                        onValueChange = { onMultiTextChange(it) },
                        label = { Text("Enter message (e.g. HELLO)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ascii_message_input"),
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonGreen,
                            unfocusedBorderColor = if (isDark) Color(0xFF334155) else Color(0xFFCBD5E1)
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    val cleanChars = remember(uiState.asciiMultiText) { uiState.asciiMultiText.toList() }
                    val decimals = remember(cleanChars) { cleanChars.map { it.code.coerceIn(0, 127) } }
                    val binaries = remember(decimals) { decimals.map { it.toString(2).padStart(8, '0') } }
                    val hexes = remember(decimals) { decimals.map { it.toString(16).uppercase().padStart(2, '0') } }

                    Text(
                        text = "Stream Flow:",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Stage 1: Characters
                    FlowStreamRow(label = "INPUT", items = cleanChars.map { "'$it'" }, color = NeonCyan, isDark = isDark)
                    Spacer(modifier = Modifier.height(6.dp))
                    // Stage 2: Decimals
                    FlowStreamRow(label = "DECIMAL", items = decimals.map { it.toString() }, color = NeonAmber, isDark = isDark)
                    Spacer(modifier = Modifier.height(6.dp))
                    // Stage 3: Binaries
                    FlowStreamRow(label = "BINARY", items = binaries, color = NeonGreen, isDark = isDark)
                    Spacer(modifier = Modifier.height(6.dp))
                    // Stage 4: Hex
                    FlowStreamRow(label = "HEX", items = hexes.map { "0x$it" }, color = NeonPurple, isDark = isDark)
                }
            }
        }

        // --- SEARCHABLE ASCII TABLE ---
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonPurple,
                isDarkTheme = isDark,
                testTag = "ascii_table_card"
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "STANDARD ASCII REFERENCE TABLE",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = NeonPurple
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = uiState.asciiSearchQuery,
                        onValueChange = { onSearchChange(it) },
                        placeholder = { Text("Search by char, decimal, hex, or name...") },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = NeonPurple)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ascii_search_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonPurple,
                            unfocusedBorderColor = if (isDark) Color(0xFF334155) else Color(0xFFCBD5E1)
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Tab filter
                    ScrollableTabRow(
                        selectedTabIndex = selectedFilterTab,
                        edgePadding = 0.dp,
                        containerColor = Color.Transparent,
                        contentColor = NeonPurple
                    ) {
                        Tab(
                            selected = selectedFilterTab == 0,
                            onClick = { selectedFilterTab = 0 },
                            text = { Text("All (128)", fontSize = 11.sp, fontFamily = FontFamily.Monospace) },
                            modifier = Modifier.testTag("ascii_filter_all")
                        )
                        Tab(
                            selected = selectedFilterTab == 1,
                            onClick = { selectedFilterTab = 1 },
                            text = { Text("Printable", fontSize = 11.sp, fontFamily = FontFamily.Monospace) },
                            modifier = Modifier.testTag("ascii_filter_printable")
                        )
                        Tab(
                            selected = selectedFilterTab == 2,
                            onClick = { selectedFilterTab = 2 },
                            text = { Text("Control Codes", fontSize = 11.sp, fontFamily = FontFamily.Monospace) },
                            modifier = Modifier.testTag("ascii_filter_control")
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Table Header
                    LiquidWell(
                        modifier = Modifier.fillMaxWidth(),
                        isDarkTheme = isDark,
                        accentColor = NeonPurple,
                        cornerRadius = 8
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("CHAR", modifier = Modifier.width(50.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            Text("DEC", modifier = Modifier.width(42.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            Text("HEX", modifier = Modifier.width(42.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            Text("BINARY", modifier = Modifier.width(80.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            Text("INFO", modifier = Modifier.weight(1f), fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }

        // Table Rows
        items(filteredAsciiList.take(30), key = { it.decimal }) { item ->
            AsciiTableRowItem(item = item, isDark = isDark, onClick = {
                if (item.isPrintable && item.charLabel.length == 1) {
                    onSingleCharChange(item.charLabel)
                }
            })
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PipelineStep(
    stage: String,
    value: String,
    color: Color,
    isVisible: Boolean,
    isDark: Boolean
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn() + slideInVertically { it / 2 }
    ) {
        LiquidWell(
            isDarkTheme = isDark,
            accentColor = color,
            cornerRadius = 10
        ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                Text(
                    text = stage,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    color = color,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = value,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowStreamRow(label: String, items: List<String>, color: Color, isDark: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$label:",
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            color = color,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(65.dp)
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items.forEach { v ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isDark) Color(0x880B1426) else Color(0xCCE2E8F0))
                        .border(0.75.dp, color.copy(alpha = 0.28f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = v,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun AsciiTableRowItem(item: AsciiEntry, isDark: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag("ascii_row_${item.decimal}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = item.charLabel,
            modifier = Modifier.width(50.dp),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            color = if (item.isPrintable) NeonCyan else NeonPink
        )
        Text(
            text = "${item.decimal}",
            modifier = Modifier.width(42.dp),
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = item.hex,
            modifier = Modifier.width(42.dp),
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            color = NeonAmber
        )
        Text(
            text = item.binary,
            modifier = Modifier.width(80.dp),
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            color = NeonGreen
        )
        Text(
            text = item.description,
            modifier = Modifier.weight(1f),
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}
