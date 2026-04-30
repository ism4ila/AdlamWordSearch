package com.adlam.wordsearch.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.adlam.wordsearch.data.WordRepository
import com.adlam.wordsearch.data.model.WordModel
import com.adlam.wordsearch.engine.GameScore
import com.adlam.wordsearch.engine.GridGenerator
import com.adlam.wordsearch.engine.GridSolver
import com.adlam.wordsearch.model.GridCell
import com.adlam.wordsearch.model.PlacedWord
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val MAX_HINTS = 3

enum class GameMode { CLASSIC, RIDDLE, TIMED }

data class GameState(
    val grid: Array<Array<String>>     = emptyArray(),
    val gridSize: Int                  = 8,
    val wordsToFind: List<WordModel>   = emptyList(),
    val placedWords: List<PlacedWord>  = emptyList(),
    val foundWords: Set<String>        = emptySet(),
    /** word → color index (0,1,2 cycling) */
    val foundWordColors: Map<String, Int> = emptyMap(),
    val currentSelection: List<GridCell>  = emptyList(),
    val timerSeconds: Int              = 0,
    val maxTimeSeconds: Int            = 0,
    val hintsUsed: Int                 = 0,
    val hintCells: Set<Pair<Int, Int>> = emptySet(),
    val isGameOver: Boolean            = false,
    val gameMode: GameMode             = GameMode.CLASSIC,
    val isTimeUp: Boolean             = false
) {
    val score: Int
        get() = GameScore.compute(foundWords.size, timerSeconds, hintsUsed)

    val timeRemaining: Int
        get() = if (gameMode == GameMode.TIMED) (maxTimeSeconds - timerSeconds).coerceAtLeast(0) else 0
}

class GameViewModel(
    application: Application,
    private val theme: String,
    private val difficulty: String,
    private val settingsRepo: com.adlam.wordsearch.data.SettingsRepository
) : AndroidViewModel(application) {

    private val repo = WordRepository(application)

    private val _state = MutableStateFlow(GameState())
    val state: StateFlow<GameState> = _state.asStateFlow()

    private var timerJob: Job? = null
    private var dragStart: GridCell? = null

    init { 
        // We could pass mode in constructor too, but let's assume it's passed via Route or state.
        // For now, let's allow setting it during start.
    }

    // ── Initialisation ───────────────────────────────────────────────────────

    fun setupGame(mode: GameMode) {
        val size     = WordRepository.gridSize(difficulty)
        val words    = repo.getWords(theme, difficulty)
        val result   = GridGenerator.generateGrid(size, words.map { it.word })

        val maxTime = when (mode) {
            GameMode.TIMED -> when (difficulty) {
                "easy"    -> 120
                "medium"  -> 180
                "hard"    -> 300
                "extreme" -> 480
                else      -> 120
            }
            else -> 0
        }

        _state.value = GameState(
            grid         = result.grid,
            gridSize     = size,
            wordsToFind  = words,
            placedWords  = result.placedWords,
            gameMode     = mode,
            maxTimeSeconds = maxTime
        )
        startTimer()
    }

    // ── Timer ─────────────────────────────────────────────────────────────────

    fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (!_state.value.isGameOver && !_state.value.isTimeUp) {
                delay(1_000)
                _state.update { st ->
                    val newTime = st.timerSeconds + 1
                    val timeUp = st.gameMode == GameMode.TIMED && newTime >= st.maxTimeSeconds
                    st.copy(
                        timerSeconds = newTime,
                        isGameOver = if (timeUp) true else st.isGameOver,
                        isTimeUp = timeUp
                    )
                }
            }
        }
    }

    fun pauseTimer() { timerJob?.cancel() }
    fun resumeTimer() { if (!_state.value.isGameOver && !_state.value.isTimeUp) startTimer() }

    // ── Drag / Selection ─────────────────────────────────────────────────────

    fun onDragStart(cell: GridCell) {
        dragStart = cell
        _state.update { it.copy(currentSelection = listOf(cell)) }
    }

    fun onDragUpdate(cell: GridCell) {
        val start = dragStart ?: return
        val grid  = _state.value.grid
        val line  = GridSolver.selectionLine(start, cell, grid)
        _state.update { it.copy(currentSelection = line) }
    }

    fun onDragEnd() {
        val sel   = _state.value.currentSelection
        val words = _state.value.wordsToFind.map { it.word }
        val found = GridSolver.solve(sel, words)

        if (found != null && found !in _state.value.foundWords) {
            val colorIndex = _state.value.foundWords.size % 3
            val newFound   = _state.value.foundWords + found
            val newColors  = _state.value.foundWordColors + (found to colorIndex)
            val gameOver   = newFound.size == _state.value.wordsToFind.size

            _state.update { it.copy(
                foundWords      = newFound,
                foundWordColors = newColors,
                currentSelection = emptyList(),
                isGameOver      = gameOver
            )}

            if (gameOver) pauseTimer()
        } else {
            _state.update { it.copy(currentSelection = emptyList()) }
        }
        dragStart = null
    }

    // ── Hint ─────────────────────────────────────────────────────────────────

    fun useHint() {
        val s = _state.value
        if (s.hintsUsed >= MAX_HINTS || s.isGameOver) return

        // Cost of hint is 10 coins. Deduct it, else return.
        if (!settingsRepo.spendCoins(10)) return

        // Find first unfound placed word and reveal its first cell
        val target = s.placedWords.firstOrNull { pw ->
            pw.word !in s.foundWords && pw.cells.firstOrNull()?.let {
                (it.row to it.col) !in s.hintCells
            } == true
        } ?: return

        val hintCell = target.cells.first()
        _state.update { it.copy(
            hintsUsed = it.hintsUsed + 1,
            hintCells = it.hintCells + (hintCell.row to hintCell.col)
        )}
    }

    // ── Factory ───────────────────────────────────────────────────────────────

    class Factory(
        private val application: Application,
        private val theme: String,
        private val difficulty: String,
        private val settingsRepo: com.adlam.wordsearch.data.SettingsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(cls: Class<T>): T =
            GameViewModel(application, theme, difficulty, settingsRepo) as T
    }
}

