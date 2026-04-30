package com.adlam.wordsearch.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import android.content.Intent
import com.adlam.wordsearch.R
import com.adlam.wordsearch.data.ScoreRepository
import com.adlam.wordsearch.engine.GameScore
import com.adlam.wordsearch.model.ScoreEntity
import com.adlam.wordsearch.navigation.Screen
import com.adlam.wordsearch.ui.components.AdlamText
import com.adlam.wordsearch.ui.theme.AdlamAccent
import com.adlam.wordsearch.ui.theme.AdlamAccent2
import com.adlam.wordsearch.ui.theme.AdlamBackground
import com.adlam.wordsearch.ui.theme.AdlamSurface
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val VictoryGold = Color(0xFFfbbf24)

/** Nom affiché par défaut tant qu’il n’y a pas de saisie joueur dédiée */
private const val DEFAULT_PLAYER_NAME = "𞤀𞤥𞤯𞤫"

private fun starRating(score: Int, wordsFound: Int): Int {
    if (wordsFound <= 0) return 1
    val ideal = wordsFound * GameScore.PTS_PER_WORD
    if (ideal <= 0) return 1
    val ratio = score.toFloat() / ideal
    return when {
        ratio >= 0.75f -> 3
        ratio >= 0.45f -> 2
        else -> 1
    }
}

@Composable
fun VictoryScreen(
    navController: NavController,
    score: Int,
    time: String,
    hints: Int,
    wordsFound: Int,
    theme: String,
    difficulty: String
) {
    val context = LocalContext.current
    val repository = remember { ScoreRepository(context.applicationContext) }
    var scoreSavedId by rememberSaveable { mutableStateOf<Long?>(null) }
    var playerName by rememberSaveable { mutableStateOf(DEFAULT_PLAYER_NAME) }

    val seconds = time.toIntOrNull() ?: 0
    val timeFormatted = remember(seconds) {
        "%02d:%02d".format(seconds / 60, seconds % 60)
    }
    val stars = remember(score, wordsFound) { starRating(score, wordsFound) }

    // First save
    LaunchedEffect(Unit) {
        if (scoreSavedId == null) {
            scoreSavedId = repository.insertScore(
                ScoreEntity(
                    playerName = playerName,
                    score = score,
                    timeSeconds = seconds,
                    theme = theme,
                    difficulty = difficulty,
                    hintsUsed = hints,
                    date = System.currentTimeMillis()
                )
            )
        }
    }

    // Update name
    LaunchedEffect(playerName) {
        val id = scoreSavedId ?: return@LaunchedEffect
        // Debounce name update
        delay(500)
        repository.updatePlayerName(id, playerName)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AdlamBackground)
    ) {
        VictoryConfettiOverlay(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("✨", fontSize = 40.sp)

            Spacer(Modifier.height(12.dp))

            AdlamText(
                text = stringResource(R.string.msg_victory),
                modifier = Modifier.testTag("victory_title"),
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = VictoryGold,
                    textAlign = TextAlign.Center
                ),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) { i ->
                    Text(
                        text = if (i < stars) "⭐" else "☆",
                        fontSize = 32.sp
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // Player Name Input
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(AdlamSurface)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AdlamText(
                    text = stringResource(R.string.label_name_input),
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.6f))
                )
                
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = playerName,
                    onValueChange = { playerName = it },
                    textStyle = TextStyle(
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AdlamAccent,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                        focusedContainerColor = AdlamBackground.copy(alpha = 0.3f),
                        unfocusedContainerColor = AdlamBackground.copy(alpha = 0.3f)
                    ),
                    singleLine = true
                )
            }

            Spacer(Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(AdlamSurface)
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StatRow(emoji = "📝", label = stringResource(R.string.stat_words), value = wordsFound.toString())
                StatRow(emoji = "⏱", label = stringResource(R.string.label_difficulty), value = timeFormatted)
                StatRow(emoji = "💡", label = stringResource(R.string.btn_hint), value = hints.toString())
                StatRow(emoji = "⭐", label = stringResource(R.string.label_best_score), value = score.toString())
            }

            Spacer(Modifier.height(28.dp))

            VictoryButton(
                text = stringResource(R.string.btn_play_again),
                gradient = Brush.horizontalGradient(listOf(AdlamAccent, AdlamAccent2)),
                textColor = Color(0xFF0F172A),
                onClick = {
                    navController.navigate(Screen.Game.createRoute(theme, difficulty)) {
                        popUpTo(Screen.Home.route)
                    }
                }
            )

            Spacer(Modifier.height(10.dp))

            VictoryButton(
                text = stringResource(R.string.btn_new_game),
                gradient = null,
                surface = true,
                textColor = AdlamAccent2,
                onClick = {
                    navController.navigate(Screen.Selection.route) {
                        popUpTo(Screen.Home.route)
                    }
                }
            )

            Spacer(Modifier.height(10.dp))

            VictoryButton(
                text = stringResource(R.string.btn_home),
                gradient = null,
                surface = true,
                textColor = AdlamAccent.copy(alpha = 0.85f),
                onClick = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )

            Spacer(Modifier.height(16.dp))

            // Share Button
            Row(
                modifier = Modifier
                    .clickable {
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "Adlam Word Search: I found $wordsFound words in $timeFormatted with a score of $score! \n\nDownload Adlam Word Search now!"
                            )
                            type = "text/plain"
                        }
                        val shareIntent = Intent.createChooser(sendIntent, null)
                        context.startActivity(shareIntent)
                    }
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("📤", fontSize = 18.sp)
                AdlamText(
                    text = stringResource(R.string.label_share),
                    style = MaterialTheme.typography.bodyMedium.copy(color = AdlamAccent)
                )

            }
        }
    }
}

@Composable
private fun VictoryConfettiOverlay(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "confetti")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(5_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )
    val seed = remember { Random(42) }
    val particles = remember {
        List(48) {
            Triple(
                seed.nextFloat(),
                seed.nextFloat(),
                listOf(
                    Color(0xFFfbbf24),
                    Color(0xFF38bdf8),
                    Color(0xFFa78bfa),
                    Color(0xFFf472b6)
                ).random(seed)
            )
        }
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        particles.forEachIndexed { i, (nx, ny, color) ->
            val baseX = nx * w
            val baseY = ny * h
            val t = (phase + i * 0.02f) % 1f
            val y = (baseY + t * h * 1.2f) % (h + 40f) - 20f
            val x = baseX + sin((t + i) * 6.28f) * 24f
            val rot = (t + nx) * 6.28f
            val sparkle = (sin(rot * 3f) * 0.5f + 0.5f).coerceIn(0.35f, 1f)
            val r = 3f + (i % 4)
            drawCircle(
                color = color.copy(alpha = sparkle),
                radius = r,
                center = Offset(x, y)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.25f * sparkle),
                radius = r * 0.45f,
                center = Offset(x - r * 0.3f, y - r * 0.3f)
            )
        }
        repeat(12) { i ->
            val a = (phase * 6.28f + i * 0.5f)
            val cx = w * 0.5f + cos(a) * (w * 0.35f)
            val cy = h * 0.22f + sin(a * 1.3f) * 18f
            drawCircle(
                color = VictoryGold.copy(alpha = 0.35f),
                radius = 2.5f,
                center = Offset(cx, cy)
            )
        }
    }
}

@Composable
private fun VictoryButton(
    text: String,
    gradient: Brush?,
    surface: Boolean = false,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = when {
        gradient != null -> gradient
        surface -> Brush.linearGradient(listOf(AdlamSurface, AdlamSurface))
        else -> Brush.linearGradient(listOf(AdlamSurface, AdlamSurface))
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        AdlamText(
            text = text,
            style = MaterialTheme.typography.titleMedium.copy(color = textColor),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun StatRow(emoji: String, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(emoji, style = MaterialTheme.typography.bodyLarge)
            AdlamText(
                text = label,
                style = MaterialTheme.typography.bodyLarge.copy(color = Color.White.copy(alpha = 0.7f))
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(color = AdlamAccent)
        )
    }
}
