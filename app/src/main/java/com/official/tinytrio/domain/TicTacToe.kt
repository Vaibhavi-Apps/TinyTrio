package com.official.tinytrio.domain

import kotlin.random.Random

enum class Mark {
    X, O;

    val other get() = if (this == X) O else X
}

sealed interface GameResult {
    data class Win(val mark: Mark, val line: List<Int>) : GameResult
    data object Draw : GameResult
}

/** Immutable 3×3 board, cells 0..8 left→right, top→bottom. */
data class TicTacToeGame(
    val board: List<Mark?> = List(9) { null },
    val turn: Mark = Mark.X,
) {
    val result: GameResult? = computeResult(board)
    val isOver: Boolean get() = result != null
    val freeCells: List<Int> get() = board.indices.filter { board[it] == null }

    /** Place the current player's mark on [i]. Ignored if the game is over, the cell is taken or out of range. */
    fun play(i: Int): TicTacToeGame {
        if (isOver || i !in board.indices || board[i] != null) return this
        val next = board.toMutableList().also { it[i] = turn }
        val finished = computeResult(next) != null
        return copy(board = next, turn = if (finished) turn else turn.other)
    }

    companion object {
        val LINES = listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
            listOf(0, 4, 8), listOf(2, 4, 6),
        )

        fun computeResult(board: List<Mark?>): GameResult? {
            for (l in LINES) {
                val m = board[l[0]]
                if (m != null && m == board[l[1]] && m == board[l[2]]) return GameResult.Win(m, l)
            }
            return if (board.all { it != null }) GameResult.Draw else null
        }
    }
}

/** The phone player. */
object TicTacToeAi {
    /** Unbeatable: full minimax, preferring faster wins and slower losses. */
    fun hardMove(game: TicTacToeGame, ai: Mark = Mark.O): Int {
        val cells = game.board.toTypedArray()
        return minimax(cells, game.turn, ai).second
    }

    /** Easy: take a win if there is one, block the opponent's win half the time, otherwise play randomly. */
    fun easyMove(game: TicTacToeGame, ai: Mark = Mark.O, random: Random = Random.Default): Int {
        val free = game.freeCells
        for (p in listOf(ai, ai.other)) {
            for (i in free) {
                val s = game.board.toMutableList().also { it[i] = p }
                val r = TicTacToeGame.computeResult(s)
                if (r is GameResult.Win && r.mark == p && (p == ai || random.nextDouble() < .5)) return i
            }
        }
        return free[random.nextInt(free.size)]
    }

    private fun minimax(b: Array<Mark?>, player: Mark, ai: Mark): Pair<Int, Int> {
        when (val r = TicTacToeGame.computeResult(b.asList())) {
            is GameResult.Win -> return (if (r.mark == ai) 10 else -10) to -1
            GameResult.Draw -> return 0 to -1
            null -> Unit
        }
        var best = if (player == ai) -99 to -1 else 99 to -1
        for (i in b.indices) {
            if (b[i] != null) continue
            b[i] = player
            val sc = minimax(b, player.other, ai).first
            b[i] = null
            val adj = if (sc > 0) sc - 1 else if (sc < 0) sc + 1 else 0 // prefer faster wins
            if (if (player == ai) adj > best.first else adj < best.first) best = adj to i
        }
        return best
    }
}
