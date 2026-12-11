package com.tinytrio.games.ui.tictactoe

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tinytrio.games.domain.GameResult
import com.tinytrio.games.domain.Mark
import com.tinytrio.games.ui.common.ArcadeIcons
import com.tinytrio.games.ui.common.ConfettiOverlay
import com.tinytrio.games.ui.common.GameEvent
import com.tinytrio.games.ui.common.GamePanes
import com.tinytrio.games.ui.common.Haptics
import com.tinytrio.games.ui.components.ArcadeScreen
import com.tinytrio.games.ui.components.ArcadeTipCard
import com.tinytrio.games.ui.components.Buddy
import com.tinytrio.games.ui.components.ChunkyButton
import com.tinytrio.games.ui.components.ChunkySurface
import com.tinytrio.games.ui.components.MascotStyle
import com.tinytrio.games.ui.components.ResultDialog
import com.tinytrio.games.ui.components.ResultStat
import com.tinytrio.games.ui.components.SegmentedSelector
import com.tinytrio.games.ui.components.TopBar
import com.tinytrio.games.ui.components.TopBarTitle
import com.tinytrio.games.ui.theme.Fredoka
import com.tinytrio.games.ui.theme.Nunito
import com.tinytrio.games.ui.theme.NightArcade as C

private const val HELP = "You are X. Tap an empty square, then the other player goes.\n" +
    "Get 3 in a row — across, down or corner to corner — to win."

private val XColor = C.Indigo
private val OColor = C.Coral
private val XLight = Color(0xFF8E91FF)
private val OLight = Color(0xFFFF9A8F)
private val WinFill = Color(0xFFFFE9B8)
private val CellShadow = Color(0xFF1A1B4A)
private val FilledShadow = Color(0xFFB9BBE8)

@Composable
fun TicTacToeScreen(onBack: () -> Unit, viewModel: TicTacToeViewModel = hiltViewModel()) {
    val ui by viewModel.uiState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var showHelp by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val haptics = remember { Haptics(context) }
    LaunchedEffect(Unit) {
        viewModel.events.collect { e -> if (e is GameEvent.Buzz) haptics.buzz(*e.pattern) }
    }

    ArcadeScreen {
        Column(Modifier.fillMaxSize()) {
            TopBar(onBack = onBack, onHelp = { showHelp = true }) {
                TopBarTitle("Tic-Tac-Toe", "3 in a row wins", subtitleColor = OLight)
            }
            Box(Modifier.weight(1f)) {
                GamePanes(
                    header = {
                        if (settings.tips && TicTacToeViewModel.TIP_KEY !in settings.tipsSeen) {
                            ArcadeTipCard(
                                "How to play:",
                                "take turns tapping a square. The first to get 3 in a row (across, down or diagonal) wins.",
                                onClose = viewModel::dismissTip,
                            )
                        }
                        SegmentedSelector(
                            options = TttMode.entries.map { it.label },
                            selectedIndex = ui.mode.ordinal,
                            onSelect = { viewModel.selectMode(TttMode.entries[it]) },
                            selectedColor = C.Coral, selectedShadow = C.CoralDk,
                        )
                        Scoreboard(ui)
                    },
                    board = { pane ->
                        // Leave room for the turn message, draws line and the buttons around the board.
                        val boardSize = minOf(400.dp, pane.width, pane.height - 190.dp)
                            .coerceAtLeast(if (pane.landscape) 160.dp else 240.dp)
                        Column(Modifier.width(boardSize), horizontalAlignment = Alignment.CenterHorizontally) {
                            TurnMessage(ui)
                            Board(ui, onClick = viewModel::onCellClick)
                            Text(
                                "Draws: ${ui.score.draws}", color = C.Muted,
                                modifier = Modifier.padding(top = 12.dp),
                                style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 13.sp),
                            )
                            Row(
                                Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 24.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                ChunkyButton(
                                    onClick = viewModel::undo, color = C.Surface, shadowColor = C.BgDeep,
                                    enabled = ui.canUndo, modifier = Modifier.weight(1f),
                                ) {
                                    Icon(ArcadeIcons.Undo, null, Modifier.size(18.dp))
                                    Text("Undo")
                                }
                                ChunkyButton(
                                    onClick = viewModel::newRound, color = C.Coral, shadowColor = C.CoralDk,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(ArcadeIcons.Restart, null, Modifier.size(18.dp))
                                    Text("New round")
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
            title = "Tic-Tac-Toe", text = HELP, stars = null, stats = emptyList(),
            mainLabel = "Got it", onMain = { showHelp = false }, secondary = emptyList(), mainArrow = false,
            mascot = MascotStyle.Draw, mainColor = C.Indigo, mainShadow = C.IndigoDk,
        )
    }
    val result = ui.result
    if (ui.showResult && result != null) {
        RoundResultDialog(
            ui = ui, result = result,
            onPlayAgain = viewModel::newRound,
            onHome = { viewModel.dismissResult(); onBack() },
        )
    }
}

/** The result sheet: "You win!" / "Bot wins!" / "It's a draw!" (or the 2-player wording). */
@Composable
private fun RoundResultDialog(ui: TttUiState, result: GameResult, onPlayAgain: () -> Unit, onHome: () -> Unit) {
    val pvp = !ui.mode.vsPhone
    val winner = (result as? GameResult.Win)?.mark
    val youWin = !pvp && winner == Mark.X
    val botWin = !pvp && winner == Mark.O

    val title = when {
        winner == null -> "It's a draw!"
        youWin -> "You win!"
        pvp -> "Player ${winner.name} wins!"
        else -> "Bot wins!"
    }
    val text = when {
        botWin -> "So close! Try again — you've got this."
        youWin -> if (ui.mode == TttMode.Hard) "You beat the Hard bot! +3 stars" else "+1 star"
        else -> ""
    }
    val mascot = when {
        winner == null -> MascotStyle.Draw
        botWin -> MascotStyle.SadCoral
        winner == Mark.O -> MascotStyle.Coral.copy(ink = C.AmberInk) // 2 players, O wins
        else -> MascotStyle.Happy
    }
    ResultDialog(
        title = title, text = text,
        stars = if (youWin) ui.starsEarned else null,
        stats = emptyList(),
        mainLabel = "Play again", onMain = onPlayAgain,
        secondary = listOf("Home" to onHome),
        mascot = mascot, mainColor = C.Coral, mainShadow = C.CoralDk,
    )
}

@Composable
private fun Scoreboard(ui: TttUiState) {
    val pvp = !ui.mode.vsPhone
    val turnX = !ui.game.isOver && ui.game.turn == Mark.X
    val turnO = !ui.game.isOver && ui.game.turn == Mark.O
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        PlayerCard(
            name = if (pvp) "Player · X" else "You · X", score = ui.score.wins, color = XColor,
            active = turnX, avatarOnRight = false, eyeW = 6.dp, eyeH = 8.dp, modifier = Modifier.weight(1f),
        )
        Text("VS", color = C.Muted, style = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 16.sp))
        PlayerCard(
            name = if (pvp) "Player · O" else "Bot · O", score = ui.score.losses, color = OColor,
            active = turnO, avatarOnRight = true, eyeW = 8.dp, eyeH = 4.dp, modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun PlayerCard(
    name: String, score: Int, color: Color, active: Boolean, avatarOnRight: Boolean,
    eyeW: Dp, eyeH: Dp, modifier: Modifier,
) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier.clip(shape).background(C.Surface).border(3.dp, if (active) color else Color.Transparent, shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp, if (avatarOnRight) Alignment.End else Alignment.Start),
    ) {
        val avatar = @Composable { Buddy(42.dp, color, cornerRadius = 13.dp, eyeWidth = eyeW, eyeHeight = eyeH) }
        val labels = @Composable {
            Column(horizontalAlignment = if (avatarOnRight) Alignment.End else Alignment.Start) {
                Text(name, color = C.Muted, maxLines = 1, style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp))
                Text("$score", color = Color.White, style = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 26.sp))
            }
        }
        if (avatarOnRight) { labels(); avatar() } else { avatar(); labels() }
    }
}

/** "Your turn — place your X" / "Bot is thinking…" / "Player X's turn"; empty once the round is over. */
@Composable
private fun TurnMessage(ui: TttUiState) {
    val g = ui.game
    val text: AnnotatedString = buildAnnotatedString {
        if (g.isOver) return@buildAnnotatedString
        fun tint(c: Color, s: String) = withStyle(SpanStyle(color = c)) { append(s) }
        if (!ui.mode.vsPhone) {
            append("Player "); tint(if (g.turn == Mark.X) XLight else OLight, g.turn.name); append("'s turn")
        } else if (g.turn == Mark.O) {
            tint(OLight, "Bot is thinking…")
        } else {
            append("Your turn "); tint(XLight, "— place your X")
        }
    }
    Box(Modifier.fillMaxWidth().defaultMinSize(minHeight = 40.dp).padding(top = 6.dp), contentAlignment = Alignment.Center) {
        Text(
            text, color = Color.White, textAlign = TextAlign.Center,
            style = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 18.sp),
        )
    }
}

@Composable
private fun Board(ui: TttUiState, onClick: (Int) -> Unit) {
    val win = (ui.game.result as? GameResult.Win)?.line.orEmpty()
    val shape = RoundedCornerShape(28.dp)
    Column(
        Modifier.fillMaxWidth().padding(top = 8.dp).clip(shape).background(C.Surface).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        for (r in 0 until 3) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                for (c in 0 until 3) {
                    val i = r * 3 + c
                    val mark = ui.game.board[i]
                    Cell(
                        mark = mark, animate = i == ui.lastMove, winning = i in win,
                        enabled = mark == null && !ui.game.isOver && !ui.busy &&
                            (!ui.mode.vsPhone || ui.game.turn == Mark.X),
                        label = if (mark != null) "Square ${i + 1}, ${mark.name}" else "Empty square ${i + 1}",
                        onClick = { onClick(i) },
                        modifier = Modifier.weight(1f).aspectRatio(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun Cell(mark: Mark?, animate: Boolean, winning: Boolean, enabled: Boolean, label: String, onClick: () -> Unit, modifier: Modifier) {
    val shape = RoundedCornerShape(20.dp)
    ChunkySurface(
        color = when { winning -> WinFill; mark != null -> Color.White; else -> C.Surface2 },
        shadowColor = when { winning -> C.AmberDk; mark != null -> FilledShadow; else -> CellShadow },
        shape = shape,
        shadowOffset = 5.dp,
        onClick = onClick,
        enabled = enabled,
        contentAlignment = Alignment.Center,
        modifier = modifier.semantics { contentDescription = label },
    ) {
        if (mark != null) MarkDrawing(mark, animate, Modifier.fillMaxSize(.52f))
    }
}

/**
 * X (indigo) and O (coral), drawn in the HTML's 24×24 box with stroke width 3.6. The newest mark draws itself
 * in 0.28s; older marks are already complete.
 */
@Composable
private fun MarkDrawing(mark: Mark, animate: Boolean, modifier: Modifier) {
    val progress = remember(mark) { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(mark, animate) {
        if (animate) progress.animateTo(1f, tween(280, easing = LinearEasing))
    }
    Canvas(modifier.aspectRatio(1f)) {
        val u = size.width / 24f
        val p = progress.value
        if (mark == Mark.X) {
            // The two strokes of "M6 6l12 12M18 6L6 18" are drawn one after the other.
            fun stroke(x1: Float, y1: Float, x2: Float, y2: Float, t: Float) {
                if (t <= 0f) return
                drawLine(
                    XColor, Offset(x1 * u, y1 * u), Offset((x1 + (x2 - x1) * t) * u, (y1 + (y2 - y1) * t) * u),
                    strokeWidth = 3.6f * u, cap = StrokeCap.Round,
                )
            }
            stroke(6f, 6f, 18f, 18f, (p * 2f).coerceAtMost(1f))
            stroke(18f, 6f, 6f, 18f, (p * 2f - 1f).coerceAtLeast(0f))
        } else if (p > 0f) {
            drawArc(
                OColor, startAngle = 0f, sweepAngle = 360f * p, useCenter = false,
                topLeft = Offset(5 * u, 5 * u), size = Size(14 * u, 14 * u), style = Stroke(width = 3.6f * u),
            )
        }
    }
}
