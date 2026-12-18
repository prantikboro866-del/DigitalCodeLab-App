package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CodeRepository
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
fun PlaygroundScreen(
    uiState: LabUiState,
    onInputModeChange: (String) -> Unit,
    onTextInputChange: (String) -> Unit,
    onBinaryInputChange: (String) -> Unit,
    onHexInputChange: (String) -> Unit,
    onDecimalInputChange: (String) -> Unit,
    onToggleBit: (Int) -> Unit,
    onToggleLogicA: () -> Unit,
    onToggleLogicB: () -> Unit,
    onSelectLogicGate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = uiState.isDarkTheme
    val pg = uiState.playground
    val firstChar = if (pg.textInput.isNotEmpty()) pg.textInput[0] else 'A'
    val decVal = (pg.decimalInput.toIntOrNull() ?: 0).coerceIn(0, 255)
    val asciiEntry = androidx.compose.runtime.remember(decVal, firstChar) {
        CodeRepository.charToAscii(if (decVal in 0..127) decVal.toChar() else firstChar)
    }
    val bcdDigits = androidx.compose.runtime.remember(decVal) {
        CodeRepository.decimalToBcd(decVal.toString())
    }
    val morseRep = androidx.compose.runtime.remember(pg.textInput, firstChar) {
        CodeRepository.textToMorse(pg.textInput.ifEmpty { firstChar.toString() })
    }

    // Find glyph matching character
    val glyphPreset = androidx.compose.runtime.remember(firstChar) {
        CodeRepository.matrixPresets.find {
            it.name.endsWith("$firstChar", ignoreCase = true)
        } ?: CodeRepository.matrixPresets[0]
    }

    // Digital logic evaluation
    val inA = pg.logicGateA
    val inB = pg.logicGateB
    val logicOut = when (pg.selectedLogicGate) {
        "AND" -> inA && inB
        "OR" -> inA || inB
        "XOR" -> inA xor inB
        "NAND" -> !(inA && inB)
        "NOR" -> !(inA || inB)
        else -> inA && inB
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 680.dp

        if (isWideScreen) {
            // Tablet / Desktop Split-Panel: Left Side Input | Right Side Live Visualizations
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // LEFT PANEL: Controls & User Input
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        LeftInputPanel(
                            uiState = uiState,
                            isDark = isDark,
                            onInputModeChange = onInputModeChange,
                            onTextInputChange = onTextInputChange,
                            onBinaryInputChange = onBinaryInputChange,
                            onHexInputChange = onHexInputChange,
                            onDecimalInputChange = onDecimalInputChange,
                            onToggleBit = onToggleBit,
                            onToggleLogicA = onToggleLogicA,
                            onToggleLogicB = onToggleLogicB,
                            onSelectLogicGate = onSelectLogicGate
                        )
                    }
                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }

                // RIGHT PANEL: Dynamic Live Visualizations & Hardware Signal Breakdown
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        RightVisualizationPanel(
                            uiState = uiState,
                            isDark = isDark,
                            firstChar = firstChar,
                            decVal = decVal,
                            asciiEntry = asciiEntry,
                            bcdDigits = bcdDigits,
                            morseRep = morseRep,
                            glyphPreset = glyphPreset,
                            inA = inA,
                            inB = inB,
                            logicOut = logicOut
                        )
                    }
                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }
        } else {
            // Mobile Split-Panel (Stacked Top-to-Bottom sections with immediate feedback)
            LazyColumn(
                modifier = Modifier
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
                                text = "CODE PLAYGROUND",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = if (isDark) NeonCyan else MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Split-panel interactive hardware sandbox",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        CyberBadge(text = "LIVE SANDBOX", color = NeonCyan, icon = Icons.Default.Tune)
                    }
                }

                item {
                    LeftInputPanel(
                        uiState = uiState,
                        isDark = isDark,
                        onInputModeChange = onInputModeChange,
                        onTextInputChange = onTextInputChange,
                        onBinaryInputChange = onBinaryInputChange,
                        onHexInputChange = onHexInputChange,
                        onDecimalInputChange = onDecimalInputChange,
                        onToggleBit = onToggleBit,
                        onToggleLogicA = onToggleLogicA,
                        onToggleLogicB = onToggleLogicB,
                        onSelectLogicGate = onSelectLogicGate
                    )
                }

                item {
                    RightVisualizationPanel(
                        uiState = uiState,
                        isDark = isDark,
                        firstChar = firstChar,
                        decVal = decVal,
                        asciiEntry = asciiEntry,
                        bcdDigits = bcdDigits,
                        morseRep = morseRep,
                        glyphPreset = glyphPreset,
                        inA = inA,
                        inB = inB,
                        logicOut = logicOut
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LeftInputPanel(
    uiState: LabUiState,
    isDark: Boolean,
    onInputModeChange: (String) -> Unit,
    onTextInputChange: (String) -> Unit,
    onBinaryInputChange: (String) -> Unit,
    onHexInputChange: (String) -> Unit,
    onDecimalInputChange: (String) -> Unit,
    onToggleBit: (Int) -> Unit,
    onToggleLogicA: () -> Unit,
    onToggleLogicB: () -> Unit,
    onSelectLogicGate: (String) -> Unit
) {
    val pg = uiState.playground
    val bitWeights = listOf(128, 64, 32, 16, 8, 4, 2, 1)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // --- PANEL 1: INPUT CONTROLS ---
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            accentColor = NeonCyan,
            isDarkTheme = isDark,
            testTag = "playground_input_panel"
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "INPUT CONTROLS (LEFT PANEL)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = NeonCyan
                    )
                    CyberBadge(text = "LIVE SYNC", color = NeonGreen)
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Input Mode Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("TEXT", "BINARY", "HEX", "DECIMAL").forEach { mode ->
                        val isSelected = pg.inputMode == mode
                        FilterChip(
                            selected = isSelected,
                            onClick = { onInputModeChange(mode) },
                            label = { Text(mode, fontSize = 11.sp, fontFamily = FontFamily.Monospace) },
                            modifier = Modifier.testTag("playground_mode_$mode"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonCyan.copy(alpha = 0.25f),
                                selectedLabelColor = NeonCyan
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Dynamic Input Field based on Mode
                when (pg.inputMode) {
                    "TEXT" -> {
                        OutlinedTextField(
                            value = pg.textInput,
                            onValueChange = onTextInputChange,
                            label = { Text("Character / Text (e.g. A, SOS)") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("playground_text_field"),
                            textStyle = androidx.compose.ui.text.TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = if (isDark) Color(0xFF334155) else Color(0xFFCBD5E1)
                            )
                        )
                    }
                    "BINARY" -> {
                        OutlinedTextField(
                            value = pg.binaryInput,
                            onValueChange = onBinaryInputChange,
                            label = { Text("8-Bit Binary (e.g. 01000001)") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("playground_binary_field"),
                            textStyle = androidx.compose.ui.text.TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonGreen,
                                unfocusedBorderColor = if (isDark) Color(0xFF334155) else Color(0xFFCBD5E1)
                            )
                        )
                    }
                    "HEX" -> {
                        OutlinedTextField(
                            value = pg.hexInput,
                            onValueChange = onHexInputChange,
                            label = { Text("Hexadecimal Byte (e.g. 41)") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("playground_hex_field"),
                            textStyle = androidx.compose.ui.text.TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonPink,
                                unfocusedBorderColor = if (isDark) Color(0xFF334155) else Color(0xFFCBD5E1)
                            )
                        )
                    }
                    "DECIMAL" -> {
                        OutlinedTextField(
                            value = pg.decimalInput,
                            onValueChange = onDecimalInputChange,
                            label = { Text("Decimal (0 to 255)") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("playground_dec_field"),
                            textStyle = androidx.compose.ui.text.TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonAmber,
                                unfocusedBorderColor = if (isDark) Color(0xFF334155) else Color(0xFFCBD5E1)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Interactive Bit Switches
                Text(
                    text = "8-BIT SWITCHBOARD (CLICK TO FLIP):",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    if (maxWidth >= 460.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            pg.activeBitSwitches.forEachIndexed { i, b ->
                                BitSwitch(
                                    bitValue = b,
                                    weight = bitWeights[i],
                                    isDarkTheme = isDark,
                                    onToggle = { onToggleBit(i) },
                                    testTag = "playground_bit_$i"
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
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                for (i in 0..3) {
                                    BitSwitch(
                                        bitValue = pg.activeBitSwitches[i],
                                        weight = bitWeights[i],
                                        isDarkTheme = isDark,
                                        onToggle = { onToggleBit(i) },
                                        testTag = "playground_bit_$i"
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                for (i in 4..7) {
                                    BitSwitch(
                                        bitValue = pg.activeBitSwitches[i],
                                        weight = bitWeights[i],
                                        isDarkTheme = isDark,
                                        onToggle = { onToggleBit(i) },
                                        testTag = "playground_bit_$i"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- DIGITAL LOGIC GATE SIMULATOR ---
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            accentColor = NeonPurple,
            isDarkTheme = isDark,
            testTag = "playground_logic_panel"
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "DIGITAL LOGIC GATE EXPERIMENT",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = NeonPurple
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Select Gate
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("AND", "OR", "XOR", "NAND", "NOR").forEach { gate ->
                        val isSelected = pg.selectedLogicGate == gate
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectLogicGate(gate) },
                            label = { Text(gate, fontSize = 10.sp, fontFamily = FontFamily.Monospace) },
                            modifier = Modifier.testTag("playground_gate_$gate"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonPurple.copy(alpha = 0.25f),
                                selectedLabelColor = NeonPurple
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Toggle Gate Inputs A & B
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onToggleLogicA,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("playground_logic_a"),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (pg.logicGateA) NeonGreen.copy(alpha = 0.2f) else Color.Transparent
                        )
                    ) {
                        Text(
                            text = "Input A: ${if (pg.logicGateA) "1 (HIGH)" else "0 (LOW)"}",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }

                    OutlinedButton(
                        onClick = onToggleLogicB,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("playground_logic_b"),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (pg.logicGateB) NeonGreen.copy(alpha = 0.2f) else Color.Transparent
                        )
                    ) {
                        Text(
                            text = "Input B: ${if (pg.logicGateB) "1 (HIGH)" else "0 (LOW)"}",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RightVisualizationPanel(
    uiState: LabUiState,
    isDark: Boolean,
    firstChar: Char,
    decVal: Int,
    asciiEntry: com.example.data.AsciiEntry,
    bcdDigits: List<com.example.data.CodeRepository.BcdDigit>,
    morseRep: String,
    glyphPreset: com.example.data.MatrixPreset,
    inA: Boolean,
    inB: Boolean,
    logicOut: Boolean
) {
    val pg = uiState.playground

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // --- REAL-TIME LIVE RESULTS & SPECS ---
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            accentColor = NeonGreen,
            isDarkTheme = isDark,
            testTag = "playground_results_panel"
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "LIVE DYNAMIC VISUALIZATIONS (RIGHT PANEL)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = NeonGreen
                )

                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpecBlock(domain = "ASCII CHAR", data = "'$firstChar'", color = NeonCyan, isDark = isDark)
                    SpecBlock(domain = "DECIMAL", data = "$decVal", color = NeonAmber, isDark = isDark)
                    SpecBlock(domain = "BINARY BYTE", data = pg.binaryInput.padStart(8, '0'), color = NeonGreen, isDark = isDark)
                    SpecBlock(domain = "HEXADECIMAL", data = "0x${pg.hexInput.padStart(2, '0')}", color = NeonPink, isDark = isDark)
                    SpecBlock(domain = "BCD NIBBLES", data = bcdDigits.joinToString(" ") { it.bcd4Bit }, color = NeonPurple, isDark = isDark)
                    SpecBlock(domain = "MORSE CODE", data = morseRep.ifEmpty { "..." }, color = NeonAmber, isDark = isDark)
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Digital Logic Gate Output Box
                LiquidWell(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("playground_logic_output"),
                    isDarkTheme = isDark,
                    accentColor = if (logicOut) NeonGreen else NeonPink,
                    cornerRadius = 12
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "GATE: ${pg.selectedLogicGate} (${if (inA) "1" else "0"}, ${if (inB) "1" else "0"})",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "OUTPUT: ${if (logicOut) "1 (HIGH - TRUE)" else "0 (LOW - FALSE)"}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace,
                                color = if (logicOut) NeonGreen else NeonPink
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (logicOut) NeonGreen else Color(0xFF334155))
                        )
                    }
                }
            }
        }

        // --- 8x8 LED MATRIX LIVE SCAN & VISUAL GLYPH ---
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            accentColor = NeonPink,
            isDarkTheme = isDark,
            testTag = "playground_matrix_panel"
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "8x8 MATRIX HARDWARE GLYPH",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = NeonPink
                    )
                    Text(
                        text = glyphPreset.name,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Mini matrix LED array rendered in a single Canvas
                    val offLedColor = if (isDark) Color(0xFF1E293B) else Color(0xFFCBD5E1)
                    androidx.compose.foundation.Canvas(
                        modifier = Modifier
                            .size(116.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isDark) Color(0xFF030712) else Color(0xFFE2E8F0))
                    ) {
                        val pad = 8.dp.toPx()
                        val step = (size.width - pad * 2f) / 8f
                        val rPx = step * 0.36f
                        for (r in 0 until 8) {
                            val rowVal = glyphPreset.rows.getOrElse(r) { 0 }
                            val cy = pad + r * step + step * 0.5f
                            for (c in 0 until 8) {
                                val isLit = ((rowVal shr (7 - c)) and 1) == 1
                                drawCircle(
                                    color = if (isLit) NeonPink else offLedColor,
                                    radius = rPx,
                                    center = androidx.compose.ui.geometry.Offset(pad + c * step + step * 0.5f, cy)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Text(
                            text = "SIGNAL TIMELINE:",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = NeonAmber
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "1. Input transformed in ALU\n2. Bit patterns latched into RAM\n3. Display driver multiplexes rows sequentially",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecBlock(domain: String, data: String, color: Color, isDark: Boolean) {
    LiquidWell(
        isDarkTheme = isDark,
        accentColor = color,
        cornerRadius = 10
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(
                text = domain,
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace,
                color = color,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = data,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
