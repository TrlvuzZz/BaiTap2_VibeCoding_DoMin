package com.tranlamvu.domin.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tranlamvu.domin.logic.MinesweeperEngine

@Composable
fun CustomModeDialog(
    initialRows: Int,
    initialCols: Int,
    initialMines: Int,
    onDismiss: () -> Unit,
    onConfirm: (rows: Int, cols: Int, mines: Int) -> Unit
) {
    var rowsText by remember { mutableStateOf(initialRows.toString()) }
    var colsText by remember { mutableStateOf(initialCols.toString()) }
    var minesText by remember { mutableStateOf(initialMines.toString()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val r = rowsText.trim().toIntOrNull()
    val c = colsText.trim().toIntOrNull()
    val previewTotal = if (r != null && c != null && r > 0 && c > 0) r * c else null
    val previewMaxMines = if (r != null && c != null && r > 0 && c > 0) {
        MinesweeperEngine.maxAllowedMines(r, c)
    } else null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Chế độ Tùy chỉnh",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Hàng: 9–30 | Cột: 9–30 | Tổng ô tối đa: 480 | Mìn: 1–35% tổng ô",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = rowsText,
                        onValueChange = {
                            rowsText = it
                            errorMessage = null
                        },
                        label = { Text("Số hàng (9-30)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = colsText,
                        onValueChange = {
                            colsText = it
                            errorMessage = null
                        },
                        label = { Text("Số cột (9-30)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = minesText,
                    onValueChange = {
                        minesText = it
                        errorMessage = null
                    },
                    label = { Text("Số mìn") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (previewTotal != null && previewMaxMines != null) {
                    Text(
                        text = "Tổng số ô: $previewTotal / 480 • Số mìn tối đa: $previewMaxMines",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (previewTotal > MinesweeperEngine.MAX_TOTAL_CELLS) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
                }

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }

                OutlinedButton(
                    onClick = {
                        val randomCfg = MinesweeperEngine.generateRandomConfig()
                        rowsText = randomCfg.rows.toString()
                        colsText = randomCfg.cols.toString()
                        minesText = randomCfg.mines.toString()
                        errorMessage = null
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Điền thông số Ngẫu nhiên")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val result = MinesweeperEngine.validateCustomConfig(
                        rowsText = rowsText,
                        colsText = colsText,
                        minesText = minesText
                    )
                    if (result.isValid) {
                        onConfirm(
                            rowsText.trim().toInt(),
                            colsText.trim().toInt(),
                            minesText.trim().toInt()
                        )
                    } else {
                        errorMessage = result.errorMessage
                    }
                }
            ) {
                Text("Bắt đầu")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}
