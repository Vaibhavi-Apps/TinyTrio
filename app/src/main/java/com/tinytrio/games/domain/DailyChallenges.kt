package com.tinytrio.games.domain

enum class GameId { Memory, TicTacToe, Game2048 }

/** One of the rotating daily challenges (same list and wording as the HTML spec). */
data class DailyChallenge(val id: String, val text: String, val game: GameId, val goal: Int)

object DailyChallenges {
    const val REWARD_STARS = 5

    val all = listOf(
        DailyChallenge("mem", "Clear Memory Medium in 24 moves", GameId.Memory, 1),
        DailyChallenge("tttwin", "Beat the bot 3 times on Easy", GameId.TicTacToe, 3),
        DailyChallenge("t256", "Make a 256 tile in 2048", GameId.Game2048, 1),
        DailyChallenge("memhard", "Clear Memory Hard in 40 moves", GameId.Memory, 1),
        DailyChallenge("t512", "Make a 512 tile in 2048", GameId.Game2048, 1),
    )

    /** The challenge for a day number (days since 1970-01-01). Rotates through the five. */
    fun forDay(epochDay: Int): DailyChallenge = all[Math.floorMod(epochDay, all.size)]
}

object Streak {
    /** Day streak after opening the app on [today]: +1 if last played yesterday, same if today, else back to 1. */
    fun next(lastDay: Int?, today: Int, current: Int): Int = when (lastDay) {
        today -> current
        today - 1 -> current + 1
        else -> 1
    }
}
