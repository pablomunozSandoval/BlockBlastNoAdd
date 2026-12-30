package com.example.blockblast.ui.game

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blockblast.audio.SoundEffects
import com.example.blockblast.model.GameSave
import com.example.blockblast.ui.theme.SkinId
import com.example.blockblast.ui.theme.LocalAppSkin
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import kotlinx.coroutines.withTimeoutOrNull


@Composable
internal fun PlayContent(
    game: GameState,
    save: GameSave,
    currentSkin: SkinId,
    onCycleSkin: () -> Unit,
    onDrop: () -> Unit
) {
    val skin = LocalAppSkin.current
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        ScoreHeader(game, save)
        Spacer(Modifier.height(16.dp))
        Board(game)
        Spacer(Modifier.height(20.dp))
        PieceTray(game, onDrop)
        Spacer(Modifier.height(12.dp))

        OutlinedButton(onClick = { SoundEffects.click(); game.restart() }) {
            Text("Reiniciar tablero")

        }
        OutlinedButton(
            onClick = { SoundEffects.click(); onCycleSkin() },
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = skin.trayBg,
                contentColor = skin.textPrimary
            )
        ) { Text("Skin: ${currentSkin.label}") }
    }
}

@Composable
private fun ScoreHeader(game: GameState, save: GameSave) {
    val skin = LocalAppSkin.current
    val next = dressChallenges.firstOrNull { it.itemId !in save.own }
    val progress = next?.let {
        (game.valueFor(it.metric, save).toFloat() / it.target.coerceAtLeast(1)).coerceIn(0f, 1f)
    } ?: 1f
    val done = dressChallenges.count { it.itemId in save.own }

    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Puntos: ${game.score}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = skin.textPrimary)
        Text(
            "Retos: $done/${dressChallenges.size}  •  Líneas: ${game.totalLines}",
            fontSize = 14.sp, color = skin.textMuted
        )
    }
    Spacer(Modifier.height(6.dp))
    LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
        color = skin.accent,
        trackColor = skin.trayBg
    )
    if (next != null) {
        Spacer(Modifier.height(4.dp))
        Text(
            "Siguiente: ${next.title}",
            fontSize = 12.sp, color = skin.textMuted, maxLines = 1,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun Board(game: GameState) {
    val skin = LocalAppSkin.current
    val preview = buildSet {
        val drag = game.drag
        val hover = drag?.hoverCell
        if (drag != null && hover != null) {
            drag.piece.matrix.forEachIndexed { y, row ->
                row.forEachIndexed { x, ch ->
                    if (ch == '1') add((hover.first + y) to (hover.second + x))
                }
            }
        }
    }
    Box(
        Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(16.dp))
            .background(skin.boardBg).padding(6.dp)
            .onGloballyPositioned { game.boardBounds = it.boundsInWindow() }
    ) {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            for (r in 0..7) {
                Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    for (c in 0..7) {
                        val color = game.grid[r][c]
                            ?: if ((r to c) in preview) {
                                game.drag?.piece?.color?.copy(alpha = 0.45f) ?: skin.cellEmpty
                            } else skin.trayBg
                        Box(
                            Modifier.weight(1f).fillMaxHeight()
                                .clip(RoundedCornerShape(5.dp)).background(color)
                        )
                    }
                }
            }
        }
    }
}




@Composable
private fun PieceTray(game: GameState, onDrop: () -> Unit) {
    val liftPx = with(LocalDensity.current) { 78.dp.toPx() }
    val currentOnDrop by rememberUpdatedState(onDrop)
    val skin = LocalAppSkin.current
    val haptic = LocalHapticFeedback.current

    Row(
        Modifier
            .fillMaxWidth()
            .height(110.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(skin.trayBg)
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        game.pieces.forEachIndexed { index, piece ->
            var origin by remember { mutableStateOf(Offset.Zero) }
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .onGloballyPositioned { origin = it.boundsInWindow().topLeft }
                    .pointerInput(piece, index, game.grid) {
                        if (piece == null) return@pointerInput

                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            var isDragging = false
                            var dragStartPos = down.position

                            // Si mantiene el dedo quieto 350ms, gira; si lo mueve antes, arrastra
                            val longPressTriggered = withTimeoutOrNull(350L) {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull() ?: break
                                    if (!change.pressed) break

                                    val distance = (change.position - down.position).getDistance()
                                    if (distance > viewConfiguration.touchSlop) {
                                        isDragging = true
                                        dragStartPos = change.position
                                        change.consume()
                                        break
                                    }
                                }
                            } == null

                            if (longPressTriggered && !isDragging) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                SoundEffects.click()
                                game.rotatePieceAt(index)
                                return@awaitEachGesture
                            }

                            if (isDragging) {
                                val startWindowPos = origin + dragStartPos
                                game.drag = DragState(
                                    index,
                                    piece,
                                    startWindowPos,
                                    game.cellFor(startWindowPos, piece, liftPx)
                                )

                                val completed = drag(down.id) { change ->
                                    change.consume()
                                    val pos = origin + change.position
                                    game.drag = game.drag?.copy(
                                        pointerWindowPos = pos,
                                        hoverCell = game.cellFor(pos, piece, liftPx)
                                    )
                                }

                                if (completed) {
                                    currentOnDrop()
                                } else {
                                    game.drag = null
                                }
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                if (piece != null && game.drag?.pieceIndex != index) {
                    PiecePreview(piece, 18.dp)
                }
            }
        }
    }
}