package com.adlam.wordsearch.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.adlam.wordsearch.R
import com.adlam.wordsearch.data.SettingsRepository
import com.adlam.wordsearch.navigation.Screen
import com.adlam.wordsearch.ui.LexiqueData
import com.adlam.wordsearch.ui.SoundManager
import com.adlam.wordsearch.ui.components.AdlamText
import com.adlam.wordsearch.ui.components.FOUND_COLORS
import com.adlam.wordsearch.ui.components.WordGrid
import com.adlam.wordsearch.ui.theme.AdlamAccent
import com.adlam.wordsearch.ui.theme.AdlamAccent2
import com.adlam.wordsearch.ui.theme.AdlamBackground
import com.adlam.wordsearch.ui.theme.AdlamSurface
import com.adlam.wordsearch.viewmodel.GameViewModel
import kotlinx.coroutines.delay

import com.adlam.wordsearch.viewmodel.GameMode

@Composable
fun GameScreen(
    navController: NavController,
    theme: String,
    difficulty: String,
    mode: String = "classic"
) {
    val context = LocalContext.current
    val soundManager = remember { SoundManager(context.applicationContext) }
    val settingsRepo = remember { SettingsRepository(context.applicationContext) }
    val vm: GameViewModel = viewModel(
        factory = GameViewModel.Factory(
            application = context.applicationContext as android.app.Application,
            theme       = theme,
            difficulty  = difficulty,
            settingsRepo = settingsRepo
        )
    )
    val state by vm.state.collectAsState()

    // Initialize game with mode
    LaunchedEffect(Unit) {
        val gameMode = when (mode) {
            "riddle" -> GameMode.RIDDLE
            "timed"  -> GameMode.TIMED
            else     -> GameMode.CLASSIC
        }
        vm.setupGame(gameMode)
    }

    var lastFoundWord by remember { mutableStateOf<String?>(null) }
    var showSuccessOverlay by remember { mutableStateOf(false) }
    var showPauseMenu by remember { mutableStateOf(false) }

    // Sound and Animation logic
    LaunchedEffect(state.foundWords.size) {
        if (state.foundWords.isNotEmpty()) {
            soundManager.playSuccess()
            lastFoundWord = state.foundWords.last()
            showSuccessOverlay = true
            delay(1500)
            showSuccessOverlay = false
        }
    }

    // Navigate to victory when game over
    LaunchedEffect(state.isGameOver) {
        if (state.isGameOver) {
            soundManager.playVictory()
            
            settingsRepo.unlockWords(state.foundWords)
            val earnedCoins = (state.score * 0.1f).toInt().coerceAtLeast(1)
            settingsRepo.addCoins(earnedCoins)
            
            val timeStr = state.timerSeconds.toString()
            navController.navigate(
                Screen.Victory.createRoute(
                    score = state.score,
                    time = timeStr,
                    hints = state.hintsUsed,
                    wordsFound = state.foundWords.size,
                    theme = theme,
                    difficulty = difficulty
                )
            ) { popUpTo(Screen.Game.route) { inclusive = true } }
        }
    }

    // Pause/resume timer with lifecycle
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val obs = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE  -> vm.pauseTimer()
                Lifecycle.Event.ON_RESUME -> vm.resumeTimer()
                else -> {}
            }
        }
        lifecycle.addObserver(obs)
        onDispose { 
            lifecycle.removeObserver(obs)
            soundManager.release()
        }
    }

    val timeFormatted = remember(state.timerSeconds, state.gameMode, state.maxTimeSeconds) {
        if (state.gameMode == GameMode.TIMED) {
            val remaining = (state.maxTimeSeconds - state.timerSeconds).coerceAtLeast(0)
            "%02d:%02d".format(remaining / 60, remaining % 60)
        } else {
            "%02d:%02d".format(state.timerSeconds / 60, state.timerSeconds % 60)
        }
    }

    val isTimeWarning = state.gameMode == GameMode.TIMED && 
        (state.maxTimeSeconds - state.timerSeconds) <= 30

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("game_screen")
            .background(AdlamBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            // ── Top bar ───────────────────────────────────────────────────
            TopBar(
                timeFormatted = timeFormatted,
                score         = state.score,
                onBack        = { 
                    soundManager.playClick()
                    showPauseMenu = true
                    vm.pauseTimer()
                },
                isWarning    = isTimeWarning
            )

            Spacer(Modifier.height(8.dp))

            // ── Word grid ─────────────────────────────────────────────────
            if (state.grid.isNotEmpty()) {
                WordGrid(
                    grid            = state.grid,
                    selectedCells   = state.currentSelection,
                    foundWords      = state.foundWords,
                    placedWords     = state.placedWords,
                    foundWordColors = state.foundWordColors,
                    hintCells       = state.hintCells,
                    onDragStart     = vm::onDragStart,
                    onDragUpdate    = vm::onDragUpdate,
                    onDragEnd       = vm::onDragEnd,
                    modifier        = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                )
            }

            Spacer(Modifier.height(12.dp))

            // ── Word chips ────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.wordsToFind.forEach { wordModel ->
                    val found = wordModel.word in state.foundWords
                    val colorIndex = state.foundWordColors[wordModel.word]
                    
                    // Logic for display text
                    val displayText = if (state.gameMode == GameMode.RIDDLE) {
                        LexiqueData.getTranslation(wordModel.word)
                    } else {
                        wordModel.word
                    }

                    WordChip(
                        word       = displayText,
                        isFound    = found,
                        foundColor = if (colorIndex != null) FOUND_COLORS[colorIndex % 3] else null,
                        isAdlam    = state.gameMode == GameMode.CLASSIC
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // ── Hint button ───────────────────────────────────────────────
            val hintsLeft = 3 - state.hintsUsed
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (hintsLeft > 0) Color(0xFFfbbf24)
                        else AdlamSurface
                    )
                    .clickable(enabled = hintsLeft > 0) { 
                        soundManager.playClick()
                        vm.useHint() 
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "💡", style = MaterialTheme.typography.bodyLarge)
                    AdlamText(
                        text  = stringResource(R.string.btn_hint) + "  ($hintsLeft)",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = if (hintsLeft > 0) Color(0xFF0F172A)
                                    else AdlamAccent.copy(alpha = 0.4f)
                        )
                    )
                }
            }
        }

        // ── Pause Menu Overlay ────────────────────────────────────────────
        AnimatedVisibility(
            visible = showPauseMenu,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.7f))
                    .clickable(enabled = false) {}, // Intercept clicks
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(AdlamBackground)
                        .border(2.dp, AdlamSurface, RoundedCornerShape(24.dp))
                        .padding(24.dp)
                ) {
                    AdlamText(
                        text = stringResource(R.string.label_pause),
                        style = MaterialTheme.typography.headlineMedium.copy(color = AdlamAccent)
                    )
                    Spacer(Modifier.height(32.dp))
                    
                    // Resume
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(AdlamAccent)
                            .clickable {
                                soundManager.playClick()
                                showPauseMenu = false
                                vm.resumeTimer()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        AdlamText(
                            text = stringResource(R.string.btn_resume),
                            style = MaterialTheme.typography.titleLarge.copy(color = Color(0xFF0F172A))
                        )
                    }
                    
                    Spacer(Modifier.height(16.dp))
                    
                    // Restart/Quit
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(AdlamSurface)
                            .clickable {
                                soundManager.playClick()
                                navController.popBackStack()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        AdlamText(
                            text = stringResource(R.string.btn_home),
                            style = MaterialTheme.typography.bodyLarge.copy(color = Color.White)
                        )
                    }
                }
            }
        }

        // ── Success Overlay ───────────────────────────────────────────────
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            AnimatedVisibility(
                visible = showSuccessOverlay,
                enter = fadeIn() + scaleIn(initialScale = 0.8f),
                exit = fadeOut() + scaleOut(targetScale = 1.2f)
            ) {
                lastFoundWord?.let { word ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(AdlamSurface.copy(alpha = 0.95f))
                            .border(2.dp, AdlamAccent, RoundedCornerShape(24.dp))
                            .padding(horizontal = 40.dp, vertical = 24.dp)
                    ) {
                        Text("✨", fontSize = 40.sp)
                        Spacer(Modifier.height(12.dp))
                        AdlamText(
                            text = word,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = LexiqueData.getTranslation(word),
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = AdlamAccent,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TopBar(timeFormatted: String, score: Int, onBack: () -> Unit, isWarning: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        // Back / pause
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(AdlamSurface)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Text("⏸", style = MaterialTheme.typography.bodyLarge)
        }

        // Timer
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(if (isWarning) Color(0xFFEF4444) else AdlamSurface)
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Text(
                text  = timeFormatted,
                style = MaterialTheme.typography.bodyLarge.copy(color = Color.White)
            )
        }

        // Score
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(AdlamSurface)
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text("⭐", style = MaterialTheme.typography.bodyMedium)
                Text(
                    text  = score.toString(),
                    style = MaterialTheme.typography.bodyLarge.copy(color = AdlamAccent)
                )
            }
        }
    }
}

@Composable
private fun WordChip(word: String, isFound: Boolean, foundColor: Color?, isAdlam: Boolean = true) {
    val bg     = foundColor?.copy(alpha = 0.15f) ?: AdlamSurface
    val border = foundColor ?: Color.Transparent

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .border(if (isFound) 1.5.dp else 0.dp, border, RoundedCornerShape(20.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        if (isAdlam) {
            AdlamText(
                text  = word,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color          = if (isFound) foundColor ?: AdlamAccent
                                     else Color.White.copy(alpha = 0.6f),
                    textDecoration = if (isFound) TextDecoration.LineThrough
                                     else TextDecoration.None
                )
            )
        } else {
            Text(
                text  = word,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color          = if (isFound) foundColor ?: AdlamAccent
                                     else Color.White.copy(alpha = 0.6f),
                    textDecoration = if (isFound) TextDecoration.LineThrough
                                     else TextDecoration.None
                )
            )
        }
    }
}
