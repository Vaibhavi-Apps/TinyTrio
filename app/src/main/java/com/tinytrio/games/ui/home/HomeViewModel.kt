package com.tinytrio.games.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tinytrio.games.data.HomeScores
import com.tinytrio.games.data.ScoreRepository
import com.tinytrio.games.data.Settings
import com.tinytrio.games.data.SettingsRepository
import com.tinytrio.games.data.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val settingsRepo: SettingsRepository,
    scoreRepo: ScoreRepository,
) : ViewModel() {
    val settings: StateFlow<Settings> =
        settingsRepo.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Settings())
    val scores: StateFlow<HomeScores> =
        scoreRepo.homeScores.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeScores())

    fun setTheme(mode: ThemeMode) = viewModelScope.launch { settingsRepo.setTheme(mode) }
    fun setHaptics(on: Boolean) = viewModelScope.launch { settingsRepo.setHaptics(on) }
    fun setTips(on: Boolean) = viewModelScope.launch { settingsRepo.setTips(on) }
}
