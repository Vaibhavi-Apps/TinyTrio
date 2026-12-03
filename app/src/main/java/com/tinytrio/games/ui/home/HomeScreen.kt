package com.tinytrio.games.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tinytrio.games.data.BestScores
import com.tinytrio.games.domain.GameId
import com.tinytrio.games.ui.common.ArcadeIcons
import com.tinytrio.games.ui.components.ArcadeProgressBar
import com.tinytrio.games.ui.components.Buddy
import com.tinytrio.games.ui.components.ChunkyCard
import com.tinytrio.games.ui.components.ChunkySurface
import com.tinytrio.games.ui.components.MainTab
import com.tinytrio.games.ui.theme.Fredoka
import com.tinytrio.games.ui.theme.Nunito
import java.text.NumberFormat
import java.util.Calendar
import com.tinytrio.games.ui.theme.NightArcade as C

@Composable
fun HomeScreen(
    onOpenGame: (GameId) -> Unit,
    onTab: (MainTab) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val ui by viewModel.uiState.collectAsStateWithLifecycle()

    MainTabsScaffold(selected = MainTab.Play, onTab = onTab) {
        HomeTopBar(greeting = remember { greeting() }, stars = ui.progress.stars, streak = ui.progress.streak)
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 22.dp),
        ) {
            Header()
            DailyCard(ui.progress.daily.let { d ->
                DailyCardData(d.tag, d.challenge.text, d.fraction) { onOpenGame(d.challenge.game) }
            })
            PickAGame()
            Column(
                Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                GameCard(
                    color = C.Indigo, shadow = C.IndigoDk, name = "Memory Match",
                    sub = memorySub(ui.scores), art = { MemoryArt() },
                    onClick = { onOpenGame(GameId.Memory) },
                )
                GameCard(
                    color = C.Coral, shadow = C.CoralDk, name = "Tic-Tac-Toe",
                    sub = tttSub(ui.scores), art = { TttArt() },
                    onClick = { onOpenGame(GameId.TicTacToe) },
                )
                GameCard(
                    color = C.Teal, shadow = C.TealDk, name = "2048",
                    sub = g2048Sub(ui.scores), art = { Art2048() },
                    onClick = { onOpenGame(GameId.Game2048) },
                )
            }
        }
    }
}

private fun greeting(): String {
    val h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return if (h < 12) "Good morning" else if (h < 17) "Good afternoon" else "Good evening"
}

private fun memorySub(s: BestScores): String {
    val best = s.memoryBest.entries.minByOrNull { it.key.ordinal } ?: return "Find all the pairs"
    return "Best: ${best.value} moves · ${best.key.label}"
}

private fun tttSub(s: BestScores) =
    if (s.tttPlayed) "${s.ttt.wins} ${if (s.ttt.wins == 1) "win" else "wins"} · vs Phone or friend"
    else "vs Phone or a friend"

private fun g2048Sub(s: BestScores) =
    if (s.best2048 > 0) "Best score: ${NumberFormat.getIntegerInstance().format(s.best2048)}" else "Join the numbers"

// ---------------------------------------------------------------- top bar

@Composable
private fun HomeTopBar(greeting: String, stars: Int, streak: Int) {
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Buddy(size = 40.dp, color = C.Indigo, cornerRadius = 12.dp, shadowColor = C.IndigoDk, shadowOffset = 4.dp)
            Column {
                Text(greeting, color = C.Muted, style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 12.sp))
                Text("Player", color = Color.White, style = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 17.sp))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pill(ArcadeIcons.Star, C.Amber, stars, "Stars")
            Pill(ArcadeIcons.Flame, C.Coral, streak, "Day streak")
        }
    }
}

@Composable
private fun Pill(icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color, value: Int, description: String) {
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(C.Surface)
            .padding(horizontal = 12.dp, vertical = 7.dp)
            .semantics(mergeDescendants = true) { contentDescription = "$description: $value" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
        Text(value.toString(), color = Color.White, style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp))
    }
}

// ---------------------------------------------------------------- header with the three buddies

@Composable
private fun Header() {
    Column(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(150.dp, 92.dp).clearAndSetSemantics {}) {
            Buddy(
                size = 70.dp, color = C.Indigo, cornerRadius = 20.dp, shadowColor = C.IndigoDk, shadowOffset = 6.dp,
                eyeWidth = 10.dp, eyeHeight = 13.dp, eyeGap = 10.dp,
                modifier = Modifier.offset(6.dp, 18.dp),
            )
            Buddy(
                size = 48.dp, color = C.Coral, cornerRadius = 15.dp, shadowColor = C.CoralDk, shadowOffset = 5.dp,
                modifier = Modifier.offset(84.dp, 40.dp),
            )
            Buddy(
                size = 32.dp, color = C.Teal, cornerRadius = 10.dp, shadowColor = C.TealDk, shadowOffset = 4.dp,
                eyeWidth = 5.dp, eyeHeight = 6.dp, eyeGap = 5.dp,
                modifier = Modifier.offset(96.dp, 0.dp),
            )
        }
        Text(
            "Tiny Trio",
            color = Color.White,
            modifier = Modifier.padding(top = 12.dp),
            style = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.Bold, fontSize = 36.sp, letterSpacing = (-0.5).sp),
        )
        Text(
            "Three little games. Endless fun.",
            color = C.Muted,
            modifier = Modifier.padding(top = 2.dp),
            style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 14.sp),
        )
    }
}

// ---------------------------------------------------------------- daily challenge

private class DailyCardData(val tag: String, val text: String, val fraction: Float, val onClick: () -> Unit)

@Composable
private fun DailyCard(d: DailyCardData) {
    ChunkyCard(
        color = C.Amber,
        shadowColor = C.AmberDk,
        shadowOffset = 6.dp,
        onClick = d.onClick,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp).fillMaxWidth(),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    d.tag.uppercase(),
                    color = C.AmberInk,
                    style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp, letterSpacing = 1.sp),
                )
                Text(
                    d.text,
                    color = C.AmberInk,
                    modifier = Modifier.padding(top = 2.dp),
                    style = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 17.sp),
                )
                ArcadeProgressBar(
                    progress = d.fraction,
                    color = C.AmberInk,
                    trackColor = C.AmberInk.copy(alpha = 0.18f),
                    height = 8.dp,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            ChunkySurface(
                color = C.AmberInk,
                shadowColor = Color.Black,
                shape = RoundedCornerShape(16.dp),
                shadowOffset = 4.dp,
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(ArcadeIcons.Play, contentDescription = "Play today's challenge", tint = C.Amber, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun PickAGame() {
    Row(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("Pick a game", color = Color.White, style = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 19.sp))
        Text("3 games", color = C.Muted, style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 13.sp))
    }
}

// ---------------------------------------------------------------- game cards

@Composable
private fun GameCard(
    color: Color,
    shadow: Color,
    name: String,
    sub: String,
    art: @Composable () -> Unit,
    onClick: () -> Unit,
) {
    ChunkyCard(color = color, shadowColor = shadow, shadowOffset = 6.dp, onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(Modifier.size(58.dp).clearAndSetSemantics {}) { art() }
            Column(Modifier.weight(1f)) {
                Text(name, color = Color.White, style = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 19.sp))
                Text(
                    sub,
                    color = Color.White.copy(alpha = 0.85f),
                    style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 13.sp),
                )
            }
            Box(
                Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(ArcadeIcons.Play, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
    }
}

/** A grid of equal cells inside the 58dp art box. Cell = (colour, text colour, text). */
private class ArtCell(val bg: Color, val fg: Color = Color.White, val text: String = "")

@Composable
private fun ArtGrid(cols: Int, gap: Dp, cells: List<ArtCell>) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(gap)) {
        cells.chunked(cols).forEach { row ->
            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
                row.forEach { c ->
                    Box(
                        Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(7.dp)).background(c.bg),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (c.text.isNotEmpty()) {
                            Text(c.text, color = c.fg, style = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.Bold, fontSize = 13.sp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MemoryArt() = ArtGrid(
    2, 4.dp,
    listOf(ArtCell(Color.White), ArtCell(C.IndigoLt), ArtCell(C.IndigoLt), ArtCell(Color.White)),
)

@Composable
private fun TttArt() {
    val x = ArtCell(Color.White, C.Coral, "X")
    val e = ArtCell(Color.White.copy(alpha = 0.3f))
    val o = ArtCell(Color(0xFF2A1E5C), Color.White, "O")
    ArtGrid(3, 3.dp, listOf(x, e, e, e, x, o, e, e, x))
}

@Composable
private fun Art2048() = ArtGrid(
    2, 4.dp,
    listOf(
        ArtCell(Color.White, C.TealDk, "2"),
        ArtCell(Color(0xFFFFE9B8), Color(0xFF7A4E00), "4"),
        ArtCell(C.Amber, Color(0xFF3A2600), "8"),
        ArtCell(Color(0xFF0C6E5C), Color.White, "16"),
    ),
)
