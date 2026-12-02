package com.official.tinytrio.ui.memory

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.Dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.official.tinytrio.domain.MemoryGame
import com.official.tinytrio.domain.MemoryLevel
import com.official.tinytrio.domain.formatTime
import com.official.tinytrio.ui.common.AppIcons
import com.official.tinytrio.ui.common.ConfettiOverlay
import com.official.tinytrio.ui.common.EmojiDialog
import com.official.tinytrio.ui.common.GameEvent
import com.official.tinytrio.ui.common.Stat
import com.official.tinytrio.ui.common.GamePanes
import com.official.tinytrio.ui.common.Haptics
import com.official.tinytrio.ui.common.TipCard

private const val TIP = "**How to play:** Tap a card to flip it, then tap another. Same picture? They stay open. Find all pairs with the fewest moves."
private const val HELP = "Tap a card to see its picture, then tap a second card.\n\nIf both pictures are the **same**, they stay open.\nIf not, they turn back over. Try to remember where they are!\n\nFind every pair to win."

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemoryScreen(onBack: () -> Unit, viewModel: MemoryViewModel = hiltViewModel()) {
    val ui by viewModel.uiState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var showHelp by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val haptics = remember { Haptics(context) }

    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { viewModel.onPause() }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onResume() }
    LaunchedEffect(Unit) {
        viewModel.events.collect { e -> if (e is GameEvent.Buzz) haptics.buzz(*e.pattern) }
    }

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Memory Match") },
                    navigationIcon = {
                        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
                    },
                    actions = {
                        IconButton(onClick = { showHelp = true }) { Icon(AppIcons.Help, "How to play") }
                        IconButton(onClick = viewModel::restart) { Icon(Icons.Filled.Refresh, "New game") }
                    },
                )
            },
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                val game = ui.game
                GamePanes(
                    header = {
                        if (settings.tips && MemoryViewModel.TIP_KEY !in settings.tipsSeen) {
                            TipCard(TIP, onClose = viewModel::dismissTip)
                        }
                        if (game != null) {
                            LevelPicker(game.level, viewModel::selectLevel)
                            StatsRow(game, ui.seconds, ui.best)
                        }
                    },
                    board = { pane ->
                        if (game != null) {
                            // Like the HTML's fit(): shrink the grid so it fits in the height we have.
                            val level = game.level
                            val byH = ((pane.height - 8.dp * (level.rows - 1)) / level.rows) * 0.75f * level.cols + 8.dp * (level.cols - 1)
                            val cap = minOf(if (level == MemoryLevel.Easy) 330.dp else 400.dp, pane.width)
                            val gridW = byH.coerceIn(if (pane.landscape) 150.dp else 220.dp, cap)
                            Box(Modifier.width(gridW)) { CardGrid(game, onFlip = viewModel::flip) }
                        }
                    },
                )
            }
        }
        ConfettiOverlay(ui.confettiBurst)
    }

    if (showHelp) {
        EmojiDialog("🃏", "Memory Match", HELP, confirmLabel = "Got it", onConfirm = { showHelp = false },
            onDismissRequest = { showHelp = false })
    }
    ui.win?.let { w ->
        EmojiDialog(
            emoji = "🎉",
            title = "You found them all!",
            text = "${w.moves} moves · ${formatTime(w.seconds)}\n" +
                if (w.isBest) "**New best score!**" else "Best: ${w.previousBest} moves",
            confirmLabel = "Play again",
            onConfirm = viewModel::restart,
            dismissLabel = "Home",
            onDismissAction = { viewModel.dismissWin(); onBack() },
            dismissible = false,
        )
    }
}

@Composable
private fun LevelPicker(selected: MemoryLevel, onSelect: (MemoryLevel) -> Unit) {
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        MemoryLevel.entries.forEachIndexed { i, level ->
            SegmentedButton(
                selected = level == selected,
                onClick = { onSelect(level) },
                shape = SegmentedButtonDefaults.itemShape(i, MemoryLevel.entries.size),
            ) { Text(level.label) }
        }
    }
}

@Composable
private fun StatsRow(game: MemoryGame, seconds: Int, best: Int?) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Stat("Moves", "${game.moves}", Modifier.weight(1f))
        Stat("Pairs", "${game.pairsFound}/${game.level.pairs}", Modifier.weight(1f))
        Stat("Time", formatTime(seconds), Modifier.weight(1f))
        Stat("Best", best?.toString() ?: "–", Modifier.weight(1f), highlight = true)
    }
}

@Composable
private fun CardGrid(game: MemoryGame, onFlip: (Int) -> Unit) {
    val cols = game.level.cols
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (r in 0 until game.level.rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (c in 0 until cols) {
                    val i = r * cols + c
                    MemoryCard(
                        emoji = game.deck[i],
                        faceUp = game.isFaceUp(i),
                        matched = i in game.matched,
                        onClick = { onFlip(i) },
                        modifier = Modifier.weight(1f).aspectRatio(3f / 4f),
                    )
                }
            }
        }
    }
}

private val FlipEasing = CubicBezierEasing(.2f, 0f, 0f, 1f)

@Composable
private fun MemoryCard(emoji: String, faceUp: Boolean, matched: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val rotation by animateFloatAsState(if (faceUp) 180f else 0f, tween(350, easing = FlipEasing), label = "flip")
    val pulse = remember { Animatable(1f) }
    LaunchedEffect(matched) {
        if (matched) { pulse.animateTo(1.08f, tween(200)); pulse.animateTo(1f, tween(200)) }
    }
    val colors = MaterialTheme.colorScheme
    val density = LocalDensity.current.density
    val showFront = rotation > 90f
    val shape = RoundedCornerShape(16.dp)
    val emojiSize = minOf(40f, androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp * 0.09f).sp

    Box(
        modifier
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
                scaleX = pulse.value; scaleY = pulse.value
            }
            .clip(shape)
            .clickable(onClick = onClick)
            .semantics { contentDescription = if (faceUp) "Card $emoji" else "Card" },
        contentAlignment = Alignment.Center,
    ) {
        if (!showFront) {
            val ring = colors.onPrimary.copy(alpha = .45f)
            Box(Modifier.fillMaxSize().drawBehind { drawRect(colors.primary) }, contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxWidth(.28f).aspectRatio(1f)) {
                    val sw = 3.dp.toPx()
                    drawCircle(ring, radius = (size.minDimension - sw) / 2, style = Stroke(sw))
                }
            }
        } else {
            val bg = if (matched) colors.tertiaryContainer else colors.surfaceContainerLowest
            Box(
                Modifier.fillMaxSize()
                    .graphicsLayer { rotationY = 180f } // un-mirror the face
                    .drawBehind { drawRect(bg) }
                    .then(if (matched) Modifier else Modifier.borderLine(colors.outlineVariant, shape)),
                contentAlignment = Alignment.Center,
            ) { Text(emoji, fontSize = emojiSize, textAlign = TextAlign.Center) }
        }
    }
}

private fun Modifier.borderLine(color: Color, shape: androidx.compose.ui.graphics.Shape) =
    this.then(Modifier.border(BorderStroke(1.dp, color), shape))
