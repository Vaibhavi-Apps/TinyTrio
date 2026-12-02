package com.official.tinytrio.ui.tictactoe

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.official.tinytrio.domain.GameResult
import com.official.tinytrio.domain.Mark
import com.official.tinytrio.ui.common.AppIcons
import com.official.tinytrio.ui.common.ConfettiOverlay
import com.official.tinytrio.ui.common.EmojiDialog
import com.official.tinytrio.ui.common.GameEvent
import com.official.tinytrio.ui.common.GamePanes
import com.official.tinytrio.ui.common.Haptics
import com.official.tinytrio.ui.common.Stat
import com.official.tinytrio.ui.common.TipCard

private const val TIP = "**How to play:** Take turns tapping a square. The first to get **3 in a row** (across, down or diagonal) wins."
private const val HELP = "You are ✕. Tap any empty square.\n\nThen ○ takes a turn.\n\nGet **3 of your marks in a line** — across, down or corner to corner — to win."

@OptIn(ExperimentalMaterial3Api::class)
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
    val pvp = !ui.mode.vsPhone

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Tic-Tac-Toe") },
                    navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
                    actions = {
                        IconButton(onClick = { showHelp = true }) { Icon(AppIcons.Help, "How to play") }
                        IconButton(onClick = viewModel::newRound) { Icon(Icons.Filled.Refresh, "New round") }
                    },
                )
            },
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                GamePanes(
                    header = {
                        if (settings.tips && TicTacToeViewModel.TIP_KEY !in settings.tipsSeen) {
                            TipCard(TIP, onClose = viewModel::dismissTip)
                        }
                        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                            TttMode.entries.forEachIndexed { i, mode ->
                                SegmentedButton(
                                    selected = mode == ui.mode,
                                    onClick = { viewModel.selectMode(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(i, TttMode.entries.size),
                                ) { Text(mode.label, fontSize = 13.sp, textAlign = TextAlign.Center, lineHeight = 16.sp) }
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Stat(if (pvp) "Player ✕" else "You (✕)", "${ui.score.wins}", Modifier.weight(1f))
                            Stat("Draws", "${ui.score.draws}", Modifier.weight(1f))
                            Stat(if (pvp) "Player ○" else "Phone (○)", "${ui.score.losses}", Modifier.weight(1f))
                        }
                    },
                    board = { pane ->
                        // Leave room for the status line (above) and the Play again button (below).
                        val boardSize = minOf(360.dp, pane.width, pane.height - 120.dp).coerceAtLeast(if (pane.landscape) 160.dp else 240.dp)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                statusText(ui),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 8.dp).height(24.dp),
                                maxLines = 1,
                            )
                            Board(ui, boardSize, onClick = viewModel::onCellClick)
                            FilledTonalButton(
                                onClick = viewModel::newRound,
                                enabled = ui.game.isOver,
                                modifier = Modifier.padding(top = 16.dp).alpha(if (ui.game.isOver) 1f else 0f),
                            ) {
                                Icon(Icons.Filled.Refresh, null, Modifier.size(18.dp))
                                Text("Play again", Modifier.padding(start = 8.dp))
                            }
                        }
                    },
                )
            }
        }
        ConfettiOverlay(ui.confettiBurst)
    }

    if (showHelp) {
        EmojiDialog("✕", "Tic-Tac-Toe", HELP, confirmLabel = "Got it", onConfirm = { showHelp = false },
            onDismissRequest = { showHelp = false })
    }
}

/** Same wording as the HTML's status line. */
@Composable
private fun statusText(ui: TttUiState): AnnotatedString {
    val pvp = !ui.mode.vsPhone
    fun name(m: Mark) = if (pvp) (if (m == Mark.X) "Player ✕" else "Player ○") else (if (m == Mark.X) "You" else "Phone")
    val g = ui.game
    return buildAnnotatedString {
        fun bold(s: String) = withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Color.Unspecified)) { append(s) }
        when (val r = g.result) {
            GameResult.Draw -> bold("It's a draw!")
            is GameResult.Win -> {
                bold("${name(r.mark)} ${if (!pvp && r.mark == Mark.X) "win" else "wins"}!")
                append(if (!pvp && r.mark == Mark.O) " Try again 💪" else " 🎉")
            }
            null -> if (!pvp) {
                if (g.turn == Mark.O) append("Phone is thinking…") else { bold("Your turn"); append(" (✕)") }
            } else { bold(name(g.turn)); append("'s turn") }
        }
    }
}

@Composable
private fun Board(ui: TttUiState, size: androidx.compose.ui.unit.Dp, onClick: (Int) -> Unit) {
    val win = (ui.game.result as? GameResult.Win)?.line.orEmpty()
    Column(Modifier.size(size), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (r in 0 until 3) {
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (c in 0 until 3) {
                    val i = r * 3 + c
                    Cell(
                        mark = ui.game.board[i],
                        animate = i == ui.lastMove,
                        highlighted = i in win,
                        enabled = ui.game.board[i] == null && !ui.game.isOver,
                        label = ui.game.board[i]?.name ?: "Empty square ${i + 1}",
                        onClick = { onClick(i) },
                        modifier = Modifier.weight(1f).fillMaxSize(),
                    )
                }
            }
        }
    }
}

@Composable
private fun Cell(mark: Mark?, animate: Boolean, highlighted: Boolean, enabled: Boolean, label: String, onClick: () -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier
            .clip(RoundedCornerShape(24.dp))
            .background(if (highlighted) colors.tertiaryContainer else colors.surfaceContainer)
            .clickable(enabled = enabled, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        if (mark != null) MarkDrawing(mark, animate, Modifier.fillMaxSize(.56f))
    }
}

/** ✕ and ○ drawn with an animated stroke, in a 100×100 box like the HTML's SVGs. */
@Composable
private fun MarkDrawing(mark: Mark, animate: Boolean, modifier: Modifier) {
    // Only the newest mark animates; older ones are drawn complete.
    val a = remember(mark) { Animatable(if (animate) 0f else 1f) }
    val b = remember(mark) { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(mark) {
        if (!animate) return@LaunchedEffect
        if (mark == Mark.X) {
            a.animateTo(1f, tween(250))
        } else a.animateTo(1f, tween(300))
    }
    LaunchedEffect(mark) {
        if (animate && mark == Mark.X) { kotlinx.coroutines.delay(120); b.animateTo(1f, tween(250)) }
    }
    val color = if (mark == Mark.X) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
    Canvas(modifier.aspectRatio(1f)) {
        val u = size.width / 100f
        val stroke = Stroke(width = 12 * u, cap = StrokeCap.Round)
        if (mark == Mark.X) {
            fun line(x1: Float, y1: Float, x2: Float, y2: Float, p: Float) {
                if (p <= 0f) return
                drawLine(color, Offset(x1 * u, y1 * u), Offset((x1 + (x2 - x1) * p) * u, (y1 + (y2 - y1) * p) * u), 12 * u, StrokeCap.Round)
            }
            line(22f, 22f, 78f, 78f, a.value)
            line(78f, 22f, 22f, 78f, b.value)
        } else if (a.value > 0f) {
            drawArc(color, 0f, 360f * a.value, false, Offset(20 * u, 20 * u), Size(60 * u, 60 * u), style = stroke)
        }
    }
}
