package com.adlam.wordsearch.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection

@Composable
fun AdlamText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = TextStyle.Default,
    color: Color = Color.Unspecified,
    textAlign: TextAlign = TextAlign.Unspecified
) {
    val locale = LocalConfiguration.current.locales[0]
    val isRtl = locale.language == "ar" || locale.language == "ff"
    
    Text(
        text = text,
        modifier = modifier,
        style = style.copy(
            textDirection = if (isRtl) TextDirection.Rtl else TextDirection.Content
        ),
        color = color,
        textAlign = textAlign
    )
}