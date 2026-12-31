package com.tranlamvu.domin.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tranlamvu.domin.model.Difficulty
import com.tranlamvu.domin.model.GameStatus
import com.tranlamvu.domin.model.GameUiState
import com.tranlamvu.domin.ui.components.CellItem
import com.tranlamvu.domin.ui.components.CustomModeDialog
import com.tranlamvu.domin.ui.components.ResultBanner

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MinesweeperScreen(viewModel: GameViewModel) {
    val state by viewModel.uiState.collectAsState()
    var showCustomDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Dò Mìn",
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${state.config.difficulty.label} • ${state.config.rows}x${state.config.cols} (${state.config.mines} mìn)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::toggleMusic) {
                        Icon(
                            imageVector = if (state.isMusicEnabled) {
                                Icons.Rounded.MusicNote
                            } else {
                                Icons.Rounded.MusicOff
                            },
                            contentDescription = if (state.isMusicEnabled) {
                                "Tắt nhạc nền"
                            } else {
                                "Bật nhạc nền"
                            }
                        )
                    }
                    IconButton(onClick = viewModel::toggleTheme) {
                        Icon(
                            imageVector = if (state.isDarkTheme) {
                                Icons.Rounded.LightMode
                            } else {
                                Icons.Rounded.DarkMode
                            },
                            contentDescription = "Chuyển chế độ Sáng/Tối"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            DifficultySelectorRow(
                currentDifficulty = state.config.difficulty,
                onSelectFixed = { difficulty ->
                    if (difficulty == Difficulty.CUSTOM) {
                        showCustomDialog = true
                    } else {
                        viewModel.selectFixedDifficulty(difficulty)
                    }
                }
            )

            StatusInfoBar(state = state)

            ActionControlsBar(
                isFlagMode = state.isFlagMode,
                isBoardLocked = state.isBoardLocked,
                status = state.status,
                onToggleFlagMode = viewModel::toggleFlagMode,
                onRestart = viewModel::restartGame
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val hScroll = rememberScrollState()
                val vScroll = rememberScrollState()

                Box(
                    modifier = Modifier
                        .horizontalScroll(hScroll)
                        .verticalScroll(vScroll)
                        .padding(10.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .padding(6.dp)
                    ) {
                        state.board.forEach { rowCells ->
                            Row {
                                rowCells.forEach { cell ->
                                    CellItem(
                                        cell = cell,
                                        cellSize = 36.dp,
                                        isBoardLocked = state.isBoardLocked,
                                        isDarkTheme = state.isDarkTheme,
                                        onTap = { viewModel.onCellTap(cell.row, cell.col) },
                                        onLongPress = { viewModel.onCellLongPress(cell.row, cell.col) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            ResultBanner(
                status = state.status,
                elapsedSeconds = state.elapsedSeconds,
                isNewRecord = state.isNewRecord,
                onRestart = viewModel::restartGame
            )
        }
    }

    if (showCustomDialog) {
        CustomModeDialog(
            initialRows = state.config.rows,
            initialCols = state.config.cols,
            initialMines = state.config.mines,
            onDismiss = { showCustomDialog = false },
            onConfirm = { rows, cols, mines ->
                showCustomDialog = false
                viewModel.startCustomGame(rows, cols, mines)
            }
        )
    }
}

@Composable
private fun DifficultySelectorRow(
    currentDifficulty: Difficulty,
    onSelectFixed: (Difficulty) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(Difficulty.entries) { difficulty ->
            FilterChip(
                selected = currentDifficulty == difficulty,
                onClick = { onSelectFixed(difficulty) },
                leadingIcon = {
                    when (difficulty) {
                        Difficulty.CUSTOM -> Icon(
                            Icons.Rounded.Tune,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Difficulty.RANDOM -> Icon(
                            Icons.Rounded.Casino,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        else -> Unit
                    }
                },
                label = { Text(difficulty.label, fontWeight = FontWeight.SemiBold) }
            )
        }
    }
}

@Composable
private fun StatusInfoBar(state: GameUiState) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Flag,
                    contentDescription = "Mìn còn lại",
                    tint = Color(0xFFE53935),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Mìn: ${state.remainingMines}",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleSmall
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Timer,
                    contentDescription = "Thời gian",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${state.elapsedSeconds}s",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleSmall
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = "Kỷ lục",
                    tint = Color(0xFFF59E0B),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                val bestLabel = if (state.config.difficulty.savesRecord) {
                    state.bestTimeSeconds?.let { "${it}s" } ?: "--"
                } else {
                    "Không lưu"
                }
                Text(
                    text = bestLabel,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ActionControlsBar(
    isFlagMode: Boolean,
    isBoardLocked: Boolean,
    status: GameStatus,
    onToggleFlagMode: () -> Unit,
    onRestart: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val flagButtonColors = if (isFlagMode) {
            ButtonDefaults.buttonColors(
                containerColor = Color(0xFFE65100),
                contentColor = Color.White
            )
        } else {
            ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        }

        Button(
            onClick = onToggleFlagMode,
            enabled = !isBoardLocked,
            colors = flagButtonColors,
            modifier = Modifier
                .weight(1f)
                .height(44.dp),
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Flag,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isFlagMode) "Cắm cờ: BẬT" else "Cắm cờ: TẮT",
                fontWeight = FontWeight.Bold
            )
        }

        OutlinedButton(
            onClick = onRestart,
            modifier = Modifier
                .weight(1f)
                .height(44.dp),
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (status == GameStatus.EXPLODING) "Dừng & Chơi lại" else "Chơi lại",
                fontWeight = FontWeight.Bold
            )
        }
    }
}
