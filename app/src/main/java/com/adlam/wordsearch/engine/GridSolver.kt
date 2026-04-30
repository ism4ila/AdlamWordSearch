package com.adlam.wordsearch.engine

import com.adlam.wordsearch.model.GridCell
import kotlin.math.abs

object GridSolver {

    /**
     * Check if [cells] (in drag order) spell a word from [words].
     * Checks both forward and reversed — user may drag opposite to placement direction.
     */
    fun solve(cells: List<GridCell>, words: List<String>): String? {
        if (cells.isEmpty()) return null
        val forward  = cells.joinToString("") { it.letter }
        val backward = cells.reversed().joinToString("") { it.letter }
        return words.find { it == forward || it == backward }
    }

    /**
     * Compute all cells on the straight line from [start] to [end].
     * Includes 'Magnetic Snapping': if the drag is slightly off-axis,
     * it snaps to the nearest horizontal, vertical, or 45° diagonal.
     */
    fun selectionLine(
        start: GridCell,
        end: GridCell,
        grid: Array<Array<String>>
    ): List<GridCell> {
        if (start == end) return listOf(start)

        val rowDiff = end.row - start.row
        val colDiff = end.col - start.col
        val absRow  = abs(rowDiff)
        val absCol  = abs(colDiff)

        // Magnetic Snapping Logic:
        // We decide which axis to snap to based on the relative distances.
        val snappedEnd = when {
            // 1. Horizontal dominance (wider than tall)
            absCol > absRow * 1.5 -> {
                GridCell(start.row, end.col, grid[start.row][end.col])
            }
            // 2. Vertical dominance (taller than wide)
            absRow > absCol * 1.5 -> {
                GridCell(end.row, start.col, grid[end.row][start.col])
            }
            // 3. Diagonal snap (roughly equal)
            else -> {
                // Force rowDiff and colDiff to have same magnitude
                val size = maxOf(absRow, absCol)
                val sRow = start.row + (if (rowDiff >= 0) size else -size)
                val sCol = start.col + (if (colDiff >= 0) size else -size)
                
                // Clamp to grid bounds
                val finalRow = sRow.coerceIn(0, grid.size - 1)
                val finalCol = sCol.coerceIn(0, grid[0].size - 1)
                GridCell(finalRow, finalCol, grid[finalRow][finalCol])
            }
        }

        // Recalculate diffs with snapped end
        val nRowDiff = snappedEnd.row - start.row
        val nColDiff = snappedEnd.col - start.col
        val nAbsRow  = abs(nRowDiff)
        val nAbsCol  = abs(nColDiff)

        // Safety check: if after snapping we still aren't valid, return start
        if (nAbsRow != 0 && nAbsCol != 0 && nAbsRow != nAbsCol) return listOf(start)

        val steps    = maxOf(nAbsRow, nAbsCol)
        val rowStep  = if (nAbsRow == 0) 0 else nRowDiff / nAbsRow
        val colStep  = if (nAbsCol == 0) 0 else nColDiff / nAbsCol

        return (0..steps).mapNotNull { i ->
            val r = start.row + i * rowStep
            val c = start.col + i * colStep
            if (r in grid.indices && c in grid[0].indices)
                GridCell(r, c, grid[r][c])
            else null
        }
    }
}
