package com.tinytrio.games.domain

import kotlin.random.Random

enum class Direction { Left, Right, Up, Down }

data class SlideResult(val line: List<Int>, val gain: Int, /** Positions in [line] where two tiles merged. */ val mergedAt: Set<Int>)

/**
 * Immutable 2048 board (4×4, row-major). Every action returns a new game.
 *
 * [spawned] and [merged] describe the last move (for pop animations); they are not part of the saved state.
 */
data class Game2048(
    val board: List<Int>,
    val score: Int = 0,
    /** True once a 2048 tile has been made (the "You made 2048" prompt is shown only once). */
    val won: Boolean = false,
    private val previous: Snapshot? = null,
    val spawned: Int = -1,
    val merged: Set<Int> = emptySet(),
    /** Increases with every move/undo so the UI can re-trigger animations. */
    val step: Int = 0,
) {
    data class Snapshot(val board: List<Int>, val score: Int)

    val canUndo: Boolean get() = previous != null
    val emptyCells: List<Int> get() = board.indices.filter { board[it] == 0 }
    val maxTile: Int get() = board.max()

    fun canMove(): Boolean {
        for (r in 0 until N) for (c in 0 until N) {
            val v = board[r * N + c]
            if (v == 0) return true
            if (c < N - 1 && board[r * N + c + 1] == v) return true
            if (r < N - 1 && board[(r + 1) * N + c] == v) return true
        }
        return false
    }

    val isGameOver: Boolean get() = emptyCells.isEmpty() && !canMove()

    /** The "Goal" bar: log2 of the biggest tile out of 11 (2048 = 2^11), 0..1. */
    val goalFraction: Float get() = goalFractionFor(maxTile)

    /** Stars for a finished game: biggest tile 256 → 1, 512 → 2, 1024 or more → 3, otherwise 0. */
    val gameOverStars: Int get() = starsForBiggestTile(maxTile)

    /** Slide everything toward [dir], merge equal neighbours once, then spawn a 2 (90%) or 4 (10%). Returns `this` if nothing moved. */
    fun move(dir: Direction, random: Random = Random.Default): Game2048 {
        val out = board.toMutableList()
        var gain = 0
        val mergedCells = mutableSetOf<Int>()
        for (k in 0 until N) {
            val idx = List(N) { m -> lineIndex(dir, k, m) }
            val res = slideLine(idx.map { board[it] })
            gain += res.gain
            idx.forEachIndexed { m, cell -> out[cell] = res.line[m] }
            res.mergedAt.forEach { mergedCells += idx[it] }
        }
        if (out == board) return this
        val cell = out.indices.filter { out[it] == 0 }.random(random)
        out[cell] = if (random.nextDouble() < .9) 2 else 4
        return copy(
            board = out, score = score + gain,
            won = won || out.any { it >= WIN_TILE },
            previous = Snapshot(board, score),
            spawned = cell, merged = mergedCells, step = step + 1,
        )
    }

    /** One-step undo: restores the board and score from before the last move. */
    fun undo(): Game2048 {
        val p = previous ?: return this
        return copy(board = p.board, score = p.score, previous = null, spawned = -1, merged = emptySet(), step = step + 1)
    }

    companion object {
        const val N = 4
        const val WIN_TILE = 2048
        /** Bonus for making 2048. */
        const val WIN_STARS = 5

        fun goalFractionFor(maxTile: Int): Float =
            if (maxTile <= 0) 0f else minOf(1f, (Math.log(maxTile.toDouble()) / Math.log(2.0) / 11.0).toFloat())

        fun starsForBiggestTile(maxTile: Int): Int = when {
            maxTile >= 1024 -> 3
            maxTile >= 512 -> 2
            maxTile >= 256 -> 1
            else -> 0
        }

        fun new(random: Random = Random.Default): Game2048 {
            val b = MutableList(N * N) { 0 }
            repeat(2) { b[b.indices.filter { i -> b[i] == 0 }.random(random)] = if (random.nextDouble() < .9) 2 else 4 }
            return Game2048(b)
        }

        /** Rebuilds a saved game; null if the data is invalid or the board is already dead (then start fresh). */
        fun restore(board: List<Int>, score: Int, won: Boolean): Game2048? {
            if (board.size != N * N || score < 0) return null
            if (board.any { it != 0 && (it < 2 || it and (it - 1) != 0) }) return null
            return Game2048(board, score, won).takeUnless { it.isGameOver }
        }

        /** Slide one line toward index 0. Each tile merges at most once per move. */
        fun slideLine(line: List<Int>): SlideResult {
            val tiles = line.filter { it != 0 }
            val out = mutableListOf<Int>()
            val merged = mutableSetOf<Int>()
            var gain = 0
            var i = 0
            while (i < tiles.size) {
                if (i + 1 < tiles.size && tiles[i] == tiles[i + 1]) {
                    val v = tiles[i] * 2
                    merged += out.size
                    out += v; gain += v; i += 2
                } else { out += tiles[i]; i++ }
            }
            while (out.size < line.size) out += 0
            return SlideResult(out, gain, merged)
        }

        private fun lineIndex(dir: Direction, k: Int, m: Int) = when (dir) {
            Direction.Left -> k * N + m
            Direction.Right -> k * N + (N - 1 - m)
            Direction.Up -> m * N + k
            Direction.Down -> (N - 1 - m) * N + k
        }

        fun encodeBoard(board: List<Int>) = board.joinToString(",")
        fun decodeBoard(s: String): List<Int>? = runCatching { s.split(",").map { it.trim().toInt() } }.getOrNull()
    }
}
