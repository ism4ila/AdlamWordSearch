package com.adlam.wordsearch.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.adlam.wordsearch.R
import com.adlam.wordsearch.data.ScoreRepository
import com.adlam.wordsearch.data.WordRepository
import com.adlam.wordsearch.model.ScoreEntity
import com.adlam.wordsearch.ui.components.AdlamText
import com.adlam.wordsearch.ui.theme.AdlamAccent
import com.adlam.wordsearch.ui.theme.AdlamAccent2
import com.adlam.wordsearch.ui.theme.AdlamBackground
import com.adlam.wordsearch.ui.theme.AdlamSurface
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

private data class DiffTab(val id: String, val labelRes: Int)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScoresScreen(navController: NavController) {
    val context = LocalContext.current
    val repository = remember { ScoreRepository(context.applicationContext) }
    val scope = rememberCoroutineScope()

    val diffTabs = listOf(
        DiffTab("easy", R.string.diff_easy),
        DiffTab("medium", R.string.diff_medium),
        DiffTab("hard", R.string.diff_hard)
    )

    var tabIndex by remember { mutableIntStateOf(0) }
    val difficulty = diffTabs[tabIndex].id

    var rows by remember(difficulty) { mutableStateOf<List<ScoreEntity>>(emptyList()) }
    var showClearDialog by remember { mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(difficulty) {
        repository.getTopScores(difficulty).collectLatest { rows = it }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("scores_screen")
            .background(AdlamBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AdlamSurface)
                        .clickable { navController.popBackStack() }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    AdlamText(
                        text = stringResource(R.string.btn_back),
                        style = MaterialTheme.typography.bodyLarge.copy(color = AdlamAccent2)
                    )
                }
                AdlamText(
                    text = stringResource(R.string.title_scores),
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.titleLarge.copy(color = AdlamAccent),
                    textAlign = TextAlign.Center
                )
            }

            PrimaryTabRow(
                modifier = Modifier.fillMaxWidth(),
                selectedTabIndex = tabIndex,
                containerColor = AdlamBackground,
                contentColor = AdlamAccent
            ) {
                diffTabs.forEachIndexed { i, tab ->
                    Tab(
                        selected = tabIndex == i,
                        onClick = { tabIndex = i },
                        text = {
                            AdlamText(
                                text = stringResource(tab.labelRes),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = if (tabIndex == i) AdlamAccent
                                    else Color.White.copy(alpha = 0.55f)
                                )
                            )
                        }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                itemsIndexed(rows) { index, score ->
                    ScoreRow(rank = index, entity = score)
                }
            }

            Spacer(Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF7f1d1d).copy(alpha = 0.45f))
                    .clickable { showClearDialog = true },
                contentAlignment = Alignment.Center
            ) {
                AdlamText(
                    text = stringResource(R.string.btn_clear_scores),
                    style = MaterialTheme.typography.bodyLarge.copy(color = Color(0xFFfecaca))
                )
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = {
                AdlamText(
                    text = stringResource(R.string.dialog_clear_title),
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                AdlamText(
                    text = stringResource(R.string.dialog_clear_msg),
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.75f))
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        scope.launch { repository.clearAll() }
                    }
                ) {
                    AdlamText(text = stringResource(R.string.btn_confirm), color = Color(0xFFfecaca))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    AdlamText(text = stringResource(R.string.btn_cancel), color = AdlamAccent2)
                }
            },
            containerColor = AdlamSurface
        )
    }
}

@Composable
private fun ScoreRow(rank: Int, entity: ScoreEntity) {
    val medal = when (rank) {
        0 -> "🥇"
        1 -> "🥈"
        2 -> "🥉"
        else -> "${rank + 1}"
    }
    val themeLabel = stringResource(WordRepository.THEME_RES[entity.theme] ?: R.string.btn_play)
    val timeStr = "%02d:%02d".format(entity.timeSeconds / 60, entity.timeSeconds % 60)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(AdlamSurface)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = medal,
            modifier = Modifier.padding(end = 4.dp),
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = if (rank < 3) 22.sp else 16.sp
            )
        )
        Column(modifier = Modifier.weight(1f)) {
            AdlamText(
                text = entity.playerName,
                style = MaterialTheme.typography.titleSmall.copy(color = AdlamAccent)
            )
            AdlamText(
                text = themeLabel,
                style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.65f))
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = timeStr,
                style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.85f))
            )
            Text(
                text = entity.score.toString(),
                style = MaterialTheme.typography.titleMedium.copy(color = AdlamAccent2)
            )
        }
    }
}
