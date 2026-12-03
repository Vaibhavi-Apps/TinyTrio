package com.tinytrio.games.domain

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
    /** Cells played so far, oldest first (for undo). */
    val moves: List<Int> = emptyList(),
) {
    val result: GameResult? = computeResult(board)
    val isOver: Boolean get() = result != null
    val freeCells: List<Int> get() = board.indices.filter { board[it] == null }

    /** Place the current player's mark on [i]. Ignored if the game is over, the cell is taken or out of range. */
    fun play(i: Int): TicTacToeGame {
        if (isOver || i !in board.indices || board[i] != null) return this
        val next = board.toMutableList().also { it[i] = turn }
        val finished = computeResult(next) != null
        return copy(board = next, turn = if (finished) turn else turn.other, moves = moves + i)
    }

    /**
     * Take back moves, like the HTML's undo. Against the bot it removes your move and the bot's reply
     * (needs at least one X move on the board) and it is X's turn again; with 2 players it removes the
     * last move and that player moves again. Does nothing once the round is over.
     */
    fun undo(vsBot: Boolean): TicTacToeGame {
        if (isOver || moves.isEmpty()) return this
        if (vsBot && moves.none { board[it] == Mark.X }) return this
        val removed = moves.takeLast(if (vsBot) 2 else 1)
        val rest = moves.dropLast(removed.size)
        val cleared = board.toMutableList().also { b -> removed.forEach { b[it] = null } }
        val nextTurn = if (vsBot) Mark.X else board[removed.first()]!!
        return copy(board = cleared, turn = nextTurn, moves = rest)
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
