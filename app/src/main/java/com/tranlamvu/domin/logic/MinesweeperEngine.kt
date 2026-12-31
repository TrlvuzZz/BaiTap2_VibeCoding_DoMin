package com.tranlamvu.domin.logic

import com.tranlamvu.domin.model.CellState
import com.tranlamvu.domin.model.CustomConfigValidation
import com.tranlamvu.domin.model.Difficulty
import com.tranlamvu.domin.model.ExplosionState
import com.tranlamvu.domin.model.GameConfig
import kotlin.math.floor
import kotlin.random.Random

object MinesweeperEngine {

    const val MIN_DIMENSION = 9
    const val MAX_DIMENSION = 30
    const val MAX_TOTAL_CELLS = 480
    const val MAX_MINE_RATIO = 0.35

    private val neighborOffsets = listOf(
        -1 to -1, -1 to 0, -1 to 1,
        0 to -1,           0 to 1,
        1 to -1,  1 to 0,  1 to 1
    )

    fun createEmptyBoard(rows: Int, cols: Int): List<List<CellState>> {
        return List(rows) { r ->
            List(cols) { c ->
                CellState(row = r, col = c)
            }
        }
    }

    fun maxAllowedMines(rows: Int, cols: Int): Int {
        return floor(rows * cols * MAX_MINE_RATIO).toInt().coerceAtLeast(1)
    }

    fun validateCustomConfig(
        rowsText: String,
        colsText: String,
        minesText: String
    ): CustomConfigValidation {
        val rows = rowsText.trim().toIntOrNull()
            ?: return CustomConfigValidation(false, "Số hàng phải là số nguyên hợp lệ.")
        val cols = colsText.trim().toIntOrNull()
            ?: return CustomConfigValidation(false, "Số cột phải là số nguyên hợp lệ.")
        val mines = minesText.trim().toIntOrNull()
            ?: return CustomConfigValidation(false, "Số mìn phải là số nguyên hợp lệ.")

        if (rows !in MIN_DIMENSION..MAX_DIMENSION) {
            return CustomConfigValidation(
                false,
                "Số hàng phải nằm trong khoảng $MIN_DIMENSION đến $MAX_DIMENSION."
            )
        }
        if (cols !in MIN_DIMENSION..MAX_DIMENSION) {
            return CustomConfigValidation(
                false,
                "Số cột phải nằm trong khoảng $MIN_DIMENSION đến $MAX_DIMENSION."
            )
        }

        val totalCells = rows * cols
        if (totalCells > MAX_TOTAL_CELLS) {
            return CustomConfigValidation(
                isValid = false,
                errorMessage = "Tổng số ô ($totalCells) không được vượt quá $MAX_TOTAL_CELLS.",
                totalCells = totalCells,
                maxMines = maxAllowedMines(rows, cols)
            )
        }

        val maxMines = maxAllowedMines(rows, cols)
        if (mines < 1 || mines > maxMines) {
            return CustomConfigValidation(
                isValid = false,
                errorMessage = "Số mìn phải từ 1 đến $maxMines (tối đa 35% tổng số ô).",
                totalCells = totalCells,
                maxMines = maxMines
            )
        }

        return CustomConfigValidation(
            isValid = true,
            totalCells = totalCells,
            maxMines = maxMines
        )
    }

    fun generateRandomConfig(random: Random = Random.Default): GameConfig {
        val rows = random.nextInt(MIN_DIMENSION, MAX_DIMENSION + 1)
        val maxColsAllowed = (MAX_TOTAL_CELLS / rows).coerceIn(MIN_DIMENSION, MAX_DIMENSION)
        val cols = random.nextInt(MIN_DIMENSION, maxColsAllowed + 1)
        val maxMines = maxAllowedMines(rows, cols)
        val minMines = (rows * cols * 0.10).toInt().coerceIn(1, maxMines)
        val mines = random.nextInt(minMines, maxMines + 1)

        return GameConfig(
            difficulty = Difficulty.RANDOM,
            rows = rows,
            cols = cols,
            mines = mines
        )
    }

    fun placeMinesExcluding(
        board: List<List<CellState>>,
        totalMines: Int,
        safeRow: Int,
        safeCol: Int,
        random: Random = Random.Default
    ): List<List<CellState>> {
        val rows = board.size
        val cols = board.firstOrNull()?.size ?: 0
        val candidates = mutableListOf<Pair<Int, Int>>()

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (r != safeRow || c != safeCol) {
                    candidates.add(r to c)
                }
            }
        }

        candidates.shuffle(random)
        val minePositions = candidates.take(totalMines.coerceAtMost(candidates.size)).toSet()

        val mutable = board.map { row ->
            row.map { cell ->
                cell.copy(isMine = (cell.row to cell.col) in minePositions)
            }.toMutableList()
        }.toMutableList()

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (!mutable[r][c].isMine) {
                    var count = 0
                    for ((dr, dc) in neighborOffsets) {
                        val nr = r + dr
                        val nc = c + dc
                        if (nr in 0 until rows && nc in 0 until cols && mutable[nr][nc].isMine) {
                            count++
                        }
                    }
                    mutable[r][c] = mutable[r][c].copy(adjacentMines = count)
                }
            }
        }

        return mutable.map { it.toList() }
    }

    fun revealSafeCells(
        board: List<List<CellState>>,
        startRow: Int,
        startCol: Int
    ): List<List<CellState>> {
        val rows = board.size
        val cols = board.firstOrNull()?.size ?: 0
        if (startRow !in 0 until rows || startCol !in 0 until cols) return board

        val startCell = board[startRow][startCol]
        if (startCell.isRevealed || startCell.isFlagged || startCell.isMine) return board

        val mutable = board.map { it.toMutableList() }.toMutableList()
        val queue = ArrayDeque<Pair<Int, Int>>()
        val visited = HashSet<Pair<Int, Int>>()

        queue.add(startRow to startCol)
        visited.add(startRow to startCol)

        while (queue.isNotEmpty()) {
            val (r, c) = queue.removeFirst()
            val cell = mutable[r][c]
            if (cell.isFlagged || cell.isMine) continue

            mutable[r][c] = cell.copy(isRevealed = true)

            if (cell.adjacentMines == 0) {
                for ((dr, dc) in neighborOffsets) {
                    val nr = r + dr
                    val nc = c + dc
                    val key = nr to nc
                    if (nr in 0 until rows &&
                        nc in 0 until cols &&
                        key !in visited
                    ) {
                        val neighbor = mutable[nr][nc]
                        if (!neighbor.isRevealed && !neighbor.isFlagged && !neighbor.isMine) {
                            visited.add(key)
                            queue.add(key)
                        }
                    }
                }
            }
        }

        return mutable.map { it.toList() }
    }

    fun toggleFlag(
        board: List<List<CellState>>,
        row: Int,
        col: Int
    ): List<List<CellState>> {
        val target = board.getOrNull(row)?.getOrNull(col) ?: return board
        if (target.isRevealed) return board

        return board.mapIndexed { r, rowList ->
            if (r != row) rowList
            else rowList.mapIndexed { c, cell ->
                if (c != col) cell else cell.copy(isFlagged = !cell.isFlagged)
            }
        }
    }

    fun isGameWon(board: List<List<CellState>>): Boolean {
        for (row in board) {
            for (cell in row) {
                if (!cell.isMine && !cell.isRevealed) {
                    return false
                }
            }
        }
        return true
    }

    fun triggerFirstMineExplosion(
        board: List<List<CellState>>,
        row: Int,
        col: Int
    ): List<List<CellState>> {
        return board.mapIndexed { r, rowList ->
            rowList.mapIndexed { c, cell ->
                if (r == row && c == col) {
                    cell.copy(
                        isRevealed = true,
                        isTriggeredMine = true,
                        explosionState = ExplosionState.EXPLODING
                    )
                } else {
                    cell
                }
            }
        }
    }

    fun triggerRemainingMinesAndWrongFlags(
        board: List<List<CellState>>
    ): List<List<CellState>> {
        return board.map { rowList ->
            rowList.map { cell ->
                when {
                    cell.isTriggeredMine -> cell.copy(explosionState = ExplosionState.EXPLODED)
                    cell.isMine && !cell.isFlagged -> cell.copy(
                        isRevealed = true,
                        explosionState = ExplosionState.EXPLODING
                    )
                    !cell.isMine && cell.isFlagged -> cell.copy(
                        isWrongFlag = true
                    )
                    else -> cell
                }
            }
        }
    }

    fun finishAllExplosions(
        board: List<List<CellState>>
    ): List<List<CellState>> {
        return board.map { rowList ->
            rowList.map { cell ->
                if (cell.explosionState == ExplosionState.EXPLODING) {
                    cell.copy(explosionState = ExplosionState.EXPLODED)
                } else {
                    cell
                }
            }
        }
    }
}
