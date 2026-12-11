package com.tinytrio.games.ui.game2048

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tinytrio.games.domain.Direction
import com.tinytrio.games.domain.Game2048
import com.tinytrio.games.ui.common.ArcadeIcons
import com.tinytrio.games.ui.common.ConfettiOverlay
import com.tinytrio.games.ui.common.GameEvent
import com.tinytrio.games.ui.common.GamePanes
import com.tinytrio.games.ui.common.Haptics
import com.tinytrio.games.ui.components.ArcadeProgressBar
import com.tinytrio.games.ui.components.ArcadeScreen
import com.tinytrio.games.ui.components.ArcadeTipCard
import com.tinytrio.games.ui.components.ChunkyButton
import com.tinytrio.games.ui.components.MascotStyle
import com.tinytrio.games.ui.components.ResultDialog
import com.tinytrio.games.ui.components.ResultStat
import com.tinytrio.games.ui.components.StatCard
import com.tinytrio.games.ui.components.TopBar
import com.tinytrio.games.ui.components.solidShadow
import com.tinytrio.games.ui.theme.Fredoka
import com.tinytrio.games.ui.theme.Nunito
import com.tinytrio.games.ui.theme.NightArcade as C
import java.text.NumberFormat
import kotlin.math.abs
import kotlin.math.roundToInt

private const val HELP = "Swipe any direction (or use the arrow keys). All tiles slide.\n" +
    "Two tiles with the same number join: 2+2 → 4, 4+4 → 8…\n" +
    "A new tile appears after every move. Reach 2048!"

private class TileColor(val bg: Color, val shadow: Color, val text: Color)

private fun tile(bg: Long, shadow: Long, text: Long) = TileColor(Color(bg), Color(shadow), Color(text))

/** [background, bottom shadow, text] per tile, from the HTML's colour table `C`. */
private val TileColors: Map<Int, TileColor> = mapOf(
    2 to tile(0xFFFFFFFF, 0xFFB9BBE8, 0xFF3B3FC0),
    4 to tile(0xFFDADBFF, 0xFFA9ACE0, 0xFF3B3FC0),
    8 to tile(0xFF8E91FF, 0xFF5B5FEF, 0xFFFFFFFF),
    16 to tile(0xFF5B5FEF, 0xFF3B3FC0, 0xFFFFFFFF),
    32 to tile(0xFFFF9A8F, 0xFFD2483A, 0xFFFFFFFF),
    64 to tile(0xFFFF6B5B, 0xFFD2483A, 0xFFFFFFFF),
    128 to tile(0xFF7FE0CB, 0xFF14B89A, 0xFF0A3D33),
    256 to tile(0xFF14B89A, 0xFF0C8A73, 0xFFFFFFFF),
    512 to tile(0xFFFFB938, 0xFFD9921A, 0xFF2A1E00),
    1024 to tile(0xFFFF9A3C, 0xFFC9701F, 0xFF2A1E00),
    2048 to tile(0xFFFFD84D, 0xFFD9A91A, 0xFF2A1E00),
)
private val BigTile = tile(0xFFFFFFFF, 0xFFFFB938, 0xFF15163A)

private val CellShadow = Color(0xFF1A1B4A)
/** Shortest drag that counts as a swipe (was 24dp in 1.0.0). */
private val SwipeMinDistance = 12.dp

/** A drag within roughly 30° of 45° is a diagonal and is ignored. */
private const val DiagonalRatio = 0.6f

/** The swipe direction for a drag of ([dx], [dy]) pixels, or null if it is too short or diagonal. */
internal fun swipeDirection(dx: Float, dy: Float, minDistance: Float): Direction? {
    val ax = abs(dx); val ay = abs(dy)
    val major = maxOf(ax, ay)
    if (major < minDistance || minOf(ax, ay) > major * DiagonalRatio) return null
    return if (ax > ay) (if (dx < 0) Direction.Left else Direction.Right)
    else (if (dy < 0) Direction.Up else Direction.Down)
}

private val BoardPadding = 12.dp
private val TileGap = 10.dp

@Composable
fun Game2048Screen(onBack: () -> Unit, viewModel: Game2048ViewModel = hiltViewModel()) {
    val ui by viewModel.uiState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var showHelp by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val haptics = remember { Haptics(context) }
    val number = remember { NumberFormat.getIntegerInstance() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { e -> if (e is GameEvent.Buzz) haptics.buzz(*e.pattern) }
    }
    val game = ui.game

    ArcadeScreen {
        Column(Modifier.fillMaxSize()) {
            TopBar(onBack = onBack, onHelp = { showHelp = true }) {
                Text(
                    "2048", color = Color.White,
                    style = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.Bold, fontSize = 26.sp, letterSpacing = 1.sp),
                )
            }
            Box(Modifier.weight(1f)) {
                GamePanes(
                    header = {
                        if (settings.tips && Game2048ViewModel.TIP_KEY !in settings.tipsSeen) {
                            ArcadeTipCard(
                                "How to play:",
                                "swipe to slide all tiles. Two same numbers touch → they join. Make 2048!",
                                onClose = viewModel::dismissTip,
                            )
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatCard(
                                "Score", number.format(game?.score ?: 0), Modifier.weight(1f),
                                valueSize = 28, cornerRadius = 18.dp, centered = false,
                            )
                            StatCard(
                                "Best", number.format(ui.best), Modifier.weight(1f),
                                color = C.Teal, shadowColor = C.TealDk, labelColor = Color(0xFF0A3D33),
                                valueSize = 28, cornerRadius = 18.dp, centered = false,
                            )
                        }
                        if (game != null) GoalRow(game)
                    },
                    board = { pane ->
                        if (game != null) {
                            // Leave room for the hint line and the two buttons under the board.
                            val boardSize = minOf(400.dp, pane.width, pane.height - 130.dp)
                                .coerceAtLeast(if (pane.landscape) 160.dp else 240.dp)
                            Column(Modifier.width(boardSize), horizontalAlignment = Alignment.CenterHorizontally) {
                                Board(game, boardSize, onSwipe = viewModel::swipe)
                                Row(
                                    Modifier.padding(top = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(ArcadeIcons.Swipe, null, Modifier.size(18.dp), tint = C.Muted)
                                    Text(
                                        "Swipe to join matching numbers", color = C.Muted,
                                        style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp),
                                    )
                                }
                                Row(
                                    Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 24.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    ChunkyButton(
                                        onClick = viewModel::undo, color = C.Surface, shadowColor = C.BgDeep,
                                        enabled = game.canUndo, modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(ArcadeIcons.Undo, null, Modifier.size(18.dp))
                                        Text("Undo")
                                    }
                                    ChunkyButton(
                                        onClick = viewModel::requestNewGame, color = C.Teal, shadowColor = C.TealDk,
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(ArcadeIcons.Restart, null, Modifier.size(18.dp))
                                        Text("New game")
                                    }
                                }
                            }
                        }
                    },
                )
            }
        }
        ConfettiOverlay(ui.confettiBurst)
    }

    if (showHelp) {
        ResultDialog(
            title = "2048", text = HELP, stars = null, stats = emptyList(),
            mainLabel = "Got it", onMain = { showHelp = false }, secondary = emptyList(),
            mascot = MascotStyle.Draw, mainColor = C.Indigo, mainShadow = C.IndigoDk, mainArrow = false,
        )
    }
    val scoreStats = listOf(
        ResultStat("Score", number.format(game?.score ?: 0)),
        ResultStat("Best", number.format(ui.best)),
    )
    when (ui.dialog) {
        Dialog2048.Won -> ResultDialog(
            title = "You made 2048!",
            text = "Incredible! +${Game2048.WIN_STARS} stars. Keep going for a higher score?",
            stars = 3, stats = scoreStats,
            mainLabel = "Keep going", onMain = viewModel::dismissDialog,
            secondary = listOf("New game" to viewModel::newGame, "Home" to onBack),
        )
        Dialog2048.GameOver -> {
            val stars = ui.overStars
            ResultDialog(
                title = "No more moves",
                text = "Biggest tile: ${game?.maxTile ?: 0}",
                stars = stars.takeIf { it > 0 }, stats = scoreStats,
                mainLabel = "New game", onMain = viewModel::newGame,
                secondary = listOf("Undo" to viewModel::undo, "Home" to onBack),
                mascot = if (stars > 0) MascotStyle.Happy else MascotStyle.Draw,
            )
        }
        Dialog2048.ConfirmNew -> ResultDialog(
            title = "New game?", text = "Your current game will be lost.", stars = null, stats = emptyList(),
            mainLabel = "Start new game", onMain = viewModel::newGame,
            secondary = listOf("Cancel" to viewModel::dismissDialog),
            mascot = MascotStyle.Teal, mainArrow = false,
        )
        Dialog2048.None -> Unit
    }
}

/** "Goal" label, amber bar (log2 of the biggest tile / 11) and e.g. "512 → 2048". */
@Composable
private fun GoalRow(game: Game2048) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        val style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
        Text("Goal", color = C.Muted, style = style)
        ArcadeProgressBar(game.goalFraction, C.Amber, Modifier.weight(1f), height = 10.dp)
        Text("${game.maxTile} → 2048", color = Color.White, style = style)
    }
}

@Composable
private fun Board(game: Game2048, size: Dp, onSwipe: (Direction) -> Unit) {
    val focus = remember { FocusRequester() }
    val latestSwipe by rememberUpdatedState(onSwipe)
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    val threshold = with(LocalDensity.current) { SwipeMinDistance.toPx() }
    val fontScale = LocalDensity.current.fontScale
    val shape = RoundedCornerShape(28.dp)

    Box(
        Modifier
            .size(size)
            .clip(shape)
            .background(C.Surface)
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
                        swipeDirection(dx, dy, threshold)?.let { latestSwipe(it) }
                    },
                )
            }
            .semantics { contentDescription = "2048 board. Swipe to move tiles." },
    ) {
        val cell = (size - BoardPadding * 2 - TileGap * 3) / 4
        for (r in 0 until 4) for (c in 0 until 4) {
            val i = r * 4 + c
            val offX = BoardPadding + (cell + TileGap) * c
            val offY = BoardPadding + (cell + TileGap) * r
            val cellShape = RoundedCornerShape(16.dp)
            Box(
                Modifier.padding(start = offX, top = offY).size(cell)
                    .solidShadow(CellShadow, 4.dp, cellShape).clip(cellShape).background(C.Surface2),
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

/** One tile: its colour with a darker bottom shadow; pops in when new and pulses when merged. */
@Composable
private fun Tile(value: Int, isNew: Boolean, isMerged: Boolean, step: Int, boardSize: Dp, fontScale: Float) {
    val colors = TileColors[value] ?: BigTile
    val scale = remember { Animatable(1f) }
    LaunchedEffect(step, isNew, isMerged) {
        when {
            isNew -> { scale.snapTo(0f); scale.animateTo(1f, tween(180)) }
            isMerged -> { scale.snapTo(1f); scale.animateTo(1.15f, tween(100)); scale.animateTo(1f, tween(100)) }
            else -> scale.snapTo(1f)
        }
    }
    val digits = value.toString().length
    // The HTML: font = board width / 8.5 (1–2 digits), / 10.5 (3 digits), / 13 (4+ digits).
    val divisor = if (digits <= 2) 8.5f else if (digits == 3) 10.5f else 13f
    val shape = RoundedCornerShape(16.dp)
    Box(
        Modifier.fillMaxSize().scale(scale.value)
            .solidShadow(colors.shadow, 4.dp, shape).clip(shape).background(colors.bg)
            .semantics { contentDescription = "Tile $value" },
        contentAlignment = Alignment.Center,
    ) {
        // Sized from the board, not the system font scale, like the HTML.
        Text(
            value.toString(), color = colors.text, maxLines = 1, softWrap = false,
            style = TextStyle(
                fontFamily = Fredoka, fontWeight = FontWeight.Bold,
                fontSize = (boardSize.value / divisor / fontScale).roundToInt().sp,
            ),
        )
    }
}
