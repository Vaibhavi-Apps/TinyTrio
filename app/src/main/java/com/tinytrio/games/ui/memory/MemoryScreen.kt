package com.tinytrio.games.ui.memory

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tinytrio.games.domain.MemoryCard
import com.tinytrio.games.domain.MemoryGame
import com.tinytrio.games.domain.MemoryLevel
import com.tinytrio.games.domain.formatTime
import com.tinytrio.games.ui.common.ArcadeIcons
import com.tinytrio.games.ui.common.ConfettiOverlay
import com.tinytrio.games.ui.common.GameEvent
import com.tinytrio.games.ui.common.GamePanes
import com.tinytrio.games.ui.common.Haptics
import com.tinytrio.games.ui.components.ArcadeProgressBar
import com.tinytrio.games.ui.components.ArcadeScreen
import com.tinytrio.games.ui.components.ArcadeTipCard
import com.tinytrio.games.ui.components.ChunkyButton
import com.tinytrio.games.ui.components.ResultDialog
import com.tinytrio.games.ui.components.ResultStat
import com.tinytrio.games.ui.components.SegmentedSelector
import com.tinytrio.games.ui.components.StatCard
import com.tinytrio.games.ui.components.TopBar
import com.tinytrio.games.ui.components.TopBarTitle
import com.tinytrio.games.ui.components.solidShadow
import com.tinytrio.games.ui.theme.Fredoka
import com.tinytrio.games.ui.theme.Nunito
import com.tinytrio.games.ui.theme.NightArcade as C
import androidx.compose.ui.unit.sp

private const val HELP = "Tap a card to see its picture, then tap another.\n" +
    "Same picture? They stay open.\n" +
    "Different? They flip back — remember where they were!\n" +
    "Find every pair to win."

private val CardGap = 10.dp
private val CardShadow = 5.dp
private val ActionsHeight = 56.dp + 12.dp + 24.dp

@Composable
fun MemoryScreen(onBack: () -> Unit, viewModel: MemoryViewModel = hiltViewModel()) {
    val ui by viewModel.uiState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var showHelp by rememberSaveable { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val haptics = remember { Haptics(context) }

    // The timer stops when the app goes to the background and carries on when it comes back.
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { viewModel.onPause() }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onResume() }
    LaunchedEffect(Unit) {
        viewModel.events.collect { e -> if (e is GameEvent.Buzz) haptics.buzz(*e.pattern) }
    }

    val game = ui.game
    ArcadeScreen {
        Column(Modifier.fillMaxSize()) {
            TopBar(onBack = onBack, onHelp = { showHelp = true }) {
                TopBarTitle("Memory Match", game?.level?.label)
            }
            Box(Modifier.weight(1f)) {
                GamePanes(
                    header = {
                        if (settings.tips && MemoryViewModel.TIP_KEY !in settings.tipsSeen) {
                            ArcadeTipCard(
                                "How to play:",
                                "tap a card, then another. Same picture? They stay open. Find every pair!",
                                onClose = viewModel::dismissTip,
                            )
                        }
                        if (game != null) {
                            SegmentedSelector(
                                options = MemoryLevel.entries.map { it.label },
                                selectedIndex = game.level.ordinal,
                                onSelect = { viewModel.selectLevel(MemoryLevel.entries[it]) },
                                selectedColor = C.Indigo, selectedShadow = C.IndigoDk,
                            )
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                StatCard("Moves", "${game.moves}", Modifier.weight(1f))
                                StatCard("Time", formatTime(ui.seconds), Modifier.weight(1f))
                                StatCard("Best", ui.best?.toString() ?: "–", Modifier.weight(1f), highlight = true)
                            }
                            PairsProgress(game)
                        }
                    },
                    board = { pane ->
                        if (game != null) {
                            val level = game.level
                            // Like the HTML's fit(): shrink the grid until every row fits in the height we have.
                            val rowsH = pane.height - ActionsHeight - CardShadow
                            val byH = ((rowsH - CardGap * (level.rows - 1)) / level.rows) * 0.75f * level.cols +
                                CardGap * (level.cols - 1)
                            val cap = minOf(if (level == MemoryLevel.Easy) 340.dp else 440.dp, pane.width)
                            val gridW = byH.coerceIn(minOf(200.dp, cap), cap)
                            Column(Modifier.width(gridW)) {
                                CardGrid(game, onFlip = viewModel::flip)
                                Actions(game, onRestart = viewModel::restart, onHint = viewModel::hint)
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
            title = "Memory Match", text = HELP, stars = null, stats = emptyList(),
            mainLabel = "Got it", onMain = { showHelp = false }, secondary = emptyList(), mainArrow = false,
        )
    }
    ui.win?.let { w ->
        ResultDialog(
            title = listOf("Nice!", "Great job!", "Awesome!")[w.stars - 1],
            text = "You found all ${w.level.pairs} pairs." + if (w.isBest) " New personal best!" else "",
            stars = w.stars,
            stats = listOf(
                ResultStat("Moves", "${w.moves}"),
                ResultStat("Time", formatTime(w.seconds)),
                ResultStat("Stars", "+${w.stars}", C.Amber),
            ),
            mainLabel = if (w.level == MemoryLevel.Hard) "Play again" else "Next level",
            onMain = if (w.level == MemoryLevel.Hard) viewModel::restart else viewModel::nextLevel,
            secondary = listOf(
                "Play again" to viewModel::restart,
                "Home" to { viewModel.dismissWin(); onBack() },
            ),
        )
    }
}

@Composable
private fun PairsProgress(game: MemoryGame) {
    Column {
        Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            val style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
            Text("Pairs found", color = C.Muted, style = style)
            Text("${game.pairsFound} / ${game.level.pairs}", color = Color.White, style = style)
        }
        ArcadeProgressBar(game.pairsFound.toFloat() / game.level.pairs, C.Teal)
    }
}

@Composable
private fun Actions(game: MemoryGame, onRestart: () -> Unit, onHint: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 24.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ChunkyButton(
            onClick = onRestart, color = C.Surface, shadowColor = C.BgDeep, modifier = Modifier.weight(1f),
        ) {
            Icon(ArcadeIcons.Restart, contentDescription = null, modifier = Modifier.size(18.dp))
            Text("Restart")
        }
        ChunkyButton(
            onClick = onHint, color = C.Amber, shadowColor = C.AmberDk, contentColor = C.AmberInk,
            enabled = game.hintsLeft > 0 && !game.locked, modifier = Modifier.weight(1f),
        ) {
            Icon(ArcadeIcons.Bulb, contentDescription = null, modifier = Modifier.size(18.dp))
            Text("Hint · ${game.hintsLeft}")
        }
    }
}

@Composable
private fun CardGrid(game: MemoryGame, onFlip: (Int) -> Unit) {
    val cols = game.level.cols
    Column(Modifier.padding(top = 6.dp), verticalArrangement = Arrangement.spacedBy(CardGap)) {
        for (r in 0 until game.level.rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(CardGap)) {
                for (c in 0 until cols) {
                    val i = r * cols + c
                    MemoryCardView(
                        card = game.deck[i],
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
private val CardShape = RoundedCornerShape(18.dp)
private val FrontShadow = Color(0xFFB9BBE8)
private val MatchedFill = Color(0xFFDDF7F1)

/**
 * One card. It turns with `graphicsLayer { rotationY }` (0.35s): the back (indigo with a rounded outline
 * square) until it passes 90°, then the front (white, or mint with a teal outline once matched).
 */
@Composable
private fun MemoryCardView(card: MemoryCard, faceUp: Boolean, matched: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val rotation by animateFloatAsState(if (faceUp) 180f else 0f, tween(350, easing = FlipEasing), label = "flip")
    val pop = remember { Animatable(1f) }
    LaunchedEffect(matched) {
        if (matched) { pop.animateTo(1.08f, tween(200)); pop.animateTo(1f, tween(200)) }
    }
    val density = LocalDensity.current.density
    val showFront = rotation > 90f
    val name = card.shape.name.lowercase()

    Box(
        modifier
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
                scaleX = pop.value; scaleY = pop.value
            }
            .semantics {
                contentDescription = when {
                    matched -> "Matched card, $name"
                    faceUp -> "Card, $name"
                    else -> "Hidden card"
                }
            }
            .clickable(onClick = onClick, role = Role.Button),
    ) {
        if (!showFront) {
            Box(
                Modifier.fillMaxSize().solidShadow(C.IndigoDk, CardShadow, CardShape).clip(CardShape).background(C.Indigo),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier.fillMaxWidth(.32f).aspectRatio(1f)
                        .border(3.dp, Color.White.copy(alpha = .35f), RoundedCornerShape(10.dp)),
                )
            }
        } else {
            Box(
                Modifier.fillMaxSize()
                    .graphicsLayer { rotationY = 180f } // un-mirror the face
                    .solidShadow(if (matched) C.TealDk else FrontShadow, CardShadow, CardShape)
                    .clip(CardShape)
                    .background(if (matched) MatchedFill else Color.White)
                    .then(if (matched) Modifier.border(3.dp, C.Teal, CardShape) else Modifier),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    MemoryShapes.of(card.shape), contentDescription = null, tint = Color(card.color),
                    modifier = Modifier.fillMaxWidth(.46f).aspectRatio(1f),
                )
            }
        }
    }
}
