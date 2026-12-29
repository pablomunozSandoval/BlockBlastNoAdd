package com.example.blockblast.engine

import androidx.compose.ui.graphics.Color
import com.example.blockblast.model.GameCatalog
import com.example.blockblast.model.Piece

object BoardEngine {

    private data class DressChallenge(
        val id: String,
        val itemId: String,
        val title: String,
        val target: Int,
        val metric: ChallengeMetric
    )
    private enum class ChallengeMetric {
        SCORE,
        LINES_CLEARED,
        MAX_COMBO,
        WINS_OR_ROUNDS
    }

    private val dressChallenges = listOf(
        DressChallenge("c1", "dress_1", "Suma 150 pts en una partida", 150, ChallengeMetric.SCORE),
        DressChallenge("c2", "dress_2", "Limpia 5 líneas en total", 5, ChallengeMetric.LINES_CLEARED),
        DressChallenge("c3", "dress_3", "Alcanza un combo x2.0", 2, ChallengeMetric.MAX_COMBO),
        DressChallenge("c4", "dress_4", "Suma 400 pts en una partida", 400, ChallengeMetric.SCORE)
    )

    fun goalForWins(wins: Int): Int = (100 + wins * 15).coerceAtMost(220)

    fun emptyGrid(): Array<Array<Color?>> = Array(8) { arrayOfNulls<Color?>(8) }

    fun fits(grid: Array<Array<Color?>>, matrix: List<String>, r: Int, c: Int): Boolean {
        for (y in matrix.indices) {
            val row = matrix[y]
            for (x in row.indices) {
                if (row[x] == '1') {
                    val rr = r + y
                    val cc = c + x
                    if (rr !in 0..7 || cc !in 0..7 || grid[rr][cc] != null) return false
                }
            }
        }
        return true
    }

    fun anyFit(grid: Array<Array<Color?>>, matrix: List<String>): Boolean {
        for (r in 0..7) for (c in 0..7) {
            if (fits(grid, matrix, r, c)) return true
        }
        return false
    }

    fun dealPieces(grid: Array<Array<Color?>>): List<Piece?> {
        var pieces = emptyList<Piece?>()
        repeat(30) {
            pieces = List(3) {
                val shape = GameCatalog.shapes.random().split("|")
                val color = GameCatalog.colors.random()
                Piece(shape, color)
            }
            if (pieces.count { it != null && anyFit(grid, it.matrix) } > 1) return pieces
        }
        return pieces
    }

    data class PlaceResult(
        val grid: Array<Array<Color?>>,
        val pointsEarned: Int,
        val clearedLines: Int
    )

    fun placePiece(
        sourceGrid: Array<Array<Color?>>,
        piece: Piece,
        r: Int,
        c: Int
    ): PlaceResult {
        val grid = Array(8) { y -> sourceGrid[y].copyOf() }
        var placedCells = 0
        piece.matrix.forEachIndexed { y, row ->
            row.forEachIndexed { x, v ->
                if (v == '1') {
                    grid[r + y][c + x] = piece.color
                    placedCells++
                }
            }
        }
        val fullRows = (0..7).filter { y -> (0..7).all { x -> grid[y][x] != null } }
        val fullCols = (0..7).filter { x -> (0..7).all { y -> grid[y][x] != null } }
        fullRows.forEach { y -> for (x in 0..7) grid[y][x] = null }
        fullCols.forEach { x -> for (y in 0..7) grid[y][x] = null }
        val lines = fullRows.size + fullCols.size
        val bonus = lines * lines * 5 + lines * 5
        return PlaceResult(grid, placedCells + bonus, lines)
    }
}
