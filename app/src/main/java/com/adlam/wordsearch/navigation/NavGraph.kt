package com.adlam.wordsearch.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.adlam.wordsearch.billing.BillingManager
import com.adlam.wordsearch.ui.screens.GameScreen
import com.adlam.wordsearch.ui.screens.HomeScreen
import com.adlam.wordsearch.ui.screens.LexiqueScreen
import com.adlam.wordsearch.ui.screens.ScoresScreen
import com.adlam.wordsearch.ui.screens.SelectionScreen
import com.adlam.wordsearch.ui.screens.SettingsScreen
import com.adlam.wordsearch.ui.screens.ShopScreen
import com.adlam.wordsearch.ui.screens.VictoryScreen

@Composable
fun AdlamNavGraph(navController: NavHostController, billingManager: BillingManager) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        // RTL transitions: forward = enter from left, exit to right
        enterTransition = { slideInHorizontally { -it } + fadeIn() },
        exitTransition = { slideOutHorizontally { it } + fadeOut() },
        // RTL back navigation: enter from right, exit to left
        popEnterTransition = { slideInHorizontally { it } + fadeIn() },
        popExitTransition = { slideOutHorizontally { -it } + fadeOut() }
    ) {
        composable(Screen.Home.route) {
            HomeScreen(navController = navController)
        }
        composable(Screen.Selection.route) {
            SelectionScreen(navController = navController)
        }
        composable(
            route = Screen.Game.route,
            arguments = listOf(
                navArgument("theme") { type = NavType.StringType },
                navArgument("difficulty") { type = NavType.StringType },
                navArgument("mode") { 
                    type = NavType.StringType
                    defaultValue = "classic"
                }
            )
        ) { backStackEntry ->
            GameScreen(
                navController = navController,
                theme = backStackEntry.arguments?.getString("theme") ?: "",
                difficulty = backStackEntry.arguments?.getString("difficulty") ?: "",
                mode = backStackEntry.arguments?.getString("mode") ?: "classic"
            )
        }
        composable(
            route = Screen.Victory.route,
            arguments = listOf(
                navArgument("score") { type = NavType.IntType },
                navArgument("time") { type = NavType.StringType },
                navArgument("hints") { type = NavType.IntType },
                navArgument("wordsFound") { type = NavType.IntType },
                navArgument("theme") { type = NavType.StringType },
                navArgument("difficulty") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            VictoryScreen(
                navController = navController,
                score = backStackEntry.arguments?.getInt("score") ?: 0,
                time = backStackEntry.arguments?.getString("time") ?: "0",
                hints = backStackEntry.arguments?.getInt("hints") ?: 0,
                wordsFound = backStackEntry.arguments?.getInt("wordsFound") ?: 0,
                theme = backStackEntry.arguments?.getString("theme") ?: "",
                difficulty = backStackEntry.arguments?.getString("difficulty") ?: ""
            )
        }
        composable(Screen.Scores.route) {
            ScoresScreen(navController = navController)
        }
        composable(Screen.Settings.route) {
            SettingsScreen(navController = navController)
        }
        composable(Screen.Lexique.route) {
            LexiqueScreen(navController = navController)
        }
        composable(Screen.Shop.route) {
            ShopScreen(navController = navController, billingManager = billingManager)
        }
    }
}
