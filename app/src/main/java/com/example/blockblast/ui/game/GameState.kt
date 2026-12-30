package com.example.blockblast.ui.game

import androidx.compose.runtime.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.example.blockblast.audio.SoundEffects
import com.example.blockblast.engine.BoardEngine
import com.example.blockblast.model.ClothingItem
import com.example.blockblast.model.GameCatalog
import com.example.blockblast.model.GameSave
import com.example.blockblast.model.Piece
import kotlin.math.floor
import kotlin.math.roundToInt
import com.example.blockblast.audio.BackgroundMusic

internal enum class ChallengeMetric { SCORE, LINES_CLEARED, MAX_COMBO, WINS_OR_ROUNDS }

internal data class DressChallenge(
    val itemId: String, val title: String, val target: Int, val metric: ChallengeMetric
)

// PUNTOS: cambia aquí
private const val PUNTOS_POR_CUADRO = 10  // por cada cuadro colocado
private const val PUNTOS_POR_LINEA = 100  // por cada línea borrada
private const val BONO_RACHA = 0.5f       // cuánto sube el multiplicador en cada racha

// RETOS: uno por cada prenda del catálogo, cada tres sube la dificultad.
// Todos se cumplen dentro de una misma partida.
internal val dressChallenges: List<DressChallenge> =
    GameCatalog.items.filter { it.id !in GameCatalog.freeItems }.mapIndexed { i, item ->
        val nivel = i / 3
        when (i % 3) {
            0 -> (300 + nivel * 250).let {
                DressChallenge(item.id, "Suma $it puntos", it, ChallengeMetric.SCORE)
            }
            1 -> (3 + nivel * 2).let {
                DressChallenge(item.id, "Borra $it líneas", it, ChallengeMetric.LINES_CLEARED)
            }
            else -> (2 + nivel / 2).let {
                DressChallenge(item.id, "Consigue una racha de $it", it, ChallengeMetric.MAX_COMBO)
            }
        }
    }

// x1 con 1 línea, x2 con 2, x2.5 con 3, x3 con 4...
internal fun multiplicadorDe(racha: Int): Float =
    if (racha <= 1) 1f else 1f + BONO_RACHA * racha

internal data class DragState(
    val pieceIndex: Int,
    val piece: Piece,
    val pointerWindowPos: Offset,
    val hoverCell: Pair<Int, Int>? = null
)

/** Todo el estado y las reglas de la partida. No dibuja nada. */
internal class GameState {
    var grid by mutableStateOf(BoardEngine.emptyGrid())
    var pieces by mutableStateOf(BoardEngine.dealPieces(grid))
    var score by mutableIntStateOf(0)
    var totalLines by mutableIntStateOf(0)
    var comboStreak by mutableIntStateOf(0)
    var maxCombo by mutableIntStateOf(1)
    var comboEventId by mutableIntStateOf(0)
    var bannerText by mutableStateOf("")
    var unlocked by mutableStateOf<List<ClothingItem>>(emptyList())
    var drag by mutableStateOf<DragState?>(null)
    var boardBounds by mutableStateOf<Rect?>(null)
    var gameOver by mutableStateOf(false)

    fun restart() {
        grid = BoardEngine.emptyGrid()
        pieces = BoardEngine.dealPieces(grid)
        score = 0
        totalLines = 0
        comboStreak = 0
        maxCombo = 1
        comboEventId = 0
        unlocked = emptyList()
        drag = null
        gameOver = false
        BackgroundMusic.playRandomTrack()
    }

    fun valueFor(metric: ChallengeMetric, save: GameSave): Int = when (metric) {
        ChallengeMetric.SCORE -> score
        ChallengeMetric.LINES_CLEARED -> totalLines
        ChallengeMetric.MAX_COMBO -> maxCombo
        ChallengeMetric.WINS_OR_ROUNDS -> save.wins
    }

    fun rotatePieceAt(index: Int) {
        val current = pieces.getOrNull(index) ?: return
        val rotatedMatrix = BoardEngine.rotateRight(current.matrix)
        pieces = pieces.toMutableList().apply {
            this[index] = current.copy(matrix = rotatedMatrix)
        }
        // Recalcula gameOver por si al girar la pieza ahora sí cabe en el tablero
        gameOver = pieces.none { it != null && anyRotationFits(grid, it.matrix) }
    }

    private fun anyRotationFits(grid: Array<Array<androidx.compose.ui.graphics.Color?>>, matrix: List<String>): Boolean {
        var current = matrix
        repeat(4) {
            if (BoardEngine.anyFit(grid, current)) return true
            current = BoardEngine.rotateRight(current)
        }
        return false
    }

    fun cellFor(pos: Offset, piece: Piece, liftPx: Float): Pair<Int, Int>? {
        val bounds = boardBounds ?: return null
        val cellW = bounds.width / 8f
        val cellH = bounds.height / 8f
        if (cellW <= 0f || cellH <= 0f) return null

        val rows = piece.matrix.size
        val cols = piece.matrix.maxOfOrNull { it.length } ?: 1
        val baseR = floor((pos.y - liftPx - bounds.top) / cellH - rows / 2f).toInt()
        val baseC = floor((pos.x - bounds.left) / cellW - cols / 2f).toInt()

        // El hueco válido más cercano, con radio 2 (moverse en Y pesa el doble)
        var best: Pair<Int, Int>? = null
        var bestDistance = Int.MAX_VALUE
        for (dr in -2..2) {
            for (dc in -2..2) {
                val distance = dr * dr * 2 + dc * dc
                if (distance < bestDistance &&
                    BoardEngine.fits(grid, piece.matrix, baseR + dr, baseC + dc)
                ) {
                    bestDistance = distance
                    best = (baseR + dr) to (baseC + dc)
                }
            }
        }
        return best
    }

    /** Coloca la pieza arrastrada. Devuelve la partida guardada nueva solo si se ganó ropa. */
    fun tryDrop(save: GameSave): GameSave? {
        val state = drag ?: return null
        drag = null
        val target = state.hoverCell ?: return null

        val result = BoardEngine.placePiece(grid, state.piece, target.first, target.second)
        grid = result.grid

        val cuadros = state.piece.matrix.sumOf { row -> row.count { it == '1' } }
        score += cuadros * PUNTOS_POR_CUADRO

        if (result.clearedLines > 0) {
            totalLines += result.clearedLines
            comboStreak += result.clearedLines // cada línea suma a la racha
            BackgroundMusic.updateSpeedForStreak(comboStreak)
            maxCombo = maxOf(maxCombo, comboStreak)
            val multiplicador = multiplicadorDe(comboStreak)
            score += (result.clearedLines * PUNTOS_POR_LINEA * multiplicador).roundToInt()
            val titulo = when (result.clearedLines) {
                1 -> "Racha $comboStreak"
                2 -> "¡Doble strike!"
                3 -> "¡Triple strike!"
                else -> "¡Súper strike!"
            }
            bannerText = "$titulo  •  x$multiplicador"
            comboEventId += 1
        } else {
            comboStreak = 0
            BackgroundMusic.resetSpeed()
        }

        var own = save.own
        var wear = save.wear
        val rewards = mutableListOf<ClothingItem>()
        for (challenge in dressChallenges) {
            if (challenge.itemId in own || valueFor(challenge.metric, save) < challenge.target) continue
            val item = GameCatalog.items.firstOrNull { it.id == challenge.itemId } ?: continue
            own = own + item.id
            wear = wear + (item.group to item.id)
            rewards += item
        }
        unlocked = unlocked + rewards

        val next = pieces.toMutableList()
        next[state.pieceIndex] = null
        pieces = if (next.all { it == null }) BoardEngine.dealPieces(grid) else next

        // Solo es Game Over si ninguna ficha restante cabe ni siquiera girándola
        gameOver = pieces.none { it != null && anyRotationFits(grid, it.matrix) }

        // Un solo sonido por jugada, el más importante
        when {
            rewards.isNotEmpty() -> SoundEffects.win()
            gameOver -> SoundEffects.gameOver()
            result.clearedLines > 0 -> SoundEffects.playClear(
                lines = result.clearedLines,
                combo = comboStreak,
                isAllClear = result.isAllClear
            )
            else -> SoundEffects.place()
        }

        return if (rewards.isEmpty()) null else save.copy(own = own, wear = wear)
    }
}