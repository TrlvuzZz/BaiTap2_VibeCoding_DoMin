package com.tranlamvu.domin.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SentimentDissatisfied
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tranlamvu.domin.model.GameStatus

@Composable
fun ResultBanner(
    status: GameStatus,
    elapsedSeconds: Int,
    isNewRecord: Boolean,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visible = status == GameStatus.WON || status == GameStatus.LOST
    val isWin = status == GameStatus.WON

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(initialOffsetY = { it }),
        exit = slideOutVertically(targetOffsetY = { it }),
        modifier = modifier
    ) {
        val containerColor = if (isWin) Color(0xFF1B5E20) else Color(0xFFB71C1C)
        val accentColor = if (isWin) Color(0xFFFFD54F) else Color(0xFFFFCDD2)

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = containerColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (isWin) {
                            Icons.Rounded.EmojiEvents
                        } else {
                            Icons.Rounded.SentimentDissatisfied
                        },
                        contentDescription = if (isWin) "Chiến thắng" else "Thua cuộc",
                        tint = accentColor,
                        modifier = Modifier.size(40.dp)
                    )

                    Column {
                        Text(
                            text = if (isWin) "WIN" else "LOSS",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        val recordSuffix = if (isWin && isNewRecord) " • Kỷ lục mới!" else ""
                        Text(
                            text = "Thời gian chơi: ${elapsedSeconds}s$recordSuffix",
                            color = Color.White.copy(alpha = 0.92f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                Button(
                    onClick = onRestart,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = containerColor
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = " Chơi lại",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
