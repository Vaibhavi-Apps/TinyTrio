package com.tinytrio.games.domain

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class TicTacToeTest {
    private fun play(vararg moves: Int) = moves.fold(TicTacToeGame()) { g, m -> g.play(m) }

    @Test fun xGoesFirstAndTurnsAlternate() {
        val g = TicTacToeGame()
        assertEquals(Mark.X, g.turn)
        val g1 = g.play(4)
        assertEquals(Mark.X, g1.board[4]); assertEquals(Mark.O, g1.turn)
        assertEquals(Mark.O, g1.play(0).board[0])
    }

    @Test fun occupiedAndOutOfRangeIgnored() {
        val g = play(4)
        assertSame(g, g.play(4)); assertSame(g, g.play(-1)); assertSame(g, g.play(9))
    }

    @Test fun everyLineWinsForBothMarks() {
        for (line in TicTacToeGame.LINES) {
            for (m in Mark.entries) {
                val board = List<Mark?>(9) { null }.toMutableList().also { b -> line.forEach { b[it] = m } }
                assertEquals(GameResult.Win(m, line), TicTacToeGame.computeResult(board))
            }
        }
    }

    @Test fun winEndsGameAndKeepsTurn() {
        val g = play(0, 3, 1, 4, 2) // X top row
        assertEquals(GameResult.Win(Mark.X, listOf(0, 1, 2)), g.result)
        assertTrue(g.isOver); assertEquals(Mark.X, g.turn)
        assertSame(g, g.play(8)) // no moves after the end
    }

    @Test fun drawDetected() {
        // X O X / X O O / O X X
        val g = play(0, 1, 2, 4, 3, 5, 7, 6, 8)
        assertEquals(GameResult.Draw, g.result)
    }

    @Test fun noResultMidGame() { assertNull(play(0, 4, 8).result); assertFalse(play(0).isOver) }

    @Test fun lastMoveWinBeatsDraw() {
        // X fills the board and completes the 0-4-8 diagonal with the 9th mark (X O X / O X O / O X X)
        val g = play(0, 1, 2, 3, 7, 5, 4, 6, 8)
        assertEquals(GameResult.Win(Mark.X, listOf(0, 4, 8)), g.result)
    }

    // ---------- Undo ----------

    @Test fun undoVsBotRemovesYourMoveAndTheReply() {
        val g = play(4, 0) // X centre, bot O corner
        val u = g.undo(vsBot = true)
        assertEquals(TicTacToeGame(), u)
    }

    @Test fun undoVsBotNeedsAnXMove() {
        val g = TicTacToeGame(turn = Mark.O).play(0) // the bot opened, you have not moved
        assertSame(g, g.undo(vsBot = true))
        val fresh = TicTacToeGame()
        assertSame(fresh, fresh.undo(vsBot = true))
    }

    @Test fun undoVsBotWhenBotOpenedKeepsItsOpeningMove() {
        val g = TicTacToeGame(turn = Mark.O).play(0).play(4).play(8) // O opens, X, O
        val u = g.undo(vsBot = true)
        assertEquals(listOf(0), u.moves); assertEquals(Mark.O, u.board[0]); assertNull(u.board[4]); assertNull(u.board[8])
        assertEquals(Mark.X, u.turn)
    }

    @Test fun undoTwoPlayersRemovesOneMoveAndThatPlayerGoesAgain() {
        val g = play(0, 1, 2)
        val u = g.undo(vsBot = false)
        assertEquals(listOf(0, 1), u.moves); assertNull(u.board[2]); assertEquals(Mark.X, u.turn)
        assertEquals(Mark.O, u.undo(vsBot = false).turn)
    }

    @Test fun cannotUndoAfterTheRoundIsOver() {
        val g = play(0, 3, 1, 4, 2)
        assertSame(g, g.undo(vsBot = false)); assertSame(g, g.undo(vsBot = true))
    }

    // ---------- AI ----------

    /** Human (humanMark) tries every move; the AI answers. Returns the number of finished games; fails if the human ever wins. */
    private fun exploreAgainstHard(game: TicTacToeGame, ai: Mark): Int {
        if (game.isOver) {
            val r = game.result
            assertFalse("Hard AI lost: ${game.board}", r is GameResult.Win && r.mark != ai)
            return 1
        }
        if (game.turn == ai) {
            val move = TicTacToeAi.hardMove(game, ai)
            assertTrue(move in game.freeCells)
            return exploreAgainstHard(game.play(move), ai)
        }
        return game.freeCells.sumOf { exploreAgainstHard(game.play(it), ai) }
    }

    @Test fun hardNeverLosesWhenPhonePlaysSecond() {
        assertTrue(exploreAgainstHard(TicTacToeGame(), Mark.O) > 0)
    }

    @Test fun hardNeverLosesWhenPhonePlaysFirst() {
        val start = TicTacToeGame(turn = Mark.O)
        assertTrue(exploreAgainstHard(start, Mark.O) > 0)
    }

    @Test fun hardNeverLosesAsX() {
        assertTrue(exploreAgainstHard(TicTacToeGame(), Mark.X) > 0)
    }

    @Test fun hardVsHardIsADraw() {
        var g = TicTacToeGame()
        while (!g.isOver) g = g.play(TicTacToeAi.hardMove(g, g.turn))
        assertEquals(GameResult.Draw, g.result)
    }

    @Test fun hardTakesImmediateWin() {
        val g = play(0, 3, 1, 4, 8) // O to move; O has 3,4 -> must play 5
        assertEquals(Mark.O, g.turn)
        assertEquals(5, TicTacToeAi.hardMove(g))
    }

    @Test fun hardBlocksImmediateLoss() {
        val g = play(0, 4, 1) // X threatens 2
        assertEquals(2, TicTacToeAi.hardMove(g))
    }

    @Test fun easyAlwaysTakesAWin() {
        val g = play(0, 3, 1, 4, 8)
        repeat(200) { assertEquals(5, TicTacToeAi.easyMove(g, Mark.O, Random(it))) }
    }

    @Test fun easyBlocksAboutHalfTheTimeAndAlwaysPlaysAFreeCell() {
        val g = play(0, 4, 1) // X threatens 2; O to move
        var blocked = 0
        val n = 1000
        repeat(n) {
            val m = TicTacToeAi.easyMove(g, Mark.O, Random(it))
            assertTrue(m in g.freeCells)
            if (m == 2) blocked++
        }
        val rate = blocked.toDouble() / n
        assertTrue("block rate $rate", rate in 0.45..0.7) // 50% + a random pick of 1 of 6 cells
    }
}
