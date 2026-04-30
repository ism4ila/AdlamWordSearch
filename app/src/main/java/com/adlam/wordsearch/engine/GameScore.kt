package com.adlam.wordsearch.engine

import kotlin.math.max

object GameScore {
    const val PTS_PER_WORD = 100
    const val PTS_PER_SEC = 10
    const val PTS_PER_HINT = 50

    fun compute(foundWords: Int, timerSeconds: Int, hintsUsed: Int): Int =
        max(
            0,
            foundWords * PTS_PER_WORD - timerSeconds * PTS_PER_SEC - hintsUsed * PTS_PER_HINT
        )
}
