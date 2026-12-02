package com.official.tinytrio.ui.tictactoe

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.official.tinytrio.data.ScoreRepository
import com.official.tinytrio.data.Settings
import com.official.tinytrio.data.SettingsRepository
import com.official.tinytrio.data.TttScore
import com.official.tinytrio.domain.GameResult
import com.official.tinytrio.domain.Mark
import com.official.tinytrio.domain.TicTacToeAi
import com.official.tinytrio.domain.TicTacToeGame
import com.official.tinytrio.ui.common.GameEvent
import com.official.tinytrio.ui.common.Haptics
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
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
import kotlinx.coroutines.withContext
import javax.inject.Inject

enum class TttMode(val label: String) {
    Easy("vs Phone · Easy"), Hard("vs Phone · Hard"), TwoPlayers("2 Players");

    val vsPhone get() = this != TwoPlayers
}

data class TttUiState(
    val mode: TttMode = TttMode.Easy,
    val game: TicTacToeGame = TicTacToeGame(),
    /** The cell just played (only this mark animates in). */
    val lastMove: Int = -1,
    /** The phone is "thinking" or a move is being applied; taps are ignored. */
    val busy: Boolean = false,
    val score: TttScore = TttScore(),
    val confettiBurst: Int = 0,
)

@HiltViewModel
class TicTacToeViewModel @Inject constructor(
    private val settingsRepo: SettingsRepository,
    private val scoreRepo: ScoreRepository,
) : ViewModel() {

    private val core = MutableStateFlow(TttUiState())
    private var pvpScore = MutableStateFlow(TttScore())

    val settings: StateFlow<Settings> =
        settingsRepo.settings.stateIn(viewModelScope, SharingStarted.Eagerly, Settings())

    /** The shown score is the saved vs-phone score, or this session's 2-player score. */
    val uiState: StateFlow<TttUiState> =
        combine(core, scoreRepo.tttScore, pvpScore) { c, saved, pvp ->
            c.copy(score = if (c.mode.vsPhone) saved else pvp)
        }.stateIn(viewModelScope, SharingStarted.Eagerly, TttUiState())

    private val _events = Channel<GameEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var firstX = true
    private var aiJob: Job? = null

    init {
        viewModelScope.launch {
            val mode = scoreRepo.tttMode.first()?.let { n -> TttMode.entries.firstOrNull { it.name == n } } ?: TttMode.Easy
            core.update { it.copy(mode = mode) }
            firstX = true
            newRound()
        }
    }

    fun selectMode(mode: TttMode) {
        viewModelScope.launch { scoreRepo.setTttMode(mode.name) }
        core.update { it.copy(mode = mode) }
        firstX = true
        newRound()
    }

    /** Starts a round; the starting player alternates each round. */
    fun newRound() {
        aiJob?.cancel()
        val turn = if (firstX) Mark.X else Mark.O
        firstX = !firstX
        core.update { it.copy(game = TicTacToeGame(turn = turn), lastMove = -1, busy = false) }
        if (core.value.mode.vsPhone && turn == Mark.O) phoneMove()
    }

    fun onCellClick(i: Int) {
        val s = core.value
        if (s.busy || s.game.isOver || s.game.board[i] != null) return
        if (s.mode.vsPhone && s.game.turn != Mark.X) return
        place(i)
        if (s.mode.vsPhone && !core.value.game.isOver) phoneMove()
    }

    private fun phoneMove() {
        core.update { it.copy(busy = true) }
        aiJob = viewModelScope.launch {
            delay(450)
            val s = core.value
            val move = withContext(Dispatchers.Default) {
                if (s.mode == TttMode.Hard) TicTacToeAi.hardMove(s.game, Mark.O) else TicTacToeAi.easyMove(s.game, Mark.O)
            }
            place(move)
            core.update { it.copy(busy = false) }
        }
    }

    private fun place(i: Int) {
        val next = core.value.game.play(i)
        if (next === core.value.game) return
        core.update { it.copy(game = next, lastMove = i) }
        buzz(longArrayOf(10))
        next.result?.let { finish(it) }
    }

    private fun finish(result: GameResult) {
        val pvp = !core.value.mode.vsPhone
        if (pvp) {
            pvpScore.update {
                when {
                    result is GameResult.Win && result.mark == Mark.X -> it.copy(wins = it.wins + 1)
                    result is GameResult.Win -> it.copy(losses = it.losses + 1)
                    else -> it.copy(draws = it.draws + 1)
                }
            }
        } else {
            viewModelScope.launch { scoreRepo.addTttResult(result) }
        }
        val celebrate = result is GameResult.Win && (result.mark == Mark.X || pvp)
        if (celebrate) {
            buzz(Haptics.WIN)
            core.update { it.copy(confettiBurst = it.confettiBurst + 1) }
        }
    }

    fun dismissTip() { viewModelScope.launch { settingsRepo.markTipSeen(TIP_KEY) } }

    private fun buzz(pattern: LongArray) {
        if (settings.value.haptics) _events.trySend(GameEvent.Buzz(pattern))
    }

    companion object { const val TIP_KEY = "ttt" }
}
