package com.official.tinytrio.ui.game2048

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.official.tinytrio.domain.Direction
import com.official.tinytrio.domain.Game2048
import com.official.tinytrio.ui.common.AppIcons
import com.official.tinytrio.ui.common.ConfettiOverlay
import com.official.tinytrio.ui.common.EmojiDialog
import com.official.tinytrio.ui.common.GameEvent
import com.official.tinytrio.ui.common.GamePanes
import com.official.tinytrio.ui.common.Haptics
import com.official.tinytrio.ui.common.Stat
import com.official.tinytrio.ui.common.TipCard
import java.text.NumberFormat
import kotlin.math.abs

private const val TIP = "**How to play:** Swipe up, down, left or right. All tiles slide. Two tiles with the **same number** join into one. Make a 2048 tile!"
private const val HELP = "**Swipe** in any direction (or use arrow keys). Every tile slides that way.\n\nWhen two tiles with the **same number** touch, they join: 2+2 → 4, 4+4 → 8…\n\nA new tile appears after each move. Reach **2048** to win. The game ends when the board is full."

/** [background, text] per tile value, from the HTML. */
private val TileColors: Map<Int, Pair<Color, Color>> = mapOf(
    2 to (0xFFE8F0FE to 0xFF174EA6), 4 to (0xFFD2E3FC to 0xFF174EA6), 8 to (0xFFAECBFA to 0xFF0B3D91),
    16 to (0xFF8AB4F8 to 0xFF0B3D91), 32 to (0xFF669DF6 to 0xFFFFFFFF), 64 to (0xFF4285F4 to 0xFFFFFFFF),
    128 to (0xFF81C995 to 0xFF0D3B1E), 256 to (0xFF5BB974 to 0xFFFFFFFF), 512 to (0xFF34A853 to 0xFFFFFFFF),
    1024 to (0xFFFDD663 to 0xFF3C2A00), 2048 to (0xFFFBBC04 to 0xFF3C2A00),
).mapValues { Color(it.value.first) to Color(it.value.second) }
private val BigTile = Color(0xFFEA4335) to Color.White

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Game2048Screen(onBack: () -> Unit, viewModel: Game2048ViewModel = hiltViewModel()) {
    val ui by viewModel.uiState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var showHelp by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val haptics = remember { Haptics(context) }
    val snackbar = remember { SnackbarHostState() }
    val number = remember { NumberFormat.getIntegerInstance() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { e ->
            when (e) {
                is GameEvent.Buzz -> haptics.buzz(*e.pattern)
                is GameEvent.Snack -> { snackbar.currentSnackbarData?.dismiss(); snackbar.showSnackbar(e.message) }
            }
        }
    }
    val game = ui.game

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbar) },
            topBar = {
                TopAppBar(
                    title = { Text("2048") },
                    navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
                    actions = {
                        IconButton(onClick = { showHelp = true }) { Icon(AppIcons.Help, "How to play") }
                        IconButton(onClick = viewModel::undo) {
                            Icon(AppIcons.Undo, "Undo", Modifier.alpha(if (game?.canUndo == true) 1f else .38f))
                        }
                        IconButton(onClick = viewModel::requestNewGame) { Icon(Icons.Filled.Refresh, "New game") }
                    },
                )
            },
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                GamePanes(
                    header = {
                        if (settings.tips && Game2048ViewModel.TIP_KEY !in settings.tipsSeen) {
                            TipCard(TIP, onClose = viewModel::dismissTip)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Stat("Score", number.format(game?.score ?: 0), Modifier.weight(1f))
                            Stat("Best", number.format(ui.best), Modifier.weight(1f), highlight = true)
                        }
                    },
                    board = { pane ->
                        if (game != null) {
                            val boardSize = minOf(400.dp, pane.width, pane.height).coerceAtLeast(if (pane.landscape) 160.dp else 240.dp)
                            Board(game, boardSize, onSwipe = viewModel::swipe)
                        }
                    },
                )
            }
        }
        ConfettiOverlay(ui.confettiBurst)
    }

    if (showHelp) {
        EmojiDialog("🔢", "2048", HELP, confirmLabel = "Got it", onConfirm = { showHelp = false }, onDismissRequest = { showHelp = false })
    }
    when (ui.dialog) {
        Dialog2048.Won -> EmojiDialog(
            "🏆", "You made 2048!", "Amazing! Keep going for a higher score?",
            confirmLabel = "Keep going", onConfirm = viewModel::dismissDialog,
            dismissLabel = "New game", onDismissAction = viewModel::newGame, dismissible = false,
        )
        Dialog2048.GameOver -> EmojiDialog(
            "🧩", "No more moves", "Your score: **${number.format(game?.score ?: 0)}**\nBest: ${number.format(ui.best)}",
            confirmLabel = "New game", onConfirm = viewModel::newGame,
            dismissLabel = "Undo", onDismissAction = viewModel::undo, dismissible = false,
        )
        Dialog2048.ConfirmNew -> EmojiDialog(
            "🔄", "Start a new game?", "Your current game will be lost.",
            confirmLabel = "New game", onConfirm = viewModel::newGame,
            dismissLabel = "Cancel", onDismissAction = viewModel::dismissDialog, onDismissRequest = viewModel::dismissDialog,
        )
        Dialog2048.None -> Unit
    }
}

@Composable
private fun Board(game: Game2048, size: Dp, onSwipe: (Direction) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val focus = remember { FocusRequester() }
    val latestSwipe by rememberUpdatedState(onSwipe)
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    val threshold = with(LocalDensity.current) { 24.dp.toPx() }
    val fontScale = LocalDensity.current.fontScale

    Box(
        Modifier
            .size(size)
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surfaceContainerHighest)
            .padding(8.dp)
            .focusRequester(focus).focusable()
            .onKeyEvent { e ->
                if (e.type != KeyEventType.KeyDown) return@onKeyEvent false
                val d = when (e.key) {
                    Key.DirectionLeft -> Direction.Left; Key.DirectionRight -> Direction.Right
                    Key.DirectionUp -> Direction.Up; Key.DirectionDown -> Direction.Down
                    else -> return@onKeyEvent false
                }
                latestSwipe(d); true
            }
            .pointerInput(threshold) {
                var dx = 0f; var dy = 0f
                detectDragGestures(
                    onDragStart = { dx = 0f; dy = 0f },
                    onDrag = { change, amount -> change.consume(); dx += amount.x; dy += amount.y },
                    onDragEnd = {
                        if (maxOf(abs(dx), abs(dy)) >= threshold) {
                            latestSwipe(if (abs(dx) > abs(dy)) (if (dx < 0) Direction.Left else Direction.Right)
                            else (if (dy < 0) Direction.Up else Direction.Down))
                        }
                    },
                )
            }
            .semantics { contentDescription = "2048 board. Swipe to move tiles." },
    ) {
        val cell = (size - 16.dp - 8.dp * 3) / 4
        for (r in 0 until 4) for (c in 0 until 4) {
            val i = r * 4 + c
            val offX = (cell + 8.dp) * c
            val offY = (cell + 8.dp) * r
            Box(
                Modifier.padding(start = offX, top = offY).size(cell)
                    .clip(RoundedCornerShape(12.dp)).background(colors.surfaceContainer),
            )
            val v = game.board[i]
            if (v != 0) {
                Box(Modifier.padding(start = offX, top = offY).size(cell)) {
                    Tile(v, isNew = i == game.spawned, isMerged = i in game.merged, step = game.step, boardSize = size, fontScale = fontScale)
                }
            }
        }
    }
}

@Composable
private fun Tile(value: Int, isNew: Boolean, isMerged: Boolean, step: Int, boardSize: Dp, fontScale: Float) {
    val (bg, fg) = TileColors[value] ?: BigTile
    val scale = remember { Animatable(1f) }
    // New tiles pop in from 0; merged tiles pulse to 1.15 and back (like the HTML keyframes).
    LaunchedEffect(step, isNew, isMerged) {
        when {
            isNew -> { scale.snapTo(0f); scale.animateTo(1f, tween(180)) }
            isMerged -> { scale.snapTo(1f); scale.animateTo(1.15f, tween(90)); scale.animateTo(1f, tween(90)) }
            else -> scale.snapTo(1f)
        }
    }
    val digits = value.toString().length
    val divisor = if (digits <= 2) 9f else if (digits == 3) 11f else 13.5f
    Box(
        Modifier.fillMaxSize().scale(scale.value).clip(RoundedCornerShape(12.dp)).background(bg)
            .semantics { contentDescription = "Tile $value" },
        contentAlignment = Alignment.Center,
    ) {
        // Sized from the board, not the font scale, like the HTML.
        Text(value.toString(), color = fg, fontWeight = FontWeight.Bold, fontSize = (boardSize.value / divisor / fontScale).sp, maxLines = 1)
    }
}
