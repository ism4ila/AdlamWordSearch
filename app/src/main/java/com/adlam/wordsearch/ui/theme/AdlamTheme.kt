package com.adlam.wordsearch.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val AdlamColorScheme = darkColorScheme(
    primary = AdlamAccent,
    secondary = AdlamAccent2,
    background = AdlamBackground,
    surface = AdlamSurface,
    onPrimary = AdlamBackground,
    onSecondary = AdlamBackground,
    onBackground = AdlamAccent,
    onSurface = AdlamAccent
)

@Composable
fun AdlamTheme(
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val adlamTypography = getAdlamTypography(context.assets)

    MaterialTheme(
        colorScheme = AdlamColorScheme,
        typography = adlamTypography,
        content = content
    )
}