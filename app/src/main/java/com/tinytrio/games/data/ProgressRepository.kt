package com.tinytrio.games.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import com.tinytrio.games.domain.DailyChallenge
import com.tinytrio.games.domain.DailyChallenges
import com.tinytrio.games.domain.Streak
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

data class DailyState(val challenge: DailyChallenge, val count: Int = 0, val done: Boolean = false) {
    val fraction get() = (count.toFloat() / challenge.goal).coerceIn(0f, 1f)
}

data class Progress(val stars: Int, val streak: Int, val daily: DailyState)

/** Stars, day streak and the daily challenge. Stored on the device only. */
@Singleton
class ProgressRepository @Inject constructor(
    private val store: DataStore<Preferences>,
    private val days: DayProvider,
) {
    private object Keys {
        val stars = intPreferencesKey("stars")
        val streak = intPreferencesKey("streak")
        val lastDay = intPreferencesKey("last_day")
        val dailyDay = intPreferencesKey("daily_day")
        val dailyCount = intPreferencesKey("daily_count")
        val dailyDone = booleanPreferencesKey("daily_done")
    }

    fun initial() = Progress(0, 1, DailyState(DailyChallenges.forDay(days.today())))

    val progress: Flow<Progress> = store.data.map { p ->
        val today = days.today()
        val sameDay = p[Keys.dailyDay] == today
        Progress(
            stars = p[Keys.stars] ?: 0,
            streak = p[Keys.streak] ?: 1,
            daily = DailyState(
                challenge = DailyChallenges.forDay(today),
                count = if (sameDay) p[Keys.dailyCount] ?: 0 else 0,
                done = sameDay && (p[Keys.dailyDone] ?: false),
            ),
        )
    }

    /** Call when the app opens: +1 streak if you played yesterday, back to 1 otherwise. */
    suspend fun checkIn() = store.edit { p ->
        val today = days.today()
        if (p[Keys.lastDay] != today) {
            p[Keys.streak] = Streak.next(p[Keys.lastDay], today, p[Keys.streak] ?: 0)
            p[Keys.lastDay] = today
        }
    }

    suspend fun addStars(n: Int) = store.edit { it.addStars(n) }

    /**
     * A game tells us something happened (e.g. "tttwin"). Counts toward today's challenge if it matches.
     * Returns true when this call completed the challenge (+5 stars).
     */
    suspend fun dailyEvent(id: String): Boolean {
        var completed = false
        store.edit { p ->
            val today = days.today()
            val challenge = DailyChallenges.forDay(today)
            if (challenge.id != id) return@edit
            val sameDay = p[Keys.dailyDay] == today
            if (sameDay && p[Keys.dailyDone] == true) return@edit
            val n = (if (sameDay) p[Keys.dailyCount] ?: 0 else 0) + 1
            p[Keys.dailyDay] = today
            p[Keys.dailyCount] = n
            if (n >= challenge.goal) {
                p[Keys.dailyDone] = true
                p.addStars(DailyChallenges.REWARD_STARS)
                completed = true
            } else {
                p[Keys.dailyDone] = false
            }
        }
        return completed
    }

    private fun MutablePreferences.addStars(n: Int) {
        this[Keys.stars] = (this[Keys.stars] ?: 0) + n
    }
}
