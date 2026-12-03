package com.tinytrio.games

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tinytrio.games.data.Settings
import com.tinytrio.games.data.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** Activity-level state: only what the theme needs. */
@HiltViewModel
class AppViewModel @Inject constructor(repo: SettingsRepository, val sounds: com.tinytrio.games.ui.common.SoundPlayer) : ViewModel() {
    val settings: StateFlow<Settings> =
        repo.settings.stateIn(viewModelScope, SharingStarted.Eagerly, Settings())
}
