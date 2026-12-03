package com.tinytrio.games.domain

import kotlin.random.Random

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
