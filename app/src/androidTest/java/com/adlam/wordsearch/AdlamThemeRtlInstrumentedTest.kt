package com.adlam.wordsearch

import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.LayoutDirection
import com.adlam.wordsearch.ui.theme.AdlamTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class AdlamThemeRtlInstrumentedTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun adlamTheme_providesRtlLayoutDirection() {
        var direction: LayoutDirection? = null
        composeRule.setContent {
            AdlamTheme {
                direction = LocalLayoutDirection.current
            }
        }
        composeRule.runOnIdle {
            assertEquals(LayoutDirection.Rtl, direction)
        }
    }
}
