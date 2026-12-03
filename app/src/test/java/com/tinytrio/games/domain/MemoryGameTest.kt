package com.tinytrio.games.domain

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class MemoryGameTest {
    private fun game(level: MemoryLevel = MemoryLevel.Easy) = MemoryGame.new(level, Random(1))

    /** Indices of two cards with the same picture / with different pictures. */
    private fun MemoryGame.pair(): Pair<Int, Int> {
        val a = 0
        return a to deck.indices.first { it != a && deck[it].shape == deck[a].shape }
    }
    private fun MemoryGame.nonPair(): Pair<Int, Int> {
        val a = 0
        return a to deck.indices.first { deck[it].shape != deck[a].shape }
    }

    @Test fun levelSizes() {
        assertEquals(12, MemoryLevel.Easy.cards); assertEquals(4, MemoryLevel.Easy.rows)   // 3×4
        assertEquals(16, MemoryLevel.Medium.cards); assertEquals(4, MemoryLevel.Medium.rows) // 4×4
        assertEquals(20, MemoryLevel.Hard.cards); assertEquals(5, MemoryLevel.Hard.rows)   // 4×5
    }

    @Test fun levelPars() {
        assertEquals(listOf(6, 8, 10), MemoryLevel.entries.map { it.pairs })
        assertEquals(listOf(10, 14, 18), MemoryLevel.entries.map { it.par })
        assertEquals(MemoryLevel.Medium, MemoryLevel.Easy.next)
        assertEquals(MemoryLevel.Hard, MemoryLevel.Hard.next)
    }

    @Test fun deckHasExactlyTwoOfEachOfDistinctShapes() {
        for (level in MemoryLevel.entries) {
            val deck = game(level).deck
            assertEquals(level.cards, deck.size)
            val counts = deck.groupingBy { it }.eachCount() // a pair shares shape and colour
            assertEquals(level.pairs, counts.size)
            assertTrue(counts.values.all { it == 2 })
            assertEquals(level.pairs, deck.map { it.shape }.toSet().size)
            assertEquals(level.pairs, deck.map { it.color }.toSet().size)
        }
    }

    @Test fun tenDistinctShapesAndColours() {
        assertEquals(10, MemoryShape.entries.size)
        assertEquals(10, MEMORY_COLORS.toSet().size)
    }

    @Test fun differentSeedsShuffleDifferently() {
        assertNotEquals(MemoryGame.new(MemoryLevel.Hard, Random(1)).deck, MemoryGame.new(MemoryLevel.Hard, Random(2)).deck)
    }

    @Test fun firstFlipDoesNotCountAMove() {
        val g = game().flip(0)
        assertEquals(listOf(0), g.faceUp); assertEquals(0, g.moves); assertFalse(g.locked)
    }

    @Test fun secondFlipCountsOneMoveAndLocks() {
        val g = game()
        val (a, b) = g.nonPair()
        val after = g.flip(a).flip(b)
        assertEquals(1, after.moves); assertTrue(after.locked)
    }

    @Test fun cannotFlipThirdCardWhileLocked() {
        val g = game()
        val (a, b) = g.nonPair()
        val locked = g.flip(a).flip(b)
        assertSame(locked, locked.flip(g.deck.indices.first { it != a && it != b }))
    }

    @Test fun flippingSameCardTwiceIsIgnored() {
        val g = game().flip(3)
        assertSame(g, g.flip(3))
    }

    @Test fun outOfRangeIgnored() {
        val g = game()
        assertSame(g, g.flip(-1)); assertSame(g, g.flip(99))
    }

    @Test fun matchingPairStaysOpen() {
        val g = game()
        val (a, b) = g.pair()
        val locked = g.flip(a).flip(b)
        assertTrue(locked.pendingIsMatch)
        val r = locked.resolve()
        assertEquals(setOf(a, b), r.matched); assertTrue(r.faceUp.isEmpty()); assertEquals(1, r.pairsFound)
        assertTrue(r.isFaceUp(a)); assertFalse(r.locked)
        assertSame(r, r.flip(a)) // matched cards can't be flipped
    }

    @Test fun mismatchTurnsBackOver() {
        val g = game()
        val (a, b) = g.nonPair()
        val locked = g.flip(a).flip(b)
        assertFalse(locked.pendingIsMatch)
        val r = locked.resolve()
        assertTrue(r.matched.isEmpty()); assertTrue(r.faceUp.isEmpty())
        assertFalse(r.isFaceUp(a)); assertEquals(1, r.moves)
    }

    @Test fun resolveWithoutTwoCardsDoesNothing() {
        val g = game().flip(0)
        assertSame(g, g.resolve())
    }

    @Test fun matchingEveryPairWins() {
        for (level in MemoryLevel.entries) {
            var g = game(level)
            val byAnimal = g.deck.indices.groupBy { g.deck[it].shape }.values
            for ((i, pair) in byAnimal.withIndex()) {
                assertFalse(g.isWon)
                g = g.flip(pair[0]).flip(pair[1]).resolve()
                assertEquals(i + 1, g.pairsFound)
            }
            assertTrue(g.isWon); assertEquals(level.pairs, g.moves)
        }
    }

    @Test fun starsAreByPar() {
        for (level in MemoryLevel.entries) {
            val par = level.par
            assertEquals(3, MemoryGame.starsFor(level, par))
            assertEquals(2, MemoryGame.starsFor(level, par + 1))
            assertEquals(2, MemoryGame.starsFor(level, par * 3 / 2)) // 15, 21, 27
            assertEquals(1, MemoryGame.starsFor(level, par * 3 / 2 + 1))
        }
        assertEquals(3, game().copy(moves = 6).stars)
    }

    @Test fun hintShowsOneMatchingPairAndUsesAHint() {
        val g = game()
        val h = g.hint()
        assertEquals(2, h.hinted.size)
        assertEquals(g.deck[h.hinted[0]].shape, g.deck[h.hinted[1]].shape)
        assertNotEquals(h.hinted[0], h.hinted[1])
        assertEquals(1, h.hintsLeft); assertEquals(0, h.moves)
        assertTrue(h.isFaceUp(h.hinted[0]) && h.isFaceUp(h.hinted[1]))
        assertTrue(h.locked); assertFalse(h.awaitingResolve)
    }

    @Test fun cannotFlipOrHintWhileHintShows() {
        val h = game().hint()
        assertSame(h, h.flip(h.deck.indices.first { it !in h.hinted }))
        assertSame(h, h.hint())
    }

    @Test fun endHintTurnsCardsBack() {
        val e = game().hint().endHint()
        assertTrue(e.hinted.isEmpty()); assertFalse(e.locked); assertEquals(1, e.hintsLeft)
        assertSame(e, e.endHint())
    }

    @Test fun onlyTwoHintsPerGame() {
        var g = game()
        repeat(2) { g = g.hint().endHint() }
        assertEquals(0, g.hintsLeft)
        assertSame(g, g.hint())
    }

    @Test fun hintSkipsMatchedAndOpenCards() {
        val g0 = game()
        val (a, b) = g0.pair()
        val done = g0.flip(a).flip(b).resolve()
        val g = done.flip(done.deck.indices.first { it !in done.matched }) // one card of another pair is up
        val h = g.hint()
        assertTrue(h.hinted.none { it in g.matched || it in g.faceUp })
        assertEquals(g.deck[h.hinted[0]].shape, g.deck[h.hinted[1]].shape)
    }

    @Test fun hintIsNotUsedWhenNoHiddenPairIsLeft() {
        var g = game(MemoryLevel.Easy)
        val groups = g.deck.indices.groupBy { g.deck[it].shape }.values.toList()
        for (p in groups.dropLast(1)) g = g.flip(p[0]).flip(p[1]).resolve()
        g = g.flip(groups.last()[0]) // one card of the last pair is up, its twin alone is hidden
        assertSame(g, g.hint())
    }

    @Test fun dailyEventOnlyForQuickMediumAndHardWins() {
        fun won(level: MemoryLevel, moves: Int): MemoryGame {
            val g = game(level)
            return g.copy(matched = g.deck.indices.toSet(), moves = moves)
        }
        assertEquals("mem", won(MemoryLevel.Medium, 24).dailyEventId)
        assertNull(won(MemoryLevel.Medium, 25).dailyEventId)
        assertEquals("memhard", won(MemoryLevel.Hard, 40).dailyEventId)
        assertNull(won(MemoryLevel.Hard, 41).dailyEventId)
        assertNull(won(MemoryLevel.Easy, 6).dailyEventId)
        assertNull(game(MemoryLevel.Medium).dailyEventId) // not won yet
    }

    @Test fun formatTime() {
        assertEquals("0:00", formatTime(0)); assertEquals("0:09", formatTime(9))
        assertEquals("1:05", formatTime(65)); assertEquals("12:00", formatTime(720))
    }
}
