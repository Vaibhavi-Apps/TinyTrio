package com.official.tinytrio.ui.game2048

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.official.tinytrio.data.ScoreRepository
import com.official.tinytrio.data.Settings
import com.official.tinytrio.data.SettingsRepository
import com.official.tinytrio.domain.Direction
import com.official.tinytrio.domain.Game2048
import com.official.tinytrio.ui.common.GameEvent
import com.official.tinytrio.ui.common.Haptics
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class Dialog2048 { None, Won, GameOver, ConfirmNew }

data class Game2048UiState(
    val game: Game2048? = null,
    val best: Int = 0,
    val dialog: Dialog2048 = Dialog2048.None,
    val confettiBurst: Int = 0,
)

@HiltViewModel
class Game2048ViewModel @Inject constructor(
    private val settingsRepo: SettingsRepository,
    private val scoreRepo: ScoreRepository,
) : ViewModel() {

    private val game = MutableStateFlow<Game2048?>(null)
    private val dialog = MutableStateFlow(Dialog2048.None)
    private val burst = MutableStateFlow(0)

    val settings: StateFlow<Settings> =
        settingsRepo.settings.stateIn(viewModelScope, SharingStarted.Eagerly, Settings())

    val uiState: StateFlow<Game2048UiState> =
        combine(game, scoreRepo.best2048, dialog, burst) { g, best, d, b -> Game2048UiState(g, best, d, b) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, Game2048UiState())

    private val _events = Channel<GameEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            // Continue the saved game if there is one.
            val g = scoreRepo.loadGame2048() ?: Game2048.new().also { scoreRepo.saveGame2048(it) }
            game.value = g
        }
    }

    fun swipe(dir: Direction) {
        val before = game.value ?: return
        if (dialog.value != Dialog2048.None) return
        val after = before.move(dir)
        if (after === before) return
        game.value = after
        val gain = after.score - before.score
        buzz(longArrayOf(if (gain > 0) 12 else 5))
        viewModelScope.launch {
            scoreRepo.saveGame2048(after)
            if (after.score > uiState.value.best) scoreRepo.setBest2048(after.score)
        }
        if (after.won && !before.won) {
            buzz(Haptics.WIN)
            burst.update { it + 1 }
            dialog.value = Dialog2048.Won
        } else if (after.isGameOver) {
            viewModelScope.launch {
                delay(300)
                if (game.value === after) dialog.value = Dialog2048.GameOver
            }
        }
    }

    fun undo() {
        val g = game.value ?: return
        if (!g.canUndo) { _events.trySend(GameEvent.Snack("Nothing to undo")); return }
        dialog.value = Dialog2048.None
        val u = g.undo()
        game.value = u
        viewModelScope.launch { scoreRepo.saveGame2048(u) }
    }

    /** The New game button asks first if there is progress to lose. */
    fun requestNewGame() {
        if ((game.value?.score ?: 0) > 0) dialog.value = Dialog2048.ConfirmNew else newGame()
    }

    fun newGame() {
        dialog.value = Dialog2048.None
        val g = Game2048.new()
        game.value = g
        viewModelScope.launch { scoreRepo.saveGame2048(g) }
    }

    /** "Keep going" after reaching 2048. */
    fun dismissDialog() { dialog.value = Dialog2048.None }

    fun dismissTip() { viewModelScope.launch { settingsRepo.markTipSeen(TIP_KEY) } }

    private fun buzz(pattern: LongArray) {
        if (settings.value.haptics) _events.trySend(GameEvent.Buzz(pattern))
    }

    companion object { const val TIP_KEY = "g2048" }
}
