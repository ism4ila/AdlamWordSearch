package com.adlam.wordsearch.engine

import com.adlam.wordsearch.model.Direction
import com.adlam.wordsearch.model.GridCell
import com.adlam.wordsearch.model.GridResult
import com.adlam.wordsearch.model.PlacedWord

object GridGenerator {

    // Adlam small letters U+1E922–U+1E943 used as random filler
    private val ADLAM_FILL_CODEPOINTS = (0x1E922..0x1E943).toList()

    private fun randomAdlamChar(): String {
        val cp = ADLAM_FILL_CODEPOINTS.random()
        return String(Character.toChars(cp))
    }

    /** Split an Adlam word into individual codepoint strings. */
    private fun splitWord(word: String): List<String> {
        val result = mutableListOf<String>()
        var i = 0
        while (i < word.length) {
            val cp = word.codePointAt(i)
            result.add(String(Character.toChars(cp)))
            i += Character.charCount(cp)
        }
        return result
    }

    /**
     * Generate a [size]×[size] grid containing all [words] that fit.
     * Returns the grid (String cells) + placed word metadata.
     *
     * Note: grid[row][col] stores one Adlam character as a String.
     */
    fun generateGrid(size: Int, words: List<String>): GridResult {
        val grid = Array(size) { Array(size) { "" } }
        val placed = mutableListOf<PlacedWord>()

        for (word in words.shuffled()) {
            val chars = splitWord(word)
            if (chars.size > size) continue
            var success = false
            repeat(150) {
                if (success) return@repeat
                val dir = Direction.values().random()
                val cells = tryPlace(chars, grid, size, dir) ?: return@repeat
                cells.forEach { c -> grid[c.row][c.col] = c.letter }
                placed.add(PlacedWord(word, cells, dir))
                success = true
            }
        }

        // Fill remaining empty cells with random Adlam letters
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (grid[r][c].isEmpty()) grid[r][c] = randomAdlamChar()
            }
        }

        return GridResult(grid, placed)
    }

    private fun tryPlace(
        chars: List<String>,
        grid: Array<Array<String>>,
        size: Int,
        dir: Direction
    ): List<GridCell>? {
        val n = chars.size
        if (n > size) return null

        val (rowStart, colStart) = when (dir) {
            Direction.HORIZONTAL_RTL -> {
                // First char at rightmost column, extends left
                (0 until size).random() to ((n - 1) until size).random()
            }
            Direction.VERTICAL -> {
                (0..(size - n)).random() to (0 until size).random()
            }
            Direction.DIAGONAL_DOWN_RIGHT -> {
                (0..(size - n)).random() to (0..(size - n)).random()
            }
            Direction.DIAGONAL_DOWN_LEFT -> {
                (0..(size - n)).random() to ((n - 1) until size).random()
            }
        }

        val cells = chars.mapIndexed { i, ch ->
            val (r, c) = when (dir) {
                Direction.HORIZONTAL_RTL    -> rowStart        to (colStart - i)
                Direction.VERTICAL          -> (rowStart + i)  to colStart
                Direction.DIAGONAL_DOWN_RIGHT -> (rowStart + i) to (colStart + i)
                Direction.DIAGONAL_DOWN_LEFT  -> (rowStart + i) to (colStart - i)
            }
            GridCell(r, c, ch)
        }

        // Bounds check
        if (cells.any { it.row !in 0 until size || it.col !in 0 until size }) return null

        // Conflict check: allow overlap only if same letter
        if (cells.any { cell ->
                val existing = grid[cell.row][cell.col]
                existing.isNotEmpty() && existing != cell.letter
            }) return null

        return cells
    }
}
