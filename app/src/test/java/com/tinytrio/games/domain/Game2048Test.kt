package com.tinytrio.games.domain

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class Game2048Test {
    private fun slide(vararg v: Int) = Game2048.slideLine(v.toList())
    private fun g(vararg rows: List<Int>, score: Int = 0) = Game2048(rows.toList().flatten(), score)
    private fun row(vararg v: Int) = v.toList()

    // ---------- merging a line ----------

    @Test fun slideMovesTilesToFront() = assertEquals(listOf(2, 4, 0, 0), slide(0, 2, 0, 4).line)

    @Test fun slideMergesEqualNeighbours() {
        val r = slide(2, 2, 0, 0)
        assertEquals(listOf(4, 0, 0, 0), r.line); assertEquals(4, r.gain); assertEquals(setOf(0), r.mergedAt)
    }

    @Test fun fourEqualMergeIntoTwoPairs() {
        val r = slide(2, 2, 2, 2)
        assertEquals(listOf(4, 4, 0, 0), r.line); assertEquals(8, r.gain); assertEquals(setOf(0, 1), r.mergedAt)
    }

    @Test fun threeEqualMergeTheLeadingPair() = assertEquals(listOf(4, 2, 0, 0), slide(2, 2, 2, 0).line)


    @Test fun mergedTileDoesNotMergeAgain() {
        // 4,2,2 -> 4,4 (the new 4 must not merge with the existing 4)
        assertEquals(listOf(4, 4, 0, 0), slide(4, 2, 2, 0).line)
    }

    @Test fun differentTilesDoNotMerge() {
        val r = slide(2, 4, 8, 16)
        assertEquals(listOf(2, 4, 8, 16), r.line); assertEquals(0, r.gain)
    }

    @Test fun emptyLine() = assertEquals(listOf(0, 0, 0, 0), slide(0, 0, 0, 0).line)

    // ---------- moves ----------

    @Test fun moveLeftRightUpDown() {
        val start = g(row(0, 0, 0, 2), row(0, 0, 0, 0), row(0, 0, 0, 0), row(0, 0, 0, 0))
        fun tiles(game: Game2048) = game.board.withIndex().filter { it.value != 0 && it.index != game.spawned }.map { it.index to it.value }
        assertEquals(listOf(0 to 2), tiles(start.move(Direction.Left, Random(1))))
        assertEquals(listOf(3 to 2), tiles(start.move(Direction.Up, Random(1))))
        assertEquals(listOf(15 to 2), tiles(start.move(Direction.Down, Random(1))))
        val r = g(row(2, 0, 0, 0), row(0, 0, 0, 0), row(0, 0, 0, 0), row(0, 0, 0, 0))
        assertEquals(listOf(3 to 2), tiles(r.move(Direction.Right, Random(1))))
    }

    @Test fun verticalMovesMerge() {
        val start = g(row(2, 0, 0, 0), row(2, 0, 0, 0), row(4, 0, 0, 0), row(4, 0, 0, 0))
        val up = start.move(Direction.Up, Random(3))
        assertEquals(4, up.board[0]); assertEquals(8, up.board[4]); assertEquals(12, up.score)
        val down = start.move(Direction.Down, Random(3))
        assertEquals(4, down.board[8]); assertEquals(8, down.board[12])
    }

    @Test fun noOpMoveReturnsSameGameAndSpawnsNothing() {
        val start = g(row(2, 4, 0, 0), row(0, 0, 0, 0), row(0, 0, 0, 0), row(0, 0, 0, 0))
        assertSame(start, start.move(Direction.Left, Random(1)))
    }

    @Test fun movingSpawnsExactlyOneTwoOrFourInAnEmptyCell() {
        repeat(200) { seed ->
            val start = g(row(0, 2, 0, 0), row(0, 0, 0, 0), row(0, 0, 0, 0), row(0, 0, 0, 0))
            val after = start.move(Direction.Left, Random(seed))
            assertEquals(2, after.board.count { it != 0 })
            assertTrue(after.board[after.spawned] in listOf(2, 4))
            assertNotEquals(0, after.spawned) // tile slid to cell 0, spawn went elsewhere
        }
    }
    private fun assertNotEquals(a: Int, b: Int) = org.junit.Assert.assertNotEquals(a.toLong(), b.toLong())

    @Test fun spawnIsMostlyTwos() {
        var fours = 0
        repeat(2000) {
            val after = g(row(0, 2, 0, 0), row(0, 0, 0, 0), row(0, 0, 0, 0), row(0, 0, 0, 0)).move(Direction.Left, Random(it))
            if (after.board[after.spawned] == 4) fours++
        }
        assertTrue("fours=$fours", fours in 120..280) // ~10%
    }

    @Test fun scoreAddsMergedValues() {
        val s = g(row(2, 2, 4, 4), row(0, 0, 0, 0), row(0, 0, 0, 0), row(0, 0, 0, 0), score = 10)
        assertEquals(10 + 4 + 8, s.move(Direction.Left, Random(1)).score)
    }

    @Test fun mergedCellsAreReported() {
        val s = g(row(2, 2, 0, 0), row(0, 0, 0, 0), row(0, 0, 0, 0), row(0, 0, 0, 0)).move(Direction.Left, Random(1))
        assertEquals(setOf(0), s.merged)
    }

    @Test fun newGameHasTwoTiles() {
        repeat(50) {
            val n = Game2048.new(Random(it))
            assertEquals(2, n.board.count { it != 0 }); assertEquals(0, n.score); assertFalse(n.canUndo)
        }
    }

    // ---------- canMove / game over ----------

    @Test fun fullBoardWithNoMergesIsGameOver() {
        val dead = g(row(2, 4, 2, 4), row(4, 2, 4, 2), row(2, 4, 2, 4), row(4, 2, 4, 2))
        assertFalse(dead.canMove()); assertTrue(dead.isGameOver)
        assertSame(dead, dead.move(Direction.Left)); assertSame(dead, dead.move(Direction.Up))
    }

    @Test fun fullBoardWithHorizontalOrVerticalMergeCanMove() {
        assertTrue(g(row(2, 2, 4, 8), row(4, 8, 2, 4), row(8, 4, 8, 2), row(2, 8, 4, 8)).canMove())
        assertTrue(g(row(2, 4, 8, 16), row(2, 8, 4, 2), row(8, 4, 16, 4), row(4, 2, 4, 8)).canMove())
        assertFalse(g(row(2, 2, 4, 8), row(4, 8, 2, 4), row(8, 4, 8, 2), row(2, 8, 4, 8)).isGameOver)
    }

    @Test fun boardWithEmptyCellCanMove() = assertTrue(g(row(2, 4, 2, 4), row(4, 2, 4, 2), row(2, 4, 2, 4), row(4, 2, 4, 0)).canMove())

    // ---------- win ----------

    @Test fun makingTwoThousandFortyEightSetsWon() {
        val s = g(row(1024, 1024, 0, 0), row(0, 0, 0, 0), row(0, 0, 0, 0), row(0, 0, 0, 0))
        assertFalse(s.won)
        val after = s.move(Direction.Left, Random(1))
        assertTrue(after.won); assertEquals(2048, after.board[0]); assertEquals(2048, after.score)
    }

    // ---------- undo ----------

    @Test fun undoRestoresBoardAndScoreOnce() {
        val s = g(row(2, 2, 0, 0), row(0, 0, 0, 4), row(0, 0, 0, 0), row(0, 0, 0, 0), score = 6)
        val moved = s.move(Direction.Left, Random(5))
        assertTrue(moved.canUndo)
        val undone = moved.undo()
        assertEquals(s.board, undone.board); assertEquals(6, undone.score)
        assertFalse(undone.canUndo)
        assertSame(undone, undone.undo()) // only one step
    }

    @Test fun undoWithNothingToUndoDoesNothing() {
        val n = Game2048.new(Random(1)); assertSame(n, n.undo())
    }

    @Test fun undoAfterSecondMoveGoesBackOneMoveOnly() {
        val a = Game2048.new(Random(2))
        val b = Direction.entries.firstNotNullOf { d -> a.move(d, Random(1)).takeIf { it !== a } }
        val c = Direction.entries.firstNotNullOf { d -> b.move(d, Random(1)).takeIf { it !== b } }
        assertEquals(b.board, c.undo().board)
    }

    // ---------- save / restore ----------

    @Test fun restoreRoundTrip() {
        val orig = g(row(2, 4, 0, 0), row(0, 8, 0, 0), row(0, 0, 16, 0), row(0, 0, 0, 2048), score = 1234)
        val back = Game2048.restore(Game2048.decodeBoard(Game2048.encodeBoard(orig.board))!!, orig.score, true)
        assertNotNull(back); assertEquals(orig.board, back!!.board); assertEquals(1234, back.score); assertTrue(back.won)
        assertFalse(back.canUndo) // undo is not saved, like the HTML
    }

    @Test fun restoreRejectsBadData() {
        assertNull(Game2048.restore(List(15) { 0 }, 0, false))
        assertNull(Game2048.restore(List(16) { 3 }, 0, false))      // not a power of two
        assertNull(Game2048.restore(List(16) { 0 }.toMutableList().also { it[0] = 2 }, -5, false))
        assertNull(Game2048.decodeBoard("1,2,x"))
    }

    @Test fun restoreOfADeadBoardStartsOver() {
        assertNull(Game2048.restore(listOf(2, 4, 2, 4, 4, 2, 4, 2, 2, 4, 2, 4, 4, 2, 4, 2), 100, false))
    }

    // ---------- properties ----------

    @Test fun randomPlayKeepsInvariants() {
        val rnd = Random(42)
        var game = Game2048.new(rnd)
        var moves = 0
        while (!game.isGameOver && moves < 3000) {
            val next = game.move(Direction.entries.random(rnd), rnd)
            if (next !== game) {
                assertEquals("tile sum grows by the spawn only", game.board.sum() + next.board[next.spawned], next.board.sum())
                assertTrue(next.board.all { it == 0 || (it >= 2 && it and (it - 1) == 0) })
                assertTrue(next.score >= game.score)
            }
            game = next; moves++
        }
        assertTrue(moves > 50)
    }

    @Test fun rowMergeExamplesFromTheSpec() {
        assertEquals(listOf(4, 4, 0, 0), slide(2, 2, 2, 2).line)
        assertEquals(listOf(4, 4, 0, 0), slide(2, 2, 4, 0).line)
        assertEquals(listOf(8, 4, 0, 0), slide(4, 4, 4, 0).line)
        assertEquals(listOf(8, 0, 0, 0), slide(4, 0, 0, 4).line)
        assertEquals(listOf(8, 2, 0, 0), slide(4, 4, 2, 0).line) // no double merge: 4+4=8 stays, 2 slides up to it
    }

    @Test fun goalBarIsLogTwoOfBiggestTileOverEleven() {
        assertEquals(1f / 11f, Game2048.goalFractionFor(2), 1e-4f)
        assertEquals(9f / 11f, Game2048.goalFractionFor(512), 1e-4f)
        assertEquals(1f, Game2048.goalFractionFor(2048), 1e-4f)
        assertEquals(1f, Game2048.goalFractionFor(4096), 1e-4f)
        assertEquals(9f / 11f, g(row(512, 2, 0, 0), row(0, 0, 0, 0), row(0, 0, 0, 0), row(0, 0, 0, 0)).goalFraction, 1e-4f)
    }

    @Test fun starsAtGameOverByBiggestTile() {
        assertEquals(0, Game2048.starsForBiggestTile(128))
        assertEquals(1, Game2048.starsForBiggestTile(256))
        assertEquals(2, Game2048.starsForBiggestTile(512))
        assertEquals(3, Game2048.starsForBiggestTile(1024))
        assertEquals(3, Game2048.starsForBiggestTile(2048))
    }
}
