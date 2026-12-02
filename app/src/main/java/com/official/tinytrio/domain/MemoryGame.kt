package com.official.tinytrio.domain

import kotlin.random.Random

enum class MemoryLevel(val cols: Int, val pairs: Int, val label: String) {
    Easy(3, 6, "Easy"),      // 3×4
    Medium(4, 8, "Medium"),  // 4×4
    Hard(4, 10, "Hard");     // 4×5

    val cards get() = pairs * 2
    val rows get() = cards / cols
}

val MEMORY_ANIMALS = listOf("🐶", "🐱", "🐼", "🦊", "🐸", "🐵", "🦁", "🐷", "🐰", "🐨", "🐯", "🐮")

/**
 * Immutable Memory Match board. Every action returns a new board.
 *
 * Flow: [flip] up to two cards → when two are up the board is [locked] (and `moves` has gone up) →
 * the caller waits a moment, then calls [resolve] which keeps a matching pair open or turns a
 * mismatch back over.
 */
data class MemoryGame(
    val level: MemoryLevel,
    val deck: List<String>,
    val faceUp: List<Int> = emptyList(),
    val matched: Set<Int> = emptySet(),
    val moves: Int = 0,
) {
    val locked: Boolean get() = faceUp.size >= 2
    val pairsFound: Int get() = matched.size / 2
    val isWon: Boolean get() = matched.size == deck.size
    val pendingIsMatch: Boolean get() = locked && deck[faceUp[0]] == deck[faceUp[1]]

    fun isFaceUp(i: Int) = i in faceUp || i in matched

    /** Flip card [i]. Ignored while locked, or if the card is already open or matched. */
    fun flip(i: Int): MemoryGame {
        if (i !in deck.indices || locked || isFaceUp(i)) return this
        val up = faceUp + i
        return copy(faceUp = up, moves = if (up.size == 2) moves + 1 else moves)
    }

    /** Settle the two open cards: match → stay open (matched); no match → turn back over. */
    fun resolve(): MemoryGame {
        if (!locked) return this
        return if (pendingIsMatch) copy(faceUp = emptyList(), matched = matched + faceUp)
        else copy(faceUp = emptyList())
    }

    companion object {
        fun new(level: MemoryLevel, random: Random = Random.Default): MemoryGame {
            val picks = MEMORY_ANIMALS.shuffled(random).take(level.pairs)
            return MemoryGame(level, (picks + picks).shuffled(random))
        }
    }
}

/** m:ss, like the HTML's `fmt`. */
fun formatTime(totalSeconds: Int): String = "${totalSeconds / 60}:${(totalSeconds % 60).toString().padStart(2, '0')}"
