package com.tinytrio.games.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tinytrio.games.data.BestScores
import com.tinytrio.games.data.DailyState
import com.tinytrio.games.data.Progress
import com.tinytrio.games.data.ProgressRepository
import com.tinytrio.games.data.ScoreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(val progress: Progress, val scores: BestScores = BestScores())

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val progressRepo: ProgressRepository,
    scoreRepo: ScoreRepository,
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> =
        combine(progressRepo.progress, scoreRepo.bestScores, ::HomeUiState)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState(progressRepo.initial()))

    init {
        // Opening the app counts as playing today: bumps or resets the day streak.
        viewModelScope.launch { progressRepo.checkIn() }
    }
}

val DailyState.tag get() = if (done) "Daily challenge · done!" else "Daily challenge · +5 stars"
