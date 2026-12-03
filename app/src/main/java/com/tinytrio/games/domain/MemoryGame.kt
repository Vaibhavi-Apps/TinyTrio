package com.tinytrio.games.domain

import kotlin.random.Random

/** Easy 3×4 (par 10), Medium 4×4 (par 14), Hard 4×5 (par 18). Same numbers as the HTML's `LV`. */
enum class MemoryLevel(val cols: Int, val pairs: Int, val par: Int, val label: String) {
    Easy(3, 6, 10, "Easy"),
    Medium(4, 8, 14, "Medium"),
    Hard(4, 10, 18, "Hard");

    val cards get() = pairs * 2
    val rows get() = cards / cols

    /** The level after this one; Hard stays Hard. */
    val next get() = entries[minOf(ordinal + 1, entries.lastIndex)]
}

/** The 10 card pictures. Drawn as vector paths in the UI (see `ui/memory/MemoryShapes.kt`). */
enum class MemoryShape { Star, Heart, Moon, Bolt, Drop, Diamond, Circle, Triangle, Square, Plus }

/** Picture colours, handed out in order to the shapes picked for a game (the HTML's `COL`), as 0xAARRGGBB. */
val MEMORY_COLORS: List<Long> = listOf(
    0xFFFFB938, 0xFFFF6B5B, 0xFF5B5FEF, 0xFF14B89A, 0xFF4FA3FF,
    0xFFB57BFF, 0xFFFF8FC7, 0xFF7BC86C, 0xFFFF9A3C, 0xFF2FC6D6,
)

/** One card. Two cards match when their [shape] is the same (a pair also shares its colour). */
data class MemoryCard(val shape: MemoryShape, val color: Long)

/** Hints you get per game. */
const val MEMORY_HINTS = 2

/** Daily-challenge move limits (Memory Medium in 24, Memory Hard in 40). */
private const val MEDIUM_DAILY_MOVES = 24
private const val HARD_DAILY_MOVES = 40

/**
 * Immutable Memory Match board. Every action returns a new board.
 *
 * Flow: [flip] up to two cards → when two are up the board is [locked] (and `moves` has gone up) →
 * the caller waits a moment, then calls [resolve], which keeps a matching pair open or turns a
 * mismatch back over.
 *
 * Hints: [hint] briefly shows one matching pair ([hinted]) and uses up one of [hintsLeft]; the caller
 * calls [endHint] after about a second. Nothing can be flipped while a hint is showing.
 */
data class MemoryGame(
    val level: MemoryLevel,
    val deck: List<MemoryCard>,
    val faceUp: List<Int> = emptyList(),
    val matched: Set<Int> = emptySet(),
    val moves: Int = 0,
    val hintsLeft: Int = MEMORY_HINTS,
    val hinted: List<Int> = emptyList(),
) {
    /** Two cards are open and waiting for [resolve]. */
    val awaitingResolve: Boolean get() = faceUp.size >= 2
    val locked: Boolean get() = awaitingResolve || hinted.isNotEmpty()
    val pairsFound: Int get() = matched.size / 2
    val isWon: Boolean get() = matched.size == deck.size
    val pendingIsMatch: Boolean get() = awaitingResolve && deck[faceUp[0]].shape == deck[faceUp[1]].shape

    /** 3 stars at or under par, 2 at or under 1.5 × par, otherwise 1. */
    val stars: Int get() = starsFor(level, moves)

    /** The daily-challenge id this win counts for, or null (Medium ≤ 24 moves → "mem", Hard ≤ 40 → "memhard"). */
    val dailyEventId: String?
        get() = when {
            !isWon -> null
            level == MemoryLevel.Medium && moves <= MEDIUM_DAILY_MOVES -> "mem"
            level == MemoryLevel.Hard && moves <= HARD_DAILY_MOVES -> "memhard"
            else -> null
        }

    fun isFaceUp(i: Int) = i in faceUp || i in matched || i in hinted

    /** Flip card [i]. Ignored while locked, or if the card is already open or matched. */
    fun flip(i: Int): MemoryGame {
        if (i !in deck.indices || locked || isFaceUp(i)) return this
        val up = faceUp + i
        return copy(faceUp = up, moves = if (up.size == 2) moves + 1 else moves)
    }

    /** Settle the two open cards: match → stay open (matched); no match → turn back over. */
    fun resolve(): MemoryGame {
        if (!awaitingResolve) return this
        return if (pendingIsMatch) copy(faceUp = emptyList(), matched = matched + faceUp)
        else copy(faceUp = emptyList())
    }

    /**
     * Show one matching pair for a moment. Picks the first hidden card and its twin. Does nothing
     * (and costs nothing) if there are no hints left, the board is busy, or no hidden pair is left
     * (for example the only unfound pair has one card already turned up).
     */
    fun hint(): MemoryGame {
        if (hintsLeft <= 0 || locked) return this
        val hidden = deck.indices.filter { !isFaceUp(it) }
        for (first in hidden) {
            val twin = hidden.firstOrNull { it != first && deck[it].shape == deck[first].shape } ?: continue
            return copy(hintsLeft = hintsLeft - 1, hinted = listOf(first, twin))
        }
        return this
    }

    /** Turn the hinted cards back over. */
    fun endHint(): MemoryGame = if (hinted.isEmpty()) this else copy(hinted = emptyList())

    companion object {
        fun new(level: MemoryLevel, random: Random = Random.Default): MemoryGame {
            val picks = MemoryShape.entries.shuffled(random).take(level.pairs)
                .mapIndexed { i, shape -> MemoryCard(shape, MEMORY_COLORS[i]) }
            return MemoryGame(level, (picks + picks).shuffled(random))
        }

        fun starsFor(level: MemoryLevel, moves: Int): Int = when {
            moves <= level.par -> 3
            moves * 2 <= level.par * 3 -> 2 // moves ≤ 1.5 × par, without fractions
            else -> 1
        }
    }
}

/** m:ss, like the HTML's `fmt`. */
fun formatTime(totalSeconds: Int): String = "${totalSeconds / 60}:${(totalSeconds % 60).toString().padStart(2, '0')}"
