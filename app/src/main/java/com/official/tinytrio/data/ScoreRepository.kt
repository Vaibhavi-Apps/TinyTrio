package com.official.tinytrio.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import com.official.tinytrio.domain.Game2048
import com.official.tinytrio.domain.GameResult
import com.official.tinytrio.domain.MemoryLevel
import com.official.tinytrio.domain.Mark
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/** What the Home chips show. Games write these in later steps. */
data class HomeScores(
    val memoryBestMoves: Int? = null,
    val tttWins: Int = 0,
    val tttDraws: Int = 0,
    val tttLosses: Int = 0,
    val best2048: Int = 0,
) {
    val tttPlayed get() = tttWins + tttDraws + tttLosses > 0
}

@Singleton
class ScoreRepository @Inject constructor(
    private val store: DataStore<Preferences>,
) {
    val homeScores: Flow<HomeScores> = store.data.map { p ->
        HomeScores(
            memoryBestMoves = listOf("easy", "medium", "hard")
                .firstNotNullOfOrNull { p[intPreferencesKey("mem_best_$it")] },
            tttWins = p[intPreferencesKey("ttt_wins")] ?: 0,
            tttDraws = p[intPreferencesKey("ttt_draws")] ?: 0,
            tttLosses = p[intPreferencesKey("ttt_losses")] ?: 0,
            best2048 = p[intPreferencesKey("best_2048")] ?: 0,
        )
    }

    private fun memBestKey(level: MemoryLevel) = intPreferencesKey("mem_best_${level.name.lowercase()}")
    private val memLevelKey = stringPreferencesKey("mem_level")

    /** Best (fewest) moves per Memory level. */
    val memoryBest: Flow<Map<MemoryLevel, Int>> = store.data.map { p ->
        MemoryLevel.entries.mapNotNull { l -> p[memBestKey(l)]?.let { l to it } }.toMap()
    }

    val memoryLevel: Flow<MemoryLevel> = store.data.map { p ->
        p[memLevelKey]?.let { n -> MemoryLevel.entries.firstOrNull { it.name == n } } ?: MemoryLevel.Easy
    }

    suspend fun setMemoryBest(level: MemoryLevel, moves: Int) = store.edit { it[memBestKey(level)] = moves }
    suspend fun setMemoryLevel(level: MemoryLevel) = store.edit { it[memLevelKey] = level.name }

    // ---- Tic-Tac-Toe (vs phone only; the score is shared by Easy and Hard like the HTML) ----
    private val tttWinsKey = intPreferencesKey("ttt_wins")
    private val tttDrawsKey = intPreferencesKey("ttt_draws")
    private val tttLossesKey = intPreferencesKey("ttt_losses")
    private val tttModeKey = stringPreferencesKey("ttt_mode")

    val tttScore: Flow<TttScore> = store.data.map { p ->
        TttScore(p[tttWinsKey] ?: 0, p[tttDrawsKey] ?: 0, p[tttLossesKey] ?: 0)
    }

    val tttMode: Flow<String?> = store.data.map { it[tttModeKey] }

    suspend fun setTttMode(name: String) = store.edit { it[tttModeKey] = name }

    /** Record a finished vs-phone round. You are X, the phone is O. */
    suspend fun addTttResult(result: GameResult) = store.edit {
        val key = when {
            result is GameResult.Win && result.mark == Mark.X -> tttWinsKey
            result is GameResult.Win -> tttLossesKey
            else -> tttDrawsKey
        }
        it[key] = (it[key] ?: 0) + 1
    }

    // ---- 2048 ----
    private val best2048Key = intPreferencesKey("best_2048")
    private val boardKey = stringPreferencesKey("g2048_board")
    private val scoreKey = intPreferencesKey("g2048_score")
    private val wonKey = booleanPreferencesKey("g2048_won")

    val best2048: Flow<Int> = store.data.map { it[best2048Key] ?: 0 }

    suspend fun setBest2048(score: Int) = store.edit { it[best2048Key] = score }

    /** The saved 2048 game, or null if there is none or it can't be used. Undo is not saved, like the HTML. */
    suspend fun loadGame2048(): Game2048? {
        val p = store.data.first()
        val board = p[boardKey]?.let(Game2048::decodeBoard) ?: return null
        return Game2048.restore(board, p[scoreKey] ?: 0, p[wonKey] ?: false)
    }

    suspend fun saveGame2048(game: Game2048) = store.edit {
        it[boardKey] = Game2048.encodeBoard(game.board)
        it[scoreKey] = game.score
        it[wonKey] = game.won
    }
}

data class TttScore(val wins: Int = 0, val draws: Int = 0, val losses: Int = 0)
