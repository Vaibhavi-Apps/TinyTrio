package com.tinytrio.games.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tinytrio.games.data.ProgressRepository
import com.tinytrio.games.data.ScoreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class TrophiesViewModel @Inject constructor(
    progressRepo: ProgressRepository,
    scoreRepo: ScoreRepository,
) : ViewModel() {
    val uiState: StateFlow<HomeUiState> =
        combine(progressRepo.progress, scoreRepo.bestScores, ::HomeUiState)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState(progressRepo.initial()))
}
