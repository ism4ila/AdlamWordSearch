package com.adlam.wordsearch.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Selection : Screen("selection")
    object Game : Screen("game/{theme}/{difficulty}?mode={mode}") {
        fun createRoute(theme: String, difficulty: String, mode: String = "classic") = 
            "game/$theme/$difficulty?mode=$mode"
    }
    object Victory : Screen("victory/{score}/{time}/{hints}/{wordsFound}/{theme}/{difficulty}") {
        fun createRoute(
            score: Int,
            time: String,
            hints: Int,
            wordsFound: Int,
            theme: String,
            difficulty: String
        ) = "victory/$score/$time/$hints/$wordsFound/$theme/$difficulty"
    }
    object Scores : Screen("scores")
    object Settings : Screen("settings")
    object Lexique : Screen("lexique")
    object Shop : Screen("shop")
}