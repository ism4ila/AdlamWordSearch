package com.adlam.wordsearch

import androidx.compose.runtime.SideEffect
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.navigation.NavHostController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.adlam.wordsearch.navigation.AdlamNavGraph
import com.adlam.wordsearch.navigation.Screen
import com.adlam.wordsearch.ui.theme.AdlamTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AdlamNavigationInstrumentedTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun mainActivity_showsHomeTitle_andAdlamLoads() {
        composeRule.onNodeWithTag("home_title", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun navigate_home_selection_game() {
        composeRule.onNodeWithTag("home_play").performClick()
        composeRule.onNodeWithTag("selection_title", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("theme_animals").performClick()
        composeRule.onNodeWithTag("selection_start").performClick()
        composeRule.onNodeWithTag("game_screen").assertIsDisplayed()
    }

    @Test
    fun navigate_home_scores() {
        composeRule.onNodeWithTag("home_scores").performClick()
        composeRule.onNodeWithTag("scores_screen").assertIsDisplayed()
    }
}
