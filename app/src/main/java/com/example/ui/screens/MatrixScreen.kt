package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CodeRepository
import com.example.data.MatrixPreset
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
fun MatrixScreen(
    uiState: LabUiState,
    onToggleCell: (Int, Int) -> Unit,
    onSetCell: ((Int, Int, Boolean) -> Unit)? = null,
    onSelectRow: ((Int) -> Unit)? = null,
    onSelectSize: (Int) -> Unit = {},
    onClear: () -> Unit,
    onRandomize: () -> Unit,
    onInvert: () -> Unit,
    onPresetSelect: (MatrixPreset) -> Unit,
    onToggleScanMode: () -> Unit,
    onToggleBinaryMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = uiState.isDarkTheme
    val matrixSize = uiState.matrixSize // 8 or 16
    val grid = uiState.matrixGrid
    val scanMode = uiState.matrixScanMode
    val activeScanRow = uiState.matrixScanRow
    val binaryMode = uiState.matrixBinaryMode
    val selectedRow = uiState.selectedMatrixRow.coerceIn(0, (matrixSize - 1).coerceAtLeast(0))

    // Track touch drag painting mode (drawing or erasing)
    var dragDrawValue by remember { mutableStateOf(true) }

    // Precalculate row integer, binary, and hex representation
    val rowInts = grid.map { row ->
        row.fold(0) { acc, bit -> (acc shl 1) or (if (bit) 1 else 0) }
    }
    val binaryPadLength = matrixSize
    val rowBinaries = rowInts.map { it.toString(2).padStart(binaryPadLength, '0') }
    val hexPadLength = if (matrixSize == 16) 4 else 2
    val rowHexes = rowInts.map { "0x" + it.toString(16).uppercase().padStart(hexPadLength, '0') }

    // Active inspected row is scan row during multiplex scanning, otherwise user-selected row
    val inspectedRowIndex = if (scanMode) activeScanRow else selectedRow
    val inspectedBinary = rowBinaries.getOrElse(inspectedRowIndex) { "".padStart(binaryPadLength, '0') }
    val inspectedHex = rowHexes.getOrElse(inspectedRowIndex) { "0x00" }
    val inspectedInt = rowInts.getOrElse(inspectedRowIndex) { 0 }

    // Filter presets matching current matrix size
    val presets = remember(matrixSize) {
        CodeRepository.getMatrixPresets(matrixSize)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- SCREEN HEADER & RESOLUTION BADGE ---
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (matrixSize == 16) "16×16 MATRIX LAB" else "8×8 MATRIX LAB",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = if (isDark) NeonPink else MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Mobile responsive LED matrix & multiplexing",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                CyberBadge(
                    text = "${matrixSize * matrixSize} PIXELS",
                    color = NeonPink,
                    icon = Icons.Default.GridOn
                )
            }
        }

        // --- RESOLUTION SELECTOR (16x16 vs 8x8) ---
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonPurple,
                isDarkTheme = isDark,
                testTag = "matrix_size_selector_card"
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "MATRIX DISPLAY RESOLUTION",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = NeonPurple
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // 16x16 High-Density option
                        FilterChip(
                            selected = matrixSize == 16,
                            onClick = { onSelectSize(16) },
                            label = {
                                Text(
                                    "16 × 16 High-Density (256 LEDs)",
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = if (matrixSize == 16) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonPink.copy(alpha = 0.25f),
                                selectedLabelColor = if (isDark) NeonPink else MaterialTheme.colorScheme.primary
                            )
                        )

                        // 8x8 Standard option
                        FilterChip(
                            selected = matrixSize == 8,
                            onClick = { onSelectSize(8) },
                            label = {
                                Text(
                                    "8 × 8 Standard (64 LEDs)",
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = if (matrixSize == 8) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonCyan.copy(alpha = 0.25f),
                                selectedLabelColor = if (isDark) NeonCyan else MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
            }
        }

        // --- PRESET PATTERNS & GLYPHS BAR ---
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonCyan,
                isDarkTheme = isDark,
                testTag = "matrix_presets_card"
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PRESET PATTERNS (${matrixSize}×$matrixSize)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = NeonCyan
                        )
                        Text(
                            text = "${presets.size} Available",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        presets.forEach { preset ->
                            FilterChip(
                                selected = false,
                                onClick = { onPresetSelect(preset) },
                                label = {
                                    Text(
                                        preset.name,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = if (isDark) Color(0xFF1E293B) else Color(0xFFE2E8F0)
                                )
                            )
                        }
                    }
                }
            }
        }

        // --- INTERACTIVE LED MATRIX DISPLAY (MOBILE RESPONSIVE CANVAS) ---
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = if (scanMode) NeonGreen else NeonPink,
                isDarkTheme = isDark,
                testTag = "matrix_canvas_card"
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top Status & Multiplex Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (scanMode) "SCANNING ROW $activeScanRow" else "INTERACTIVE LED GRID",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = if (scanMode) NeonGreen else NeonPink
                            )
                        }

                        // Scan Toggle
                        FilledTonalButton(
                            onClick = onToggleScanMode,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = if (scanMode) NeonGreen.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Icon(
                                imageVector = if (scanMode) Icons.Default.Stop else Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = if (scanMode) NeonGreen else MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                if (scanMode) "Stop Scan" else "Scan Mode",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Responsive Matrix Canvas that perfectly fits mobile & tablet screens
                    BoxWithConstraints(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        val availableWidth = maxWidth
                        // Leave safety margin for card padding
                        val contentWidth = availableWidth - 16.dp

                        // Adaptive sizing & spacing based on 16x16 vs 8x8
                        val cellSpacing = if (matrixSize == 16) 1.5.dp else 4.dp
                        val totalSpacing = cellSpacing * (matrixSize - 1)
                        val computedCellSize = ((contentWidth - totalSpacing) / matrixSize)
                            .coerceIn(
                                if (matrixSize == 16) 14.dp else 24.dp,
                                if (matrixSize == 16) 22.dp else 38.dp
                            )

                        val cellStepPx = remember(computedCellSize, cellSpacing) {
                            computedCellSize + cellSpacing
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(cellSpacing),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isDark) Color(0xFF030712) else Color(0xFFE2E8F0))
                                .padding(6.dp)
                                .pointerInput(matrixSize) {
                                    detectDragGestures(
                                        onDragStart = { offset ->
                                            val stepPx = cellStepPx.toPx()
                                            val col = (offset.x / stepPx).toInt().coerceIn(0, matrixSize - 1)
                                            val row = (offset.y / stepPx).toInt().coerceIn(0, matrixSize - 1)
                                            val currentValue = grid.getOrNull(row)?.getOrNull(col) ?: false
                                            dragDrawValue = !currentValue
                                            onSetCell?.invoke(row, col, dragDrawValue) ?: onToggleCell(row, col)
                                            onSelectRow?.invoke(row)
                                        },
                                        onDrag = { change, _ ->
                                            change.consume()
                                            val stepPx = cellStepPx.toPx()
                                            val col = (change.position.x / stepPx).toInt()
                                            val row = (change.position.y / stepPx).toInt()
                                            if (row in 0 until matrixSize && col in 0 until matrixSize) {
                                                onSetCell?.invoke(row, col, dragDrawValue)
                                                onSelectRow?.invoke(row)
                                            }
                                        }
                                    )
                                }
                        ) {
                            for (r in 0 until matrixSize) {
                                val isScanningThisRow = scanMode && activeScanRow == r
                                val isSelectedRow = !scanMode && selectedRow == r

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(cellSpacing),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(
                                            when {
                                                isScanningThisRow -> NeonGreen.copy(alpha = 0.2f)
                                                isSelectedRow -> NeonPink.copy(alpha = 0.12f)
                                                else -> Color.Transparent
                                            }
                                        )
                                        .clickable { onSelectRow?.invoke(r) }
                                ) {
                                    for (c in 0 until matrixSize) {
                                        val isLit = grid.getOrNull(r)?.getOrNull(c) ?: false
                                        val shouldGlow = if (scanMode) (isLit && isScanningThisRow) else isLit

                                        val ledColor by animateColorAsState(
                                            targetValue = when {
                                                shouldGlow && isScanningThisRow -> NeonGreen
                                                shouldGlow -> NeonPink
                                                else -> if (isDark) Color(0xFF1E293B) else Color(0xFFCBD5E1)
                                            },
                                            animationSpec = tween(60),
                                            label = "ledGlow"
                                        )

                                        Box(
                                            modifier = Modifier
                                                .size(computedCellSize)
                                                .aspectRatio(1f)
                                                .clip(CircleShape)
                                                .background(
                                                    if (shouldGlow) {
                                                        Brush.radialGradient(
                                                            listOf(
                                                                Color.White,
                                                                ledColor,
                                                                ledColor.copy(alpha = 0.85f)
                                                            )
                                                        )
                                                    } else {
                                                        Brush.radialGradient(
                                                            listOf(ledColor, ledColor.copy(alpha = 0.5f))
                                                        )
                                                    }
                                                )
                                                .border(
                                                    0.5.dp,
                                                    if (shouldGlow) ledColor else Color(0x33888888),
                                                    CircleShape
                                                )
                                                .clickable {
                                                    onToggleCell(r, c)
                                                    onSelectRow?.invoke(r)
                                                }
                                                .testTag("led_${r}_${c}")
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Gesture hint for mobile users
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.TouchApp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Tap or drag finger across grid to draw pixel art",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Action buttons (Clear, Invert, Random)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onClear,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Clear", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        }

                        OutlinedButton(
                            onClick = onInvert,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Flip, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Invert", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        }

                        OutlinedButton(
                            onClick = onRandomize,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Random", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }

        // --- SYNCHRONIZED RESPONSIVE ROW INSPECTOR (NO MOBILE OVERFLOW) ---
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = if (scanMode) NeonGreen else NeonCyan,
                isDarkTheme = isDark,
                testTag = "matrix_row_inspector_card"
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ROW INSPECTOR: ROW $inspectedRowIndex",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = if (scanMode) NeonGreen else NeonCyan
                        )
                        CyberBadge(
                            text = inspectedHex,
                            color = if (scanMode) NeonGreen else NeonCyan
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Binary Bitstream with 4-bit nibble grouping for readability
                    val formattedBinary = if (matrixSize == 16) {
                        "${inspectedBinary.substring(0, 4)} ${inspectedBinary.substring(4, 8)} ${inspectedBinary.substring(8, 12)} ${inspectedBinary.substring(12, 16)}"
                    } else {
                        "${inspectedBinary.substring(0, 4)} ${inspectedBinary.substring(4, 8)}"
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = if (isDark) Color(0xFF030712) else Color(0xFFF1F5F9)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "BINARY BIT PATTERN",
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "DEC: $inspectedInt",
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = NeonAmber,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = formattedBinary,
                                fontSize = if (matrixSize == 16) 13.sp else 15.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = if (scanMode) NeonGreen else NeonCyan
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Quick Row Selector Pills for mobile navigation
                    Text(
                        text = "QUICK ROW SELECTOR (TAP TO INSPECT)",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (r in 0 until matrixSize) {
                            val isCurrent = inspectedRowIndex == r
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { onSelectRow?.invoke(r) },
                                color = if (isCurrent) {
                                    (if (scanMode) NeonGreen else NeonCyan).copy(alpha = 0.25f)
                                } else {
                                    if (isDark) Color(0xFF1E293B) else Color(0xFFE2E8F0)
                                },
                                border = if (isCurrent) {
                                    androidx.compose.foundation.BorderStroke(1.dp, if (scanMode) NeonGreen else NeonCyan)
                                } else null
                            ) {
                                Text(
                                    text = "R$r",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isCurrent) (if (scanMode) NeonGreen else NeonCyan) else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- HARDWARE C/ARDUINO BITMAP CODE EXPORT ---
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonAmber,
                isDarkTheme = isDark,
                testTag = "matrix_export_card"
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "HARDWARE C/ARDUINO BITMAP ARRAY",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = NeonAmber
                        )
                        Icon(
                            Icons.Default.Code,
                            contentDescription = null,
                            tint = NeonAmber,
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val typeDef = if (matrixSize == 16) "uint16_t" else "uint8_t"
                    val hexArrayString = "const $typeDef glyph[$matrixSize] = {\n  " +
                        rowHexes.chunked(if (matrixSize == 16) 4 else 8)
                            .joinToString(",\n  ") { it.joinToString(", ") } + "\n};"

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isDark) Color(0xFF030712) else Color(0xFFF1F5F9))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = hexArrayString,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = NeonAmber,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (matrixSize == 16) {
                            "Each row is a 16-bit word (0 to 65535, or uint16_t). Lit LEDs correspond to 1-bits in hardware column multiplexing."
                        } else {
                            "Each row is an 8-bit byte (0 to 255, or uint8_t). Lit LEDs correspond to 1-bits in hardware column multiplexing."
                        },
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
