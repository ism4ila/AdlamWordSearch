package com.adlam.wordsearch

import androidx.compose.runtime.SideEffect
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.adlam.wordsearch.navigation.AdlamNavGraph
import com.adlam.wordsearch.navigation.Screen
import com.adlam.wordsearch.ui.theme.AdlamTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

/**
 * Vérifie que les écrans ④ (Victoire) et ⑤ (Scores) sont atteignables dans le même graphe
 * que l’accueil — complète la chaîne des 5 écrans avec [AdlamNavigationInstrumentedTest].
 */
@RunWith(JUnit4::class)
class AdlamNavRoutesInstrumentedTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun victory_and_scores_screensReachableInNavGraph() {
        val navHolder = arrayOfNulls<NavHostController>(1)
        composeRule.setContent {
            AdlamTheme {
                val nav = rememberNavController()
                SideEffect { navHolder[0] = nav }
                AdlamNavGraph(navController = nav)
            }
        }

        composeRule.runOnIdle {
            navHolder[0]!!.navigate(
                Screen.Victory.createRoute(
                    score = 120,
                    time = "30",
                    hints = 0,
                    wordsFound = 6,
                    theme = "animals",
                    difficulty = "easy"
                )
            )
        }
        composeRule.onNodeWithTag("victory_title", useUnmergedTree = true).assertIsDisplayed()

        composeRule.runOnIdle {
            navHolder[0]!!.navigate(Screen.Scores.route) {
                launchSingleTop = true
            }
        }
        composeRule.onNodeWithTag("scores_screen").assertIsDisplayed()
    }
}
