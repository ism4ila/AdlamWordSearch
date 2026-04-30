package com.adlam.wordsearch.model

// GridCell.letter is String (not Char) because Adlam characters are
// supplementary Unicode (U+1E900+), requiring two UTF-16 code units each.
data class GridCell(val row: Int, val col: Int, val letter: String)

data class PlacedWord(val word: String, val cells: List<GridCell>, val direction: Direction)

enum class Direction {
    HORIZONTAL_RTL,      // right → left  (natural Adlam reading direction)
    VERTICAL,            // top  → bottom
    DIAGONAL_DOWN_RIGHT, // top-left → bottom-right
    DIAGONAL_DOWN_LEFT   // top-right → bottom-left
}

// Returned by GridGenerator; grid uses String cells for Adlam supplementary chars
data class GridResult(
    val grid: Array<Array<String>>,
    val placedWords: List<PlacedWord>
) {
    // Array equality is reference-based; override for value semantics
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is GridResult) return false
        return placedWords == other.placedWords && grid.contentDeepEquals(other.grid)
    }
    override fun hashCode(): Int = 31 * grid.contentDeepHashCode() + placedWords.hashCode()
}
