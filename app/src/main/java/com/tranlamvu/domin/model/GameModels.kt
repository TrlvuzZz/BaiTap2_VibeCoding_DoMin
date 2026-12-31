package com.tranlamvu.domin.model

enum class Difficulty(
    val label: String,
    val rows: Int,
    val cols: Int,
    val mines: Int,
    val savesRecord: Boolean
) {
    EASY("Dễ", 9, 9, 10, true),
    MEDIUM("Trung bình", 12, 12, 24, true),
    HARD("Khó", 16, 16, 40, true),
    CUSTOM("Tùy chỉnh", 12, 16, 30, false),
    RANDOM("Ngẫu nhiên", 12, 12, 20, false)
}

data class GameConfig(
    val difficulty: Difficulty,
    val rows: Int,
    val cols: Int,
    val mines: Int
)

enum class ExplosionState {
    NONE,
    EXPLODING,
    EXPLODED
}

data class CellState(
    val row: Int,
    val col: Int,
    val isMine: Boolean = false,
    val isRevealed: Boolean = false,
    val isFlagged: Boolean = false,
    val adjacentMines: Int = 0,
    val explosionState: ExplosionState = ExplosionState.NONE,
    val isTriggeredMine: Boolean = false,
    val isWrongFlag: Boolean = false
)

enum class GameStatus {
    IDLE,
    PLAYING,
    EXPLODING,
    WON,
    LOST
}

data class CustomConfigValidation(
    val isValid: Boolean,
    val errorMessage: String? = null,
    val totalCells: Int = 0,
    val maxMines: Int = 0
)

data class GameUiState(
    val gameId: Long = 0L,
    val config: GameConfig = GameConfig(
        difficulty = Difficulty.EASY,
        rows = Difficulty.EASY.rows,
        cols = Difficulty.EASY.cols,
        mines = Difficulty.EASY.mines
    ),
    val board: List<List<CellState>> = emptyList(),
    val status: GameStatus = GameStatus.IDLE,
    val minesInitialized: Boolean = false,
    val isFlagMode: Boolean = false,
    val elapsedSeconds: Int = 0,
    val bestTimeSeconds: Int? = null,
    val isNewRecord: Boolean = false,
    val isMusicEnabled: Boolean = true,
    val isDarkTheme: Boolean = false
) {
    val flaggedCount: Int
        get() = board.sumOf { row -> row.count { it.isFlagged } }

    val remainingMines: Int
        get() = config.mines - flaggedCount

    val isBoardLocked: Boolean
        get() = status == GameStatus.EXPLODING ||
            status == GameStatus.WON ||
            status == GameStatus.LOST
}
