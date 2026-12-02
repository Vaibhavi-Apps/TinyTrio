package com.official.tinytrio.domain

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class MemoryGameTest {
    private fun game(level: MemoryLevel = MemoryLevel.Easy) = MemoryGame.new(level, Random(1))

    /** Indices of two cards with the same picture / with different pictures. */
    private fun MemoryGame.pair(): Pair<Int, Int> {
        val a = 0
        return a to deck.indices.first { it != a && deck[it] == deck[a] }
    }
    private fun MemoryGame.nonPair(): Pair<Int, Int> {
        val a = 0
        return a to deck.indices.first { deck[it] != deck[a] }
    }

    @Test fun levelSizes() {
        assertEquals(12, MemoryLevel.Easy.cards); assertEquals(4, MemoryLevel.Easy.rows)   // 3×4
        assertEquals(16, MemoryLevel.Medium.cards); assertEquals(4, MemoryLevel.Medium.rows) // 4×4
        assertEquals(20, MemoryLevel.Hard.cards); assertEquals(5, MemoryLevel.Hard.rows)   // 4×5
    }

    @Test fun deckHasExactlyTwoOfEachOfDistinctAnimals() {
        for (level in MemoryLevel.entries) {
            val deck = game(level).deck
            assertEquals(level.cards, deck.size)
            val counts = deck.groupingBy { it }.eachCount()
            assertEquals(level.pairs, counts.size)
            assertTrue(counts.values.all { it == 2 })
            assertTrue(deck.all { it in MEMORY_ANIMALS })
        }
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
            val byAnimal = g.deck.indices.groupBy { g.deck[it] }.values
            for ((i, pair) in byAnimal.withIndex()) {
                assertFalse(g.isWon)
                g = g.flip(pair[0]).flip(pair[1]).resolve()
                assertEquals(i + 1, g.pairsFound)
            }
            assertTrue(g.isWon); assertEquals(level.pairs, g.moves)
        }
    }

    @Test fun formatTime() {
        assertEquals("0:00", formatTime(0)); assertEquals("0:09", formatTime(9))
        assertEquals("1:05", formatTime(65)); assertEquals("12:00", formatTime(720))
    }
}
