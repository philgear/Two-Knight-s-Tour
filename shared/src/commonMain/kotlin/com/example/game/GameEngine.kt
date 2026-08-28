package com.example.game

import kotlin.js.JsExport
import kotlin.math.abs

@JsExport
data class Position(val r: Int, val c: Int)

@JsExport
class KnightTourEngine(val boardSize: Int = 8) {
    private val paths = mutableListOf<MutableList<Position>>(mutableListOf())
    private var activeKnightIndex = 0

    fun getPaths(): Array<Array<Position>> {
        return paths.map { it.toTypedArray() }.toTypedArray()
    }

    fun getActiveKnight(): Int = activeKnightIndex

    fun setActiveKnight(index: Int) {
        if (index in paths.indices) {
            activeKnightIndex = index
        }
    }

    fun addKnight(): Boolean {
        if (paths.size < 2) {
            paths.add(mutableListOf())
            activeKnightIndex = paths.size - 1
            return true
        }
        return false
    }

    fun reset() {
        paths.clear()
        paths.add(mutableListOf())
        activeKnightIndex = 0
    }

    fun undo() {
        val currentPath = paths[activeKnightIndex]
        if (currentPath.isNotEmpty()) {
            currentPath.removeAt(currentPath.size - 1)
        }
    }

    fun getBoardState(): Array<IntArray> {
        val grid = Array(boardSize) { IntArray(boardSize) { -1 } }
        paths.forEachIndexed { knightIndex, path ->
            path.forEach { pos ->
                grid[pos.r][pos.c] = knightIndex
            }
        }
        return grid
    }

    fun moveKnight(r: Int, c: Int): Boolean {
        if (r !in 0 until boardSize || c !in 0 until boardSize) return false

        val currentPath = paths[activeKnightIndex]
        val currentPos = currentPath.lastOrNull()

        if (currentPos == null) {
            if (getBoardState()[r][c] == -1) {
                currentPath.add(Position(r, c))
                return true
            }
        } else {
            if (isValidMove(currentPos, Position(r, c))) {
                currentPath.add(Position(r, c))
                return true
            }
        }
        return false
    }

    fun isValidMove(from: Position, to: Position): Boolean {
        val grid = getBoardState()
        val currentPath = paths[activeKnightIndex]
        val isStart = currentPath.isNotEmpty() && currentPath[0] == to
        
        val occupiedBy = grid[to.r][to.c]
        if (occupiedBy != -1) {
            if (occupiedBy != activeKnightIndex) return false
            if (!isStart) return false
        }

        val dr = abs(from.r - to.r)
        val dc = abs(from.c - to.c)
        return (dr == 2 && dc == 1) || (dr == 1 && dc == 2)
    }

    fun getPossibleMoves(from: Position): Array<Position> {
        val moves = mutableListOf<Position>()
        val offsets = arrayOf(
            intArrayOf(-2, -1), intArrayOf(-2, 1), intArrayOf(-1, -2), intArrayOf(-1, 2),
            intArrayOf(1, -2), intArrayOf(1, 2), intArrayOf(2, -1), intArrayOf(2, 1)
        )
        
        val grid = getBoardState()
        val start = paths[activeKnightIndex].firstOrNull()

        for (offset in offsets) {
            val nr = from.r + offset[0]
            val nc = from.c + offset[1]
            if (nr in 0 until boardSize && nc in 0 until boardSize) {
                val occupiedBy = grid[nr][nc]
                val isStart = start != null && start.r == nr && start.c == nc
                if (occupiedBy == -1 || (occupiedBy == activeKnightIndex && isStart)) {
                    moves.add(Position(nr, nc))
                }
            }
        }
        return moves.toTypedArray()
    }

    fun autoCompleteStep(): Position? {
        val currentPos = paths[activeKnightIndex].lastOrNull() ?: return null
        val moves = getPossibleMoves(currentPos)
        if (moves.isEmpty()) return null

        val unvisitedMoves = moves.filter { getBoardState()[it.r][it.c] == -1 }
        val candidates = if (unvisitedMoves.isNotEmpty()) unvisitedMoves else moves.toList()

        var bestMove = candidates[0]
        var minOnward = 9

        for (move in candidates) {
            val onwardMoves = getOnwardMovesCount(move)
            if (onwardMoves < minOnward) {
                minOnward = onwardMoves
                bestMove = move
            }
        }

        if (moveKnight(bestMove.r, bestMove.c)) {
            return bestMove
        }
        return null
    }

    private fun getOnwardMovesCount(from: Position): Int {
        val offsets = arrayOf(
            intArrayOf(-2, -1), intArrayOf(-2, 1), intArrayOf(-1, -2), intArrayOf(-1, 2),
            intArrayOf(1, -2), intArrayOf(1, 2), intArrayOf(2, -1), intArrayOf(2, 1)
        )
        var count = 0
        val grid = getBoardState()

        for (offset in offsets) {
            val nr = from.r + offset[0]
            val nc = from.c + offset[1]
            if (nr in 0 until boardSize && nc in 0 until boardSize) {
                if (grid[nr][nc] == -1) {
                    count++
                }
            }
        }
        return count
    }
}
