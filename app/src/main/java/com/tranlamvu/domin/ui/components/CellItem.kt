package com.tranlamvu.domin.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tranlamvu.domin.model.CellState
import com.tranlamvu.domin.model.ExplosionState
import com.tranlamvu.domin.ui.theme.numberColor
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CellItem(
    cell: CellState,
    cellSize: Dp,
    isBoardLocked: Boolean,
    isDarkTheme: Boolean,
    onTap: () -> Unit,
    onLongPress: () -> Unit
) {
    val flagProgress = remember(cell.row, cell.col) { Animatable(0f) }
    LaunchedEffect(cell.isFlagged) {
        if (cell.isFlagged) {
            flagProgress.snapTo(0f)
            flagProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        } else {
            flagProgress.snapTo(0f)
        }
    }

    val explosionProgress = remember(cell.row, cell.col) { Animatable(0f) }
    LaunchedEffect(cell.explosionState) {
        when (cell.explosionState) {
            ExplosionState.EXPLODING -> {
                explosionProgress.snapTo(0f)
                explosionProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 650)
                )
            }
            ExplosionState.EXPLODED -> explosionProgress.snapTo(1f)
            ExplosionState.NONE -> explosionProgress.snapTo(0f)
        }
    }

    val unrevealedBg = if (isDarkTheme) Color(0xFF333D4B) else Color(0xFFCBD5E1)
    val unrevealedHighlight = if (isDarkTheme) Color(0xFF475569) else Color(0xFFE2E8F0)
    val revealedBg = if (isDarkTheme) Color(0xFF1E242C) else Color(0xFFF8FAFC)
    val mineBg = when {
        cell.isTriggeredMine -> Color(0xFFD32F2F)
        cell.explosionState != ExplosionState.NONE -> Color(0xFFE53935).copy(alpha = 0.85f)
        else -> revealedBg
    }
    val wrongFlagBg = if (isDarkTheme) Color(0xFF5D2121) else Color(0xFFFFCDD2)

    val bgColor = when {
        cell.isWrongFlag -> wrongFlagBg
        cell.isRevealed && cell.isMine -> mineBg
        cell.isRevealed -> revealedBg
        else -> unrevealedBg
    }

    val borderColor = if (isDarkTheme) Color(0xFF14181F) else Color(0xFF94A3B8)

    Box(
        modifier = Modifier
            .size(cellSize)
            .padding(1.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(bgColor)
            .border(width = 0.8.dp, color = borderColor, shape = RoundedCornerShape(5.dp))
            .combinedClickable(
                enabled = !isBoardLocked && !cell.isRevealed,
                onClick = onTap,
                onLongClick = onLongPress
            ),
        contentAlignment = Alignment.Center
    ) {
        if (!cell.isRevealed) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(1.dp)
                    .border(
                        width = 1.dp,
                        color = unrevealedHighlight.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(4.dp)
                    )
            )
        }

        when {
            cell.isRevealed && cell.isMine -> {
                MineWithExplosionCanvas(
                    explosionState = cell.explosionState,
                    progress = explosionProgress.value
                )
            }

            cell.isRevealed && cell.adjacentMines > 0 -> {
                Text(
                    text = cell.adjacentMines.toString(),
                    color = numberColor(cell.adjacentMines, isDarkTheme),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            cell.isFlagged -> {
                RedFlagCanvas(
                    pinProgress = flagProgress.value,
                    isWrongFlag = cell.isWrongFlag,
                    poleColor = if (isDarkTheme) Color(0xFFE2E8F0) else Color(0xFF1E293B)
                )
            }
        }
    }
}

@Composable
private fun RedFlagCanvas(
    pinProgress: Float,
    isWrongFlag: Boolean,
    poleColor: Color
) {
    Canvas(modifier = Modifier.fillMaxSize().padding(5.dp)) {
        val w = size.width
        val h = size.height
        val dropOffset = (1f - pinProgress) * (-h * 0.45f)
        val scaleFactor = 0.65f + 0.35f * pinProgress

        translate(top = dropOffset) {
            scale(scale = scaleFactor, pivot = Offset(w * 0.5f, h * 0.85f)) {
                drawLine(
                    color = poleColor,
                    start = Offset(w * 0.25f, h * 0.88f),
                    end = Offset(w * 0.68f, h * 0.88f),
                    strokeWidth = w * 0.10f,
                    cap = StrokeCap.Round
                )

                drawLine(
                    color = poleColor,
                    start = Offset(w * 0.42f, h * 0.86f),
                    end = Offset(w * 0.42f, h * 0.14f),
                    strokeWidth = w * 0.09f,
                    cap = StrokeCap.Round
                )

                val flagPath = Path().apply {
                    moveTo(w * 0.42f, h * 0.15f)
                    lineTo(w * 0.88f, h * 0.34f)
                    lineTo(w * 0.42f, h * 0.55f)
                    close()
                }
                drawPath(path = flagPath, color = Color(0xFFE53935))
            }
        }

        if (isWrongFlag) {
            drawLine(
                color = Color(0xFFB71C1C),
                start = Offset(w * 0.12f, h * 0.12f),
                end = Offset(w * 0.88f, h * 0.88f),
                strokeWidth = w * 0.13f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFB71C1C),
                start = Offset(w * 0.88f, h * 0.12f),
                end = Offset(w * 0.12f, h * 0.88f),
                strokeWidth = w * 0.13f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun MineWithExplosionCanvas(
    explosionState: ExplosionState,
    progress: Float
) {
    Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension * 0.28f

        drawMineSymbol(center = center, radius = radius)

        if (explosionState == ExplosionState.EXPLODING) {
            val ringRadius = size.minDimension * (0.20f + 0.55f * progress)
            val alpha = (1f - progress).coerceIn(0f, 1f)

            drawCircle(
                color = Color(0xFFFFEA00).copy(alpha = alpha * 0.7f),
                radius = ringRadius * 0.75f,
                center = center
            )

            drawCircle(
                color = Color(0xFFFF6D00).copy(alpha = alpha),
                radius = ringRadius,
                center = center
            )

            for (i in 0 until 8) {
                val angle = (i * 45.0) * (Math.PI / 180.0)
                val startDist = radius * 0.6f
                val endDist = size.minDimension * (0.25f + 0.48f * progress)
                drawLine(
                    color = Color(0xFFFFF176).copy(alpha = alpha),
                    start = Offset(
                        x = center.x + (cos(angle) * startDist).toFloat(),
                        y = center.y + (sin(angle) * startDist).toFloat()
                    ),
                    end = Offset(
                        x = center.x + (cos(angle) * endDist).toFloat(),
                        y = center.y + (sin(angle) * endDist).toFloat()
                    ),
                    strokeWidth = size.minDimension * 0.08f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

private fun DrawScope.drawMineSymbol(center: Offset, radius: Float) {
    val bodyColor = Color(0xFF1A1A1A)
    for (i in 0 until 8) {
        val angle = (i * 45.0) * (Math.PI / 180.0)
        val spikeLen = radius * 1.45f
        drawLine(
            color = bodyColor,
            start = center,
            end = Offset(
                x = center.x + (cos(angle) * spikeLen).toFloat(),
                y = center.y + (sin(angle) * spikeLen).toFloat()
            ),
            strokeWidth = radius * 0.28f,
            cap = StrokeCap.Round
        )
    }
    drawCircle(color = bodyColor, radius = radius, center = center)
    drawCircle(
        color = Color.White.copy(alpha = 0.7f),
        radius = radius * 0.26f,
        center = Offset(center.x - radius * 0.3f, center.y - radius * 0.3f)
    )
}
