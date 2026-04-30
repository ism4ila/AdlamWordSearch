package com.adlam.wordsearch.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.adlam.wordsearch.data.SettingsRepository
import com.adlam.wordsearch.model.GridCell
import com.adlam.wordsearch.model.PlacedWord

/**
 * Word-search grid.
 */
@Composable
fun WordGrid(
    grid: Array<Array<String>>,
    selectedCells: List<GridCell>,
    foundWords: Set<String>,
    placedWords: List<PlacedWord>,
    foundWordColors: Map<String, Int>,      // word → colorIndex
    hintCells: Set<Pair<Int, Int>>,
    onDragStart: (GridCell) -> Unit,
    onDragUpdate: (GridCell) -> Unit,
    onDragEnd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (grid.isEmpty()) return
    val gridSize    = grid.size
    
    val context = LocalContext.current
    val settingsRepo = remember { SettingsRepository(context.applicationContext) }
    val hapticEnabled by settingsRepo.hapticEnabled.collectAsState()
    val haptic = LocalHapticFeedback.current
    
    var lastVibratedCell by remember { mutableStateOf<GridCell?>(null) }

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val cellSize = minOf(maxWidth, maxHeight) / gridSize
        val density  = LocalDensity.current
        val cellPx   = with(density) { cellSize.toPx() }

        fun posToCell(x: Float, y: Float): GridCell {
            val col = (x / cellPx).toInt().coerceIn(0, gridSize - 1)
            val row = (y / cellPx).toInt().coerceIn(0, gridSize - 1)
            return GridCell(row, col, grid[row][col])
        }

        // Force LTR
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(
                modifier = Modifier
                    .size(cellSize * gridSize)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                val cell = posToCell(offset.x, offset.y)
                                lastVibratedCell = cell
                                if (hapticEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDragStart(cell)
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                val cell = posToCell(change.position.x, change.position.y)
                                if (cell != lastVibratedCell) {
                                    lastVibratedCell = cell
                                    if (hapticEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                onDragUpdate(cell)
                            },
                            onDragEnd    = { 
                                lastVibratedCell = null
                                onDragEnd() 
                            },
                            onDragCancel = { 
                                lastVibratedCell = null
                                onDragEnd() 
                            }
                        )
                    }
            ) {
                // ── Selection Layer (Canvas) ──────────────────────────────────
                Canvas(modifier = Modifier.size(cellSize * gridSize)) {
                    val halfCell = cellPx / 2f
                    
                    // 1. Draw found words
                    placedWords.filter { it.word in foundWords }.forEach { pw ->
                        val colorIndex = foundWordColors[pw.word] ?: 0
                        val color = FOUND_COLORS[colorIndex % FOUND_COLORS.size]
                        val first = pw.cells.first()
                        val last  = pw.cells.last()
                        
                        drawLine(
                            color = color.copy(alpha = 0.4f),
                            start = Offset(first.col * cellPx + halfCell, first.row * cellPx + halfCell),
                            end   = Offset(last.col * cellPx + halfCell, last.row * cellPx + halfCell),
                            strokeWidth = cellPx * 0.85f,
                            cap = StrokeCap.Round
                        )
                    }

                    // 2. Draw current selection (active drag)
                    if (selectedCells.isNotEmpty()) {
                        val first = selectedCells.first()
                        val last  = selectedCells.last()
                        
                        drawLine(
                            color = SELECTION_COLOR.copy(alpha = 0.6f),
                            start = Offset(first.col * cellPx + halfCell, first.row * cellPx + halfCell),
                            end   = Offset(last.col * cellPx + halfCell, last.row * cellPx + halfCell),
                            strokeWidth = cellPx * 0.8f,
                            cap = StrokeCap.Round
                        )
                    }
                }

                // ── Cell Layer ────────────────────────────────────────────────
                Column {
                    for (row in grid.indices) {
                        Row {
                            for (col in grid[row].indices) {
                                val key = row to col
                                GridCellItem(
                                    letter          = grid[row][col],
                                    cellSize        = cellSize,
                                    isSelected      = false,
                                    foundColorIndex = null,
                                    isHint          = key in hintCells
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
