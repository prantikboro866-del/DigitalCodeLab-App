package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import com.example.ui.components.LiquidWell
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
    val selectedRow = uiState.selectedMatrixRow.coerceIn(0, (matrixSize - 1).coerceAtLeast(0))

    var dragDrawValue by remember { mutableStateOf(true) }
    var lastDragRow by remember { mutableIntStateOf(-1) }
    var lastDragCol by remember { mutableIntStateOf(-1) }

    val latestGrid by rememberUpdatedState(grid)
    val latestOnToggleCell by rememberUpdatedState(onToggleCell)
    val latestOnSetCell by rememberUpdatedState(onSetCell)
    val latestOnSelectRow by rememberUpdatedState(onSelectRow)

    val rowInts = remember(grid, matrixSize) {
        grid.map { row ->
            row.fold(0) { acc, bit -> (acc shl 1) or (if (bit) 1 else 0) }
        }
    }
    val rowBinaries = remember(rowInts, matrixSize) {
        rowInts.map { it.toString(2).padStart(matrixSize, '0') }
    }
    val hexPadLength = if (matrixSize == 16) 4 else 2
    val rowHexes = remember(rowInts, hexPadLength) {
        rowInts.map { "0x" + it.toString(16).uppercase().padStart(hexPadLength, '0') }
    }

    val inspectedRowIndex = if (scanMode) activeScanRow else selectedRow
    val inspectedBinary = rowBinaries.getOrElse(inspectedRowIndex) { "".padStart(matrixSize, '0') }
    val inspectedHex = rowHexes.getOrElse(inspectedRowIndex) { "0x00" }
    val inspectedInt = rowInts.getOrElse(inspectedRowIndex) { 0 }

    val presets = remember(matrixSize) {
        CodeRepository.getMatrixPresets(matrixSize)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // --- HEADER ---
        item(key = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (matrixSize == 16) "16×16 LED MATRIX" else "8×8 LED MATRIX",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = if (isDark) NeonPink else MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Tap or drag to draw pixels",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                CyberBadge(
                    text = "${matrixSize * matrixSize} LEDS",
                    color = NeonPink,
                    icon = Icons.Default.GridOn
                )
            }
        }

        // --- RESOLUTION & PRESETS ---
        item(key = "config") {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonPurple,
                isDarkTheme = isDark,
                testTag = "matrix_size_selector_card"
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = matrixSize == 16,
                            onClick = { onSelectSize(16) },
                            label = {
                                Text(
                                    "16×16 Grid",
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = if (matrixSize == 16) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("matrix_size_16"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonPink.copy(alpha = 0.2f),
                                selectedLabelColor = if (isDark) NeonPink else MaterialTheme.colorScheme.primary
                            )
                        )
                        FilterChip(
                            selected = matrixSize == 8,
                            onClick = { onSelectSize(8) },
                            label = {
                                Text(
                                    "8×8 Grid",
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = if (matrixSize == 8) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("matrix_size_8"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                                selectedLabelColor = if (isDark) NeonCyan else MaterialTheme.colorScheme.primary
                            )
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        presets.forEachIndexed { idx, preset ->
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
                                modifier = Modifier.testTag("matrix_preset_$idx"),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = if (isDark) Color(0x88162032) else Color(0xCCF1F5F9)
                                )
                            )
                        }
                    }
                }
            }
        }

        // --- SINGLE-CANVAS HIGH-FPS LED MATRIX ---
        item(key = "canvas") {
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (scanMode) "SCAN ROW $activeScanRow" else "LED CANVAS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = if (scanMode) NeonGreen else NeonPink
                        )
                        FilledTonalButton(
                            onClick = onToggleScanMode,
                            modifier = Modifier.testTag("matrix_scan_toggle"),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = if (scanMode) NeonGreen.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant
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
                                text = if (scanMode) "Stop" else "Scan",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    BoxWithConstraints(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        val maxBoardDp = (maxWidth - 16.dp).coerceIn(200.dp, 360.dp)
                        val offColor = if (isDark) Color(0xFF1E293B) else Color(0xFFCBD5E1)
                        val boardBg = if (isDark) Color(0xFF050912) else Color(0xFFE2E8F0)
                        val scanRowBg = NeonGreen.copy(alpha = 0.16f)
                        val selectedRowBg = NeonPink.copy(alpha = 0.10f)

                        Canvas(
                            modifier = Modifier
                                .size(maxBoardDp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(boardBg)
                                .pointerInput(matrixSize) {
                                    val cellSpan = size.width.toFloat() / matrixSize
                                    detectTapGestures { offset ->
                                        val col = (offset.x / cellSpan).toInt().coerceIn(0, matrixSize - 1)
                                        val row = (offset.y / cellSpan).toInt().coerceIn(0, matrixSize - 1)
                                        latestOnToggleCell(row, col)
                                        latestOnSelectRow?.invoke(row)
                                    }
                                }
                                .pointerInput(matrixSize) {
                                    val cellSpan = size.width.toFloat() / matrixSize
                                    detectDragGestures(
                                        onDragStart = { offset ->
                                            val col = (offset.x / cellSpan).toInt().coerceIn(0, matrixSize - 1)
                                            val row = (offset.y / cellSpan).toInt().coerceIn(0, matrixSize - 1)
                                            val currentValue = latestGrid.getOrNull(row)?.getOrNull(col) ?: false
                                            dragDrawValue = !currentValue
                                            lastDragRow = row
                                            lastDragCol = col
                                            latestOnSetCell?.invoke(row, col, dragDrawValue)
                                                ?: latestOnToggleCell(row, col)
                                            latestOnSelectRow?.invoke(row)
                                        },
                                        onDragEnd = {
                                            lastDragRow = -1
                                            lastDragCol = -1
                                        },
                                        onDragCancel = {
                                            lastDragRow = -1
                                            lastDragCol = -1
                                        },
                                        onDrag = { change, _ ->
                                            change.consume()
                                            val col = (change.position.x / cellSpan).toInt()
                                            val row = (change.position.y / cellSpan).toInt()
                                            if (row in 0 until matrixSize && col in 0 until matrixSize) {
                                                if (row != lastDragRow || col != lastDragCol) {
                                                    lastDragRow = row
                                                    lastDragCol = col
                                                    latestOnSetCell?.invoke(row, col, dragDrawValue)
                                                    latestOnSelectRow?.invoke(row)
                                                }
                                            }
                                        }
                                    )
                                }
                                .testTag("matrix_led_canvas")
                        ) {
                            val padPx = 6.dp.toPx()
                            val innerSize = size.width - padPx * 2f
                            val step = innerSize / matrixSize
                            val radius = step * 0.37f

                            for (r in 0 until matrixSize) {
                                val rowTop = padPx + r * step
                                val isScanningThisRow = scanMode && activeScanRow == r
                                val isSelectedRow = !scanMode && selectedRow == r

                                if (isScanningThisRow || isSelectedRow) {
                                    drawRoundRect(
                                        color = if (isScanningThisRow) scanRowBg else selectedRowBg,
                                        topLeft = Offset(padPx, rowTop),
                                        size = Size(innerSize, step),
                                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                    )
                                }

                                val rowList = grid.getOrNull(r)
                                val cy = rowTop + step * 0.5f
                                for (c in 0 until matrixSize) {
                                    val isLit = rowList?.getOrNull(c) ?: false
                                    val shouldGlow = if (scanMode) (isLit && isScanningThisRow) else isLit
                                    val cx = padPx + c * step + step * 0.5f

                                    val ledColor = when {
                                        shouldGlow && isScanningThisRow -> NeonGreen
                                        shouldGlow -> NeonPink
                                        else -> offColor
                                    }

                                    drawCircle(
                                        color = ledColor,
                                        radius = radius,
                                        center = Offset(cx, cy)
                                    )
                                    if (shouldGlow) {
                                        drawCircle(
                                            color = Color.White.copy(alpha = 0.65f),
                                            radius = radius * 0.42f,
                                            center = Offset(cx, cy)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onClear,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("matrix_clear_button")
                        ) {
                            Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Clear", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        }
                        OutlinedButton(
                            onClick = onInvert,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("matrix_invert_button")
                        ) {
                            Icon(Icons.Default.Flip, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Invert", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        }
                        OutlinedButton(
                            onClick = onRandomize,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("matrix_random_button")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Random", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }

        // --- ROW INSPECTOR ---
        item(key = "row_inspector") {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = if (scanMode) NeonGreen else NeonCyan,
                isDarkTheme = isDark,
                testTag = "matrix_row_inspector_card"
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ROW $inspectedRowIndex · DEC $inspectedInt",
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

                    val formattedBinary = remember(inspectedBinary, matrixSize) {
                        if (matrixSize == 16 && inspectedBinary.length >= 16) {
                            "${inspectedBinary.substring(0, 4)} ${inspectedBinary.substring(4, 8)} ${inspectedBinary.substring(8, 12)} ${inspectedBinary.substring(12, 16)}"
                        } else if (inspectedBinary.length >= 8) {
                            "${inspectedBinary.substring(0, 4)} ${inspectedBinary.substring(4, 8)}"
                        } else inspectedBinary
                    }

                    LiquidWell(
                        modifier = Modifier.fillMaxWidth(),
                        isDarkTheme = isDark,
                        accentColor = if (scanMode) NeonGreen else NeonCyan,
                        cornerRadius = 10
                    ) {
                        Text(
                            text = formattedBinary,
                            modifier = Modifier.padding(10.dp),
                            fontSize = if (matrixSize == 16) 13.sp else 15.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = if (scanMode) NeonGreen else NeonCyan
                        )
                    }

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
                                    .clickable { onSelectRow?.invoke(r) }
                                    .testTag("matrix_row_chip_$r"),
                                color = if (isCurrent) {
                                    (if (scanMode) NeonGreen else NeonCyan).copy(alpha = 0.2f)
                                } else {
                                    if (isDark) Color(0x88162032) else Color(0xCCE2E8F0)
                                }
                            ) {
                                Text(
                                    text = "R$r",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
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

        // --- C/ARDUINO BITMAP EXPORT ---
        item(key = "export") {
            val hexArrayString = remember(rowHexes, matrixSize) {
                val typeDef = if (matrixSize == 16) "uint16_t" else "uint8_t"
                "const $typeDef glyph[$matrixSize] = {\n  " +
                    rowHexes.chunked(if (matrixSize == 16) 4 else 8)
                        .joinToString(",\n  ") { it.joinToString(", ") } + "\n};"
            }

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonAmber,
                isDarkTheme = isDark,
                testTag = "matrix_export_card"
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "C/ARDUINO BITMAP",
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

                    LiquidWell(
                        modifier = Modifier.fillMaxWidth(),
                        isDarkTheme = isDark,
                        accentColor = NeonAmber,
                        cornerRadius = 10
                    ) {
                        Text(
                            text = hexArrayString,
                            modifier = Modifier.padding(10.dp),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = NeonAmber,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        item(key = "spacer") {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
