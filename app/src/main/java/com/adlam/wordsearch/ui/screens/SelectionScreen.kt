package com.adlam.wordsearch.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.adlam.wordsearch.R
import com.adlam.wordsearch.data.WordRepository
import com.adlam.wordsearch.navigation.Screen
import com.adlam.wordsearch.ui.components.AdlamText
import com.adlam.wordsearch.ui.theme.AdlamAccent
import com.adlam.wordsearch.ui.theme.AdlamAccent2
import com.adlam.wordsearch.ui.theme.AdlamBackground
import com.adlam.wordsearch.ui.theme.AdlamSurface

private data class DifficultyOption(val id: String, val labelRes: Int, val gridLabel: String)

@Composable
fun SelectionScreen(navController: NavController) {
    var selectedTheme      by remember { mutableStateOf("") }
    var selectedDifficulty by remember { mutableStateOf("easy") }

    val difficulties = listOf(
        DifficultyOption("easy",    R.string.diff_easy,   "8×8"),
        DifficultyOption("medium",  R.string.diff_medium,  "12×12"),
        DifficultyOption("hard",    R.string.diff_hard,   "15×15"),
        DifficultyOption("extreme", R.string.diff_extreme, "20×20")
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AdlamBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Title
            AdlamText(
                text  = stringResource(R.string.title_selection),
                modifier = Modifier.testTag("selection_title"),
                style = MaterialTheme.typography.headlineMedium.copy(color = AdlamAccent),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(24.dp))

            // Theme grid 2×3 (5 themes)
            val themes = WordRepository.THEME_RES.entries.toList()
            LazyVerticalGrid(
                columns       = GridCells.Fixed(2),
                contentPadding = PaddingValues(4.dp),
                verticalArrangement   = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(themes) { (id, resId) ->
                    ThemeCard(
                        emoji     = WordRepository.THEME_EMOJI[id] ?: "🔤",
                        name      = stringResource(resId),
                        isSelected = id == selectedTheme,
                        onClick   = { selectedTheme = id },
                        modifier  = Modifier.testTag("theme_$id"),
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Difficulty buttons
            AdlamText(
                text  = stringResource(R.string.label_difficulty),
                style = MaterialTheme.typography.titleLarge.copy(color = AdlamAccent),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                difficulties.forEach { diff ->
                    DifficultyChip(
                        label      = stringResource(diff.labelRes),
                        gridLabel  = diff.gridLabel,
                        isSelected = diff.id == selectedDifficulty,
                        onClick    = { selectedDifficulty = diff.id },
                        modifier   = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Mode Selection
            AdlamText(
                text  = stringResource(R.string.label_mode),
                style = MaterialTheme.typography.titleLarge.copy(color = AdlamAccent),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            var selectedMode by remember { mutableStateOf("classic") }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ModeChip(
                    label = stringResource(R.string.mode_classic),
                    isSelected = selectedMode == "classic",
                    onClick = { selectedMode = "classic" },
                    modifier = Modifier.weight(1f)
                )
                ModeChip(
                    label = stringResource(R.string.mode_riddle),
                    isSelected = selectedMode == "riddle",
                    onClick = { selectedMode = "riddle" },
                    modifier = Modifier.weight(1f)
                )
                ModeChip(
                    label = stringResource(R.string.mode_timed),
                    isSelected = selectedMode == "timed",
                    onClick = { selectedMode = "timed" },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(24.dp))

            // Start button
            val canStart = selectedTheme.isNotEmpty()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("selection_start")
                    .height(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (canStart) Brush.horizontalGradient(listOf(AdlamAccent, AdlamAccent2))
                        else Brush.horizontalGradient(listOf(AdlamSurface, AdlamSurface))
                    )
                    .clickable(enabled = canStart) {
                        navController.navigate(
                            Screen.Game.createRoute(selectedTheme, selectedDifficulty, selectedMode)
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                AdlamText(
                    text  = stringResource(R.string.btn_start),
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = if (canStart) Color(0xFF0F172A) else AdlamAccent.copy(alpha = 0.4f)
                    ),
                    textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ThemeCard(
    emoji: String,
    name: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(1.4f)
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) AdlamAccent.copy(alpha = 0.15f) else AdlamSurface)
            .border(
                width = if (isSelected) 2.dp else 0.dp,
                color = if (isSelected) AdlamAccent else Color.Transparent,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = emoji, fontSize = 28.sp)
            Spacer(Modifier.height(6.dp))
            AdlamText(
                text  = name,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (isSelected) AdlamAccent else Color.White.copy(alpha = 0.7f)
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun DifficultyChip(
    label: String,
    gridLabel: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) AdlamAccent.copy(alpha = 0.15f) else AdlamSurface)
            .border(
                width = if (isSelected) 2.dp else 0.dp,
                color = if (isSelected) AdlamAccent else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AdlamText(
            text  = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = if (isSelected) AdlamAccent else Color.White.copy(alpha = 0.7f)
            ),
            textAlign = TextAlign.Center
        )
        Text(
            text  = gridLabel,
            style = MaterialTheme.typography.labelSmall.copy(
                color = AdlamAccent.copy(alpha = 0.5f)
            ),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ModeChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) AdlamAccent.copy(alpha = 0.15f) else AdlamSurface)
            .border(
                width = if (isSelected) 2.dp else 0.dp,
                color = if (isSelected) AdlamAccent else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        AdlamText(
            text  = label,
            style = MaterialTheme.typography.bodyLarge.copy(
                color = if (isSelected) AdlamAccent else Color.White.copy(alpha = 0.7f),
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            ),
            textAlign = TextAlign.Center
        )
    }
}
