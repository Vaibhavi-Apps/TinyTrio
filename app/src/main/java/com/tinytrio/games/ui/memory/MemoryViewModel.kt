package com.tinytrio.games.ui.memory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tinytrio.games.data.ProgressRepository
import com.tinytrio.games.data.ScoreRepository
import com.tinytrio.games.data.Settings
import com.tinytrio.games.data.SettingsRepository
import com.tinytrio.games.domain.MemoryGame
import com.tinytrio.games.domain.MemoryLevel
import com.tinytrio.games.ui.common.GameEvent
import com.tinytrio.games.ui.common.Haptics
import com.tinytrio.games.ui.common.Sfx
import com.tinytrio.games.ui.common.SoundPlayer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WinInfo(
    val level: MemoryLevel,
    val moves: Int,
    val seconds: Int,
    val stars: Int,
    val isBest: Boolean,
)

data class MemoryUiState(
    val game: MemoryGame? = null,
    val seconds: Int = 0,
    val best: Int? = null,
    val win: WinInfo? = null,
    val confettiBurst: Int = 0,
)

@HiltViewModel
class MemoryViewModel @Inject constructor(
    private val settingsRepo: SettingsRepository,
    private val scoreRepo: ScoreRepository,
    private val progressRepo: ProgressRepository,
    private val sounds: SoundPlayer,
) : ViewModel() {

    private val game = MutableStateFlow<MemoryGame?>(null)
    private val seconds = MutableStateFlow(0)
    private val win = MutableStateFlow<WinInfo?>(null)
    private val burst = MutableStateFlow(0)
    private val bests = scoreRepo.memoryBest

    val settings: StateFlow<Settings> =
        settingsRepo.settings.stateIn(viewModelScope, SharingStarted.Eagerly, Settings())

    val uiState: StateFlow<MemoryUiState> =
        combine(game, seconds, win, burst, bests) { g, s, w, b, best ->
            MemoryUiState(g, s, g?.let { best[it.level] }, w, b)
        }.stateIn(viewModelScope, SharingStarted.Eagerly, MemoryUiState())

    private val _events = Channel<GameEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var started = false
    private var paused = false
    private var timerJob: Job? = null
    private var resolveJob: Job? = null
    private var winJob: Job? = null
    private var hintJob: Job? = null

    init {
        viewModelScope.launch { newGame(scoreRepo.memoryLevel.first()) }
    }

    fun restart() { game.value?.let { newGame(it.level) } }

    fun selectLevel(level: MemoryLevel) {
        viewModelScope.launch { scoreRepo.setMemoryLevel(level) }
        newGame(level)
    }

    private fun newGame(level: MemoryLevel) {
        resolveJob?.cancel(); winJob?.cancel(); hintJob?.cancel(); stopTimer()
        started = false
        seconds.value = 0
        win.value = null
        game.value = MemoryGame.new(level)
    }

    fun flip(i: Int) {
        val before = game.value ?: return
        if (win.value != null) return
        val after = before.flip(i)
        if (after === before) return
        game.value = after
        if (!started) { started = true; startTimer() }
        buzz(Haptics.TAP)
        sounds.play(Sfx.Flip)
        if (!after.awaitingResolve) return
        val isMatch = after.pendingIsMatch
        resolveJob = viewModelScope.launch {
            delay(if (isMatch) 300 else 800)
            val resolved = after.resolve()
            game.value = resolved
            if (!isMatch) sounds.play(Sfx.Miss)
            if (isMatch) {
                buzz(Haptics.MATCH)
                sounds.play(Sfx.Match)
                if (resolved.isWon) onWin(resolved)
            }
        }
    }

    private suspend fun onWin(g: MemoryGame) {
        stopTimer()
        buzz(Haptics.WIN)
        sounds.play(Sfx.Win)
        val prev = scoreRepo.memoryBest.first()[g.level]
        val isBest = prev == null || g.moves < prev
        if (isBest) scoreRepo.setMemoryBest(g.level, g.moves)
        val stars = g.stars
        progressRepo.addStars(stars)
        g.dailyEventId?.let { progressRepo.dailyEvent(it) }
        val info = WinInfo(g.level, g.moves, seconds.value, stars, isBest)
        winJob = viewModelScope.launch {
            delay(500)
            burst.update { it + 1 }
            win.value = info
        }
    }

    /** Briefly show one matching pair (2 per game), then turn it back over. */
    fun hint() {
        val before = game.value ?: return
        if (win.value != null) return
        val after = before.hint()
        if (after === before) return
        game.value = after
        hintJob = viewModelScope.launch {
            delay(900)
            game.update { it?.endHint() }
        }
    }

    /** Result dialog → "Next level" (or "Play again" on Hard). */
    fun nextLevel() { win.value?.let { selectLevel(it.level.next) } }

    fun dismissWin() { win.value = null }

    fun dismissTip() { viewModelScope.launch { settingsRepo.markTipSeen(TIP_KEY) } }

    /** The timer only runs while the screen is visible, like the HTML pausing when hidden. */
    fun onPause() { paused = true; stopTimer() }
    fun onResume() {
        paused = false
        if (started && game.value?.isWon == false) startTimer()
    }

    private fun startTimer() {
        if (paused) return
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) { delay(1000); seconds.update { it + 1 } }
        }
    }

    private fun stopTimer() { timerJob?.cancel(); timerJob = null }

    private fun buzz(pattern: LongArray) {
        if (settings.value.haptics) _events.trySend(GameEvent.Buzz(pattern))
    }

    companion object { const val TIP_KEY = "memory" }
}
