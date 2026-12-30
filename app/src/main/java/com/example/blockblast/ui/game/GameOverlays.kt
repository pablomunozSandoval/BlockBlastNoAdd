package com.example.blockblast.ui.game

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.blockblast.audio.SoundEffects
import com.example.blockblast.model.Piece
import com.example.blockblast.ui.theme.LocalAppSkin
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
internal fun PiecePreview(piece: Piece, cellSize: Dp) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        piece.matrix.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                row.forEach { ch ->
                    Box(
                        Modifier.size(cellSize).clip(RoundedCornerShape(4.dp))
                            .background(if (ch == '1') piece.color else Color.Transparent)
                    )
                }
            }
        }
    }
}

/** Pieza flotante sobre el dedo mientras se arrastra. */
@Composable
internal fun DragGhost(game: GameState, rootOrigin: Offset) {
    val drag = game.drag ?: return
    val cellPx = with(LocalDensity.current) { 28.dp.toPx() }
    val liftPx = with(LocalDensity.current) { 96.dp.toPx() }
    val rows = drag.piece.matrix.size
    val cols = drag.piece.matrix.maxOfOrNull { it.length } ?: 1
    val x = (drag.pointerWindowPos.x - rootOrigin.x - cols * cellPx / 2f).roundToInt()
    val y = (drag.pointerWindowPos.y - rootOrigin.y - rows * cellPx - liftPx).roundToInt()

    Box(Modifier.zIndex(10f).offset { IntOffset(x, y) }) {
        PiecePreview(drag.piece, 28.dp)
    }
}

@Composable
internal fun BoxScope.ComboBanner(game: GameState) {
    val skin = LocalAppSkin.current
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(game.comboEventId) {
        visible = game.comboStreak > 1
        delay(950L)
        visible = false
    }

    AnimatedVisibility(
        visible = visible,
        modifier = Modifier.align(Alignment.Center).zIndex(30f),
        enter = fadeIn(tween(120)) + scaleIn(initialScale = 0.85f),
        exit = fadeOut(tween(220)) + scaleOut(targetScale = 1.08f)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = skin.surface.copy(alpha = 0.95f),
            shadowElevation = 8.dp,
            modifier = Modifier.border(2.dp, skin.accent, RoundedCornerShape(20.dp))
        ) {
            Text(
                game.bannerText,
                fontSize = 18.sp,
                color = skin.textMuted,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp)
            )
        }
    }
}

@Composable
internal fun GameDialogs(game: GameState, onGoToCloset: () -> Unit) {
    val skin = LocalAppSkin.current
    val reward = game.unlocked.firstOrNull()

    if (reward != null) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = skin.surface,
            titleContentColor = skin.textPrimary,
            textContentColor = skin.textMuted,
            title = { Text("¡Reto completado!") },
            text = { Text("Desbloqueaste una nueva prenda: ${reward.label}") },
            confirmButton = {
                Button(
                    onClick = { SoundEffects.click(); game.unlocked = game.unlocked.drop(1) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = skin.accent,
                        contentColor = skin.surface
                    )
                ) {
                    Text("Seguir jugando")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        SoundEffects.click()
                        game.unlocked = emptyList()
                        onGoToCloset()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = skin.textPrimary
                    )
                ) {
                    Text("Ir al vestidor")
                }
            }
        )
    }

    if (game.gameOver) {
        val combo = String.format(java.util.Locale.US, "%.1f", multiplicadorDe(game.maxCombo))
        AlertDialog(
            onDismissRequest = {},
            containerColor = skin.surface,
            titleContentColor = skin.textPrimary,
            textContentColor = skin.textMuted,
            title = { Text("Sin movimientos") },
            text = { Text("Llegaste a ${game.score} puntos  •  Líneas: ${game.totalLines}  •  Combo máx: x$combo") },
            confirmButton = {
                Button(
                    onClick = { SoundEffects.click(); game.restart() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = skin.accent,
                        contentColor = skin.surface
                    )
                ) {
                    Text("Reintentar")
                }
            }
        )
    }
}