package com.adlam.wordsearch.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Highlight colors for found words — cycles through indices. */
val FOUND_COLORS = listOf(
    Color(0xFF38BDF8), // sky blue
    Color(0xFF818CF8), // indigo
    Color(0xFF34D399)  // emerald
)
val SELECTION_COLOR = Color(0xFFfbbf24)              // amber — current drag
val HINT_COLOR      = Color(0xFFfbbf24).copy(alpha = 0.4f)

/**
 * Single cell in the word-search grid.
 * Background animates when the cell is found / selected / hinted.
 */
@Composable
fun GridCellItem(
    letter: String,
    cellSize: Dp,
    isSelected: Boolean,      // Kept for signature compatibility but ignored
    foundColorIndex: Int?,    // Kept for signature compatibility but ignored
    isHint: Boolean,
    modifier: Modifier = Modifier
) {
    val targetColor = if (isHint) HINT_COLOR else Color.Transparent
    val bgColor by animateColorAsState(
        targetValue    = targetColor,
        animationSpec  = tween(300),
        label          = "cellBg"
    )

    Box(
        modifier = modifier
            .size(cellSize)
            .background(bgColor)
            .border(0.5.dp, Color.White.copy(alpha = 0.04f)),
        contentAlignment = Alignment.Center
    ) {
        AdlamText(
            text      = letter,
            style     = MaterialTheme.typography.bodyMedium.copy(
                color     = Color.White.copy(alpha = 0.9f),
                fontSize  = (cellSize.value * 0.45f).sp,
                textAlign = TextAlign.Center
            ),
            textAlign = TextAlign.Center
        )
    }
}
