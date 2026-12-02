package com.official.tinytrio.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.official.tinytrio.data.HomeScores
import com.official.tinytrio.data.ScoreRepository
import com.official.tinytrio.data.Settings
import com.official.tinytrio.data.SettingsRepository
import com.official.tinytrio.data.ThemeMode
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
