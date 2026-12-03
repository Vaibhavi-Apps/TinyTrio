package com.tinytrio.games.ui.tictactoe

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tinytrio.games.data.ProgressRepository
import com.tinytrio.games.data.ScoreRepository
import com.tinytrio.games.data.Settings
import com.tinytrio.games.data.SettingsRepository
import com.tinytrio.games.data.TttScore
import com.tinytrio.games.domain.GameResult
import com.tinytrio.games.domain.Mark
import com.tinytrio.games.domain.TicTacToeAi
import com.tinytrio.games.domain.TicTacToeGame
import com.tinytrio.games.ui.common.GameEvent
import com.tinytrio.games.ui.common.Haptics
import com.tinytrio.games.ui.common.Sfx
import com.tinytrio.games.ui.common.SoundPlayer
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
    Easy("Easy"), Hard("Hard"), TwoPlayers("2 Players");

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
    /** Shown in the result dialog once a round has finished. */
    val result: GameResult? = null,
    /** Stars earned by this round (only for beating the bot). */
    val starsEarned: Int = 0,
    val showResult: Boolean = false,
) {
    /** Undo is possible: moves to take back, round still going, phone not busy. Against the bot you need to have moved. */
    val canUndo: Boolean
        get() = !busy && !game.isOver && game.moves.isNotEmpty() &&
            (!mode.vsPhone || game.moves.any { game.board[it] == Mark.X })
}

@HiltViewModel
class TicTacToeViewModel @Inject constructor(
    private val settingsRepo: SettingsRepository,
    private val scoreRepo: ScoreRepository,
    private val progressRepo: ProgressRepository,
    private val sounds: SoundPlayer,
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
    private var resultJob: Job? = null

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
        aiJob?.cancel(); resultJob?.cancel()
        val turn = if (firstX) Mark.X else Mark.O
        firstX = !firstX
        core.update {
            it.copy(game = TicTacToeGame(turn = turn), lastMove = -1, busy = false, result = null, starsEarned = 0, showResult = false)
        }
        if (core.value.mode.vsPhone && turn == Mark.O) phoneMove()
    }

    fun onCellClick(i: Int) {
        val s = core.value
        if (s.busy || s.game.isOver || s.game.board[i] != null) return
        if (s.mode.vsPhone && s.game.turn != Mark.X) return
        place(i)
        if (s.mode.vsPhone && !core.value.game.isOver) phoneMove()
    }

    /** Take back your last move and the phone's reply (2 Players: just the last move). */
    fun undo() {
        val s = core.value
        if (!s.canUndo) return
        core.update { it.copy(game = s.game.undo(s.mode.vsPhone), lastMove = -1) }
    }

    private fun phoneMove() {
        core.update { it.copy(busy = true) }
        aiJob = viewModelScope.launch {
            delay(500)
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
        sounds.play(Sfx.Tap)
        next.result?.let { finish(it) }
    }

    private fun finish(result: GameResult) {
        val mode = core.value.mode
        val pvp = !mode.vsPhone
        val youWin = !pvp && result is GameResult.Win && result.mark == Mark.X
        val pvpWin = pvp && result is GameResult.Win
        val stars = if (youWin) (if (mode == TttMode.Hard) 3 else 1) else 0
        if (pvp) {
            pvpScore.update {
                when {
                    result is GameResult.Win && result.mark == Mark.X -> it.copy(wins = it.wins + 1)
                    result is GameResult.Win -> it.copy(losses = it.losses + 1)
                    else -> it.copy(draws = it.draws + 1)
                }
            }
        } else {
            viewModelScope.launch {
                scoreRepo.addTttResult(result)
                if (youWin) {
                    progressRepo.addStars(stars)
                    if (mode == TttMode.Easy) progressRepo.dailyEvent("tttwin")
                }
            }
        }
        core.update { it.copy(result = result, starsEarned = stars) }
        // Like the HTML: the dialog (and confetti) come a moment after the last move.
        resultJob = viewModelScope.launch {
            delay(650)
            if (youWin || pvpWin) {
                buzz(Haptics.WIN)
                sounds.play(Sfx.Win)
                core.update { it.copy(confettiBurst = it.confettiBurst + 1) }
            }
            if (!(youWin || pvpWin) && !pvp && result is GameResult.Win) sounds.play(Sfx.Lose)
            core.update { it.copy(showResult = true) }
        }
    }

    fun dismissResult() { core.update { it.copy(showResult = false) } }

    fun dismissTip() { viewModelScope.launch { settingsRepo.markTipSeen(TIP_KEY) } }

    private fun buzz(pattern: LongArray) {
        if (settings.value.haptics) _events.trySend(GameEvent.Buzz(pattern))
    }

    companion object { const val TIP_KEY = "ttt" }
}
