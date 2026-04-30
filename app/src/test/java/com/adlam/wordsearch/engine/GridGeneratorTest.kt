package com.adlam.wordsearch.engine

import com.adlam.wordsearch.model.GridCell
import com.adlam.wordsearch.model.GridResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GridGeneratorTest {

    private fun cp(vararg codePoints: Int): String =
        codePoints.joinToString("") { String(Character.toChars(it)) }

    /** Mots courts en lettres Adlam minuscules (U+1E922–) pour placement fiable */
    private fun sampleWords(count: Int): List<String> {
        val pool = listOf(
            cp(0x1E922, 0x1E923),
            cp(0x1E924, 0x1E925),
            cp(0x1E926, 0x1E927),
            cp(0x1E928, 0x1E929),
            cp(0x1E92A, 0x1E92B),
            cp(0x1E92C, 0x1E92D)
        )
        return pool.take(count)
    }

    @Test
    fun allPlacedWordsAppearInGridWithMatchingLetters() {
        val words = sampleWords(4)
        var result: GridResult? = null
        repeat(200) {
            val r = GridGenerator.generateGrid(12, words)
            if (r.placedWords.size == words.size) {
                result = r
                return@repeat
            }
        }
        checkNotNull(result) { "Les mots n’ont pas tous été placés après 200 essais" }
        val grid = result!!.grid
        for (placed in result!!.placedWords) {
            val fromCells = placed.cells.joinToString("") { it.letter }
            assertEquals(placed.word, fromCells)
            for (cell in placed.cells) {
                assertEquals(cell.letter, grid[cell.row][cell.col])
            }
        }
    }

    @Test
    fun gridSolver_detectsForwardAndBackwardWord() {
        val word = cp(0x1E930, 0x1E931, 0x1E932)
        val letters = word.splitToCodepoints()
        val cells = listOf(
            GridCell(0, 2, letters[0]),
            GridCell(0, 1, letters[1]),
            GridCell(0, 0, letters[2])
        )
        val list = listOf(word)
        assertEquals(word, GridSolver.solve(cells, list))
        assertEquals(word, GridSolver.solve(cells.reversed(), list))
    }

    @Test
    fun gridSolver_returnsNullForUnknownSelection() {
        val w = cp(0x1E940, 0x1E941)
        val cells = listOf(GridCell(0, 0, w.splitToCodepoints()[0]), GridCell(0, 1, w.splitToCodepoints()[1]))
        assertNull(GridSolver.solve(cells, listOf(cp(0x1E942, 0x1E943))))
    }

    @Test
    fun gameScore_matchesViewModelFormula() {
        assertEquals(0, GameScore.compute(0, 0, 0))
        assertEquals(100, GameScore.compute(1, 0, 0))
        assertEquals(90, GameScore.compute(1, 1, 0))
        assertEquals(50, GameScore.compute(1, 0, 1))
        assertEquals(0, GameScore.compute(1, 5, 2))
        assertEquals(0, GameScore.compute(0, 999, 0))
    }

    @Test
    fun selectionLine_horizontalRtlStraightLine() {
        val grid = arrayOf(
            arrayOf("A", "B", "C"),
            arrayOf(".", ".", ".")
        )
        val start = GridCell(0, 2, "C")
        val end = GridCell(0, 0, "A")
        val line = GridSolver.selectionLine(start, end, grid)
        assertEquals(3, line.size)
        assertEquals("CBA", line.joinToString("") { it.letter })
    }

    private fun String.splitToCodepoints(): List<String> {
        val out = mutableListOf<String>()
        var i = 0
        while (i < length) {
            val cp = codePointAt(i)
            out.add(String(Character.toChars(cp)))
            i += Character.charCount(cp)
        }
        return out
    }
}
