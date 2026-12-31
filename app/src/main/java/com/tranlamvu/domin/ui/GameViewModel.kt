package com.tranlamvu.domin.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tranlamvu.domin.audio.BackgroundMusicPlayer
import com.tranlamvu.domin.data.RecordRepository
import com.tranlamvu.domin.logic.MinesweeperEngine
import com.tranlamvu.domin.model.CellState
import com.tranlamvu.domin.model.Difficulty
import com.tranlamvu.domin.model.GameConfig
import com.tranlamvu.domin.model.GameStatus
import com.tranlamvu.domin.model.GameUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val recordRepository = RecordRepository(application.applicationContext)
    private val musicPlayer = BackgroundMusicPlayer()

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var explosionJob: Job? = null
    private var isAppInForeground: Boolean = true

    init {
        selectFixedDifficulty(Difficulty.EASY)
    }

    fun selectFixedDifficulty(difficulty: Difficulty) {
        if (difficulty == Difficulty.CUSTOM) return
        if (difficulty == Difficulty.RANDOM) {
            startRandomGame()
            return
        }
        val config = GameConfig(
            difficulty = difficulty,
            rows = difficulty.rows,
            cols = difficulty.cols,
            mines = difficulty.mines
        )
        startNewGame(config)
    }

    fun startCustomGame(rows: Int, cols: Int, mines: Int) {
        val config = GameConfig(
            difficulty = Difficulty.CUSTOM,
            rows = rows,
            cols = cols,
            mines = mines
        )
        startNewGame(config)
    }

    fun startRandomGame() {
        val randomConfig = MinesweeperEngine.generateRandomConfig()
        startNewGame(randomConfig)
    }

    fun restartGame() {
        val currentConfig = _uiState.value.config
        if (currentConfig.difficulty == Difficulty.RANDOM) {
            startRandomGame()
        } else {
            startNewGame(currentConfig)
        }
    }

    private fun startNewGame(config: GameConfig) {
        timerJob?.cancel()
        timerJob = null
        explosionJob?.cancel()
        explosionJob = null

        val bestTime = recordRepository.getBestTime(config.difficulty)

        _uiState.update { current ->
            current.copy(
                gameId = current.gameId + 1L,
                config = config,
                board = MinesweeperEngine.createEmptyBoard(config.rows, config.cols),
                status = GameStatus.IDLE,
                minesInitialized = false,
                isFlagMode = false,
                elapsedSeconds = 0,
                bestTimeSeconds = bestTime,
                isNewRecord = false
            )
        }
    }

    fun toggleFlagMode() {
        val current = _uiState.value
        if (current.isBoardLocked) return
        _uiState.update { it.copy(isFlagMode = !it.isFlagMode) }
    }

    fun onCellTap(row: Int, col: Int) {
        val state = _uiState.value
        if (state.isBoardLocked) return

        val cell = state.board.getOrNull(row)?.getOrNull(col) ?: return
        if (cell.isRevealed) return

        if (state.isFlagMode) {
            toggleCellFlag(row, col)
            return
        }

        if (cell.isFlagged) return

        var updatedBoard = state.board
        var minesInitialized = state.minesInitialized

        if (!minesInitialized) {
            updatedBoard = MinesweeperEngine.placeMinesExcluding(
                board = updatedBoard,
                totalMines = state.config.mines,
                safeRow = row,
                safeCol = col
            )
            minesInitialized = true
            startTimer(state.gameId)
        }

        val targetCell = updatedBoard[row][col]
        if (targetCell.isMine) {
            handleMineHit(
                gameId = state.gameId,
                board = updatedBoard,
                hitRow = row,
                hitCol = col
            )
            return
        }

        updatedBoard = MinesweeperEngine.revealSafeCells(updatedBoard, row, col)
        val won = MinesweeperEngine.isGameWon(updatedBoard)

        if (won) {
            timerJob?.cancel()
            timerJob = null
            val finalTime = _uiState.value.elapsedSeconds
            val isNewRecord = recordRepository.saveBestTimeIfBetter(
                state.config.difficulty,
                finalTime
            )
            val updatedBest = recordRepository.getBestTime(state.config.difficulty)

            _uiState.update {
                it.copy(
                    board = updatedBoard,
                    minesInitialized = minesInitialized,
                    status = GameStatus.WON,
                    bestTimeSeconds = updatedBest,
                    isNewRecord = isNewRecord
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    board = updatedBoard,
                    minesInitialized = minesInitialized,
                    status = GameStatus.PLAYING
                )
            }
        }
    }

    fun onCellLongPress(row: Int, col: Int) {
        val state = _uiState.value
        if (state.isBoardLocked) return
        toggleCellFlag(row, col)
    }

    private fun toggleCellFlag(row: Int, col: Int) {
        _uiState.update { current ->
            if (current.isBoardLocked) return@update current
            val updatedBoard = MinesweeperEngine.toggleFlag(current.board, row, col)
            current.copy(board = updatedBoard)
        }
    }

    private fun startTimer(expectedGameId: Long) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _uiState.value
                if (current.gameId != expectedGameId ||
                    (current.status != GameStatus.PLAYING && current.status != GameStatus.IDLE)
                ) {
                    break
                }
                _uiState.update { state ->
                    if (state.gameId == expectedGameId && !state.isBoardLocked) {
                        state.copy(elapsedSeconds = state.elapsedSeconds + 1)
                    } else {
                        state
                    }
                }
            }
        }
    }

    private fun handleMineHit(
        gameId: Long,
        board: List<List<CellState>>,
        hitRow: Int,
        hitCol: Int
    ) {
        timerJob?.cancel()
        timerJob = null

        val firstExplodedBoard = MinesweeperEngine.triggerFirstMineExplosion(board, hitRow, hitCol)

        _uiState.update {
            it.copy(
                board = firstExplodedBoard,
                minesInitialized = true,
                status = GameStatus.EXPLODING
            )
        }

        explosionJob?.cancel()
        explosionJob = viewModelScope.launch {
            delay(2000L)
            if (_uiState.value.gameId != gameId) return@launch

            _uiState.update { current ->
                if (current.gameId != gameId) return@update current
                current.copy(
                    board = MinesweeperEngine.triggerRemainingMinesAndWrongFlags(current.board)
                )
            }

            delay(750L)
            if (_uiState.value.gameId != gameId) return@launch

            _uiState.update { current ->
                if (current.gameId != gameId) return@update current
                current.copy(
                    board = MinesweeperEngine.finishAllExplosions(current.board),
                    status = GameStatus.LOST
                )
            }
        }
    }

    fun toggleMusic() {
        val nextEnabled = !_uiState.value.isMusicEnabled
        _uiState.update { it.copy(isMusicEnabled = nextEnabled) }
        if (nextEnabled && isAppInForeground) {
            musicPlayer.start()
        } else {
            musicPlayer.stop()
        }
    }

    fun toggleTheme() {
        _uiState.update { it.copy(isDarkTheme = !it.isDarkTheme) }
    }

    fun setSystemThemeDefault(isDark: Boolean) {
        _uiState.update { it.copy(isDarkTheme = isDark) }
    }

    fun onAppForeground() {
        isAppInForeground = true
        if (_uiState.value.isMusicEnabled) {
            musicPlayer.start()
        }
    }

    fun onAppBackground() {
        isAppInForeground = false
        musicPlayer.stop()
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        explosionJob?.cancel()
        musicPlayer.release()
    }
}
