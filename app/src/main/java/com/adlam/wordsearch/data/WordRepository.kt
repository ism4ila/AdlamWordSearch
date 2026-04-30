package com.adlam.wordsearch.data

import android.content.Context
import com.adlam.wordsearch.R
import com.adlam.wordsearch.data.model.WordModel
import org.json.JSONArray

class WordRepository(private val context: Context) {

    companion object {
        /** Theme ID → Resource ID for name */
        val THEME_RES: Map<String, Int> = mapOf(
            "animals" to R.string.theme_animals,
            "family"  to R.string.theme_family,
            "nature"  to R.string.theme_nature,
            "body"    to R.string.theme_body,
            "food"    to R.string.theme_food,
            "colors"  to R.string.theme_colors,
            "numbers" to R.string.theme_numbers,
            "objects" to R.string.theme_objects
        )

        /** Theme ID → Adlam display name (legacy fallback) */
        val THEMES: Map<String, String> = linkedMapOf(
            "animals" to "𞤁𞤫𞤺𞤫𞤤𞤭",
            "family"  to "𞤔𞤵𞤪𞤢𞤤𞤫",
            "nature"  to "𞤱𞤵𞤤𞤢𞤤𞤭",
            "body"    to "𞤙𞤭𞤤𞤢𞤤 𞤙𞤮𞤤",
            "food"    to "𞤁𞤮𞤶𞤭",
            "colors"  to "𞤑𞤵𞤤𞤢𞤤𞤭",
            "numbers" to "𞤐𞤵𞤥𞤪𞤵",
            "objects" to "𞤁𞤣𞤭𞤲𞤢𞤣𞤫"
        )

        /** Theme emoji (decorative) */
        val THEME_EMOJI: Map<String, String> = mapOf(
            "animals" to "🦁",
            "family"  to "👨‍👩‍👧‍👦",
            "nature"  to "🌿",
            "body"    to "🫀",
            "food"    to "🍲",
            "colors"  to "🎨",
            "numbers" to "🔢",
            "objects" to "📦"
        )

        fun gridSize(difficulty: String) = when (difficulty) {
            "medium"   -> 12
            "hard"     -> 15
            "extreme"  -> 20
            else       -> 8      // easy (default)
        }

        fun wordCount(difficulty: String) = when (difficulty) {
            "medium"  -> 10
            "hard"    -> 14
            "extreme"-> 18
            else      -> 6
        }
    }

    /**
     * Load words for [theme] filtered by [difficulty] length constraints.
     * Uses codePointCount so Adlam supplementary chars are counted correctly.
     */
    fun getWords(theme: String, difficulty: String): List<WordModel> {
        val json   = context.assets.open("words/$theme.json").bufferedReader().readText()
        val arr    = JSONArray(json)
        val all    = (0 until arr.length()).map { arr.getString(it) }

        val filtered = all.filter { word ->
            val len = word.codePointCount(0, word.length)
            when (difficulty) {
                "easy"    -> len in 3..5
                "medium"  -> len in 5..8
                "hard"    -> len >= 6
                "extreme" -> len >= 5
                else      -> true
            }
        }

        return filtered.shuffled().take(wordCount(difficulty))
            .map { WordModel(it, theme) }
    }
}
