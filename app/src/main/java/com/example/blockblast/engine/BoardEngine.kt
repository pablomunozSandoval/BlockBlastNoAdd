package com.example.blockblast.engine

import androidx.compose.ui.graphics.Color
import com.example.blockblast.model.GameCatalog
import com.example.blockblast.model.Piece

object BoardEngine {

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

    fun rotateRight(matrix: List<String>): List<String> {
        val rows = matrix.size
        val cols = matrix.maxOf { it.length }
        val rotated = mutableListOf<String>()

        for (c in 0 until cols) {
            val sb = StringBuilder()
            for (r in rows - 1 downTo 0) {
                val cell = matrix[r].getOrElse(c) { '0' }
                sb.append(cell)
            }
            rotated.add(sb.toString())
        }
        return rotated
    }

    fun anyFit(grid: Array<Array<Color?>>, matrix: List<String>): Boolean {
        for (r in 0..7) for (c in 0..7) {
            if (fits(grid, matrix, r, c)) return true
        }
        return false
    }

    fun dealPieces(grid: Array<Array<Color?>>): List<Piece?> {
        val allShapes = GameCatalog.shapes.map { it.split("|") }
        val occupiedCells = grid.sumOf { row -> row.count { it != null } }
        val isCritical = occupiedCells >= 48

        repeat(35) {
            var virtualGrid = Array(8) { y -> grid[y].copyOf() }
            val chosenPieces = mutableListOf<Piece>()
            var possible = true

            for (step in 0 until 3) {
                val validShapes = allShapes.filter { anyFit(virtualGrid, it) }
                if (validShapes.isEmpty()) {
                    possible = false
                    break
                }

                val selectedShape = if (isCritical && step == 0) {
                    val tinyShapes = validShapes.filter { shape ->
                        shape.sumOf { row -> row.count { it == '1' } } <= 2
                    }
                    if (tinyShapes.isNotEmpty()) tinyShapes.random() else validShapes.random()
                } else {
                    validShapes.random()
                }

                val piece = Piece(selectedShape, GameCatalog.colors.random())
                chosenPieces.add(piece)

                val randomValidPos = findAnyValidPlacement(virtualGrid, selectedShape)
                if (randomValidPos != null) {
                    virtualGrid = simulatePlacement(
                        virtualGrid,
                        piece,
                        randomValidPos.first,
                        randomValidPos.second
                    ).first
                }
            }

            if (possible && chosenPieces.size == 3) {
                return chosenPieces
            }
        }

        return List(3) {
            Piece(allShapes.random(), GameCatalog.colors.random())
        }
    }

    data class PlaceResult(
        val grid: Array<Array<Color?>>,
        val pointsEarned: Int,
        val clearedLines: Int,
        val newCombo: Int,
        val movesSinceLastClear: Int,
        val isAllClear: Boolean
    )

    fun placePiece(
        sourceGrid: Array<Array<Color?>>,
        piece: Piece,
        r: Int,
        c: Int,
        currentCombo: Int = 0,
        movesSinceLastClear: Int = 0
    ): PlaceResult {
        var placedCells = 0
        piece.matrix.forEach { row ->
            placedCells += row.count { it == '1' }
        }

        val (grid, lines) = simulatePlacement(sourceGrid, piece, r, c)

        val updatedCombo: Int
        val updatedMovesWithoutClear: Int

        if (lines > 0) {
            updatedCombo = if (movesSinceLastClear <= 3) currentCombo + 1 else 1
            updatedMovesWithoutClear = 0
        } else {
            updatedMovesWithoutClear = movesSinceLastClear + 1
            updatedCombo = if (updatedMovesWithoutClear > 3) 0 else currentCombo
        }

        val isAllClear = lines > 0 && grid.all { row -> row.all { it == null } }

        val lineBonus = lines * lines * 10 + lines * 5
        val comboBonus = if (lines > 0 && updatedCombo > 1) updatedCombo * 12 else 0
        val allClearBonus = if (isAllClear) 100 else 0

        val totalPoints = placedCells + lineBonus + comboBonus + allClearBonus

        return PlaceResult(
            grid = grid,
            pointsEarned = totalPoints,
            clearedLines = lines,
            newCombo = updatedCombo,
            movesSinceLastClear = updatedMovesWithoutClear,
            isAllClear = isAllClear
        )
    }

    private fun simulatePlacement(
        sourceGrid: Array<Array<Color?>>,
        piece: Piece,
        r: Int,
        c: Int
    ): Pair<Array<Array<Color?>>, Int> {
        val grid = Array(8) { y -> sourceGrid[y].copyOf() }
        piece.matrix.forEachIndexed { y, row ->
            row.forEachIndexed { x, v ->
                if (v == '1') {
                    grid[r + y][c + x] = piece.color
                }
            }
        }
        val fullRows = (0..7).filter { y -> (0..7).all { x -> grid[y][x] != null } }
        val fullCols = (0..7).filter { x -> (0..7).all { y -> grid[y][x] != null } }

        fullRows.forEach { y -> for (x in 0..7) grid[y][x] = null }
        fullCols.forEach { x -> for (y in 0..7) grid[y][x] = null }

        return Pair(grid, fullRows.size + fullCols.size)
    }

    private fun findAnyValidPlacement(
        grid: Array<Array<Color?>>,
        matrix: List<String>
    ): Pair<Int, Int>? {
        val validPositions = mutableListOf<Pair<Int, Int>>()
        for (r in 0..7) {
            for (c in 0..7) {
                if (fits(grid, matrix, r, c)) {
                    validPositions.add(Pair(r, c))
                }
            }
        }
        return validPositions.randomOrNull()
    }
}