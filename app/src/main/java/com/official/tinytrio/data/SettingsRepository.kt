package com.official.tinytrio.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

enum class ThemeMode { System, Light, Dark }

data class Settings(
    val theme: ThemeMode = ThemeMode.System,
    val haptics: Boolean = true,
    val tips: Boolean = true,
    val tipsSeen: Set<String> = emptySet(),
)

@Singleton
class SettingsRepository @Inject constructor(
    private val store: DataStore<Preferences>,
) {
    private object Keys {
        val theme = stringPreferencesKey("theme")
        val haptics = booleanPreferencesKey("haptics")
        val tips = booleanPreferencesKey("tips")
        val tipsSeen = stringSetPreferencesKey("tips_seen")
    }

    val settings: Flow<Settings> = store.data.map { p ->
        Settings(
            theme = p[Keys.theme]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.System,
            haptics = p[Keys.haptics] ?: true,
            tips = p[Keys.tips] ?: true,
            tipsSeen = p[Keys.tipsSeen] ?: emptySet(),
        )
    }

    suspend fun setTheme(mode: ThemeMode) = store.edit { it[Keys.theme] = mode.name }
    suspend fun setHaptics(on: Boolean) = store.edit { it[Keys.haptics] = on }

    /** Turning tips back on shows every "How to play" card again, like the HTML. */
    suspend fun setTips(on: Boolean) = store.edit {
        it[Keys.tips] = on
        if (on) it.remove(Keys.tipsSeen)
    }

    suspend fun markTipSeen(game: String) = store.edit {
        it[Keys.tipsSeen] = (it[Keys.tipsSeen] ?: emptySet()) + game
    }
}
