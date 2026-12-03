package com.tinytrio.games.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tinytrio.games.domain.MemoryLevel
import com.tinytrio.games.ui.common.ArcadeIcons
import com.tinytrio.games.ui.components.ChunkyCard
import com.tinytrio.games.ui.components.ChunkySurface
import com.tinytrio.games.ui.components.MainTab
import com.tinytrio.games.ui.components.TopBar
import com.tinytrio.games.ui.components.TopBarTitle
import com.tinytrio.games.ui.theme.Fredoka
import com.tinytrio.games.ui.theme.Nunito
import java.text.NumberFormat
import com.tinytrio.games.ui.theme.NightArcade as C

@Composable
fun TrophiesScreen(onTab: (MainTab) -> Unit, viewModel: TrophiesViewModel = hiltViewModel()) {
    val ui by viewModel.uiState.collectAsStateWithLifecycle()
    val nf = NumberFormat.getIntegerInstance()
    val s = ui.scores
    val t = s.ttt

    MainTabsScaffold(selected = MainTab.Trophies, onTab = onTab) {
        TopBar { TopBarTitle("Trophies", "Your records") }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(top = 10.dp, bottom = 16.dp),
        ) {
            TrophyRow(C.Amber, C.AmberDk, "${ui.progress.stars} stars", "Earned from wins and daily challenges") {
                Icon(ArcadeIcons.Star, null, tint = C.AmberInk, modifier = Modifier.size(24.dp))
            }
            TrophyRow(C.Coral, C.CoralDk, "${ui.progress.streak} day streak", "Play every day to keep it going") {
                Icon(ArcadeIcons.Flame, null, tint = Color.White, modifier = Modifier.size(24.dp))
            }
            fun best(l: MemoryLevel) = s.memoryBest[l]?.toString() ?: "–"
            TrophyRow(
                C.Indigo, C.IndigoDk, "Memory Match",
                "Best moves — Easy ${best(MemoryLevel.Easy)} · Medium ${best(MemoryLevel.Medium)} · Hard ${best(MemoryLevel.Hard)}",
            ) { IconText("M", 18) }
            TrophyRow(
                C.Coral, C.CoralDk, "Tic-Tac-Toe",
                "${t.wins} ${if (t.wins == 1) "win" else "wins"} · ${t.draws} ${if (t.draws == 1) "draw" else "draws"} · " +
                    "${t.losses} ${if (t.losses == 1) "loss" else "losses"} vs Phone",
            ) { IconText("X", 18) }
            TrophyRow(
                C.Teal, C.TealDk, "2048",
                "Best score ${nf.format(s.best2048)} · Biggest tile ${if (s.biggestTile > 0) s.biggestTile.toString() else "–"}",
            ) { IconText("2048", 15) }
        }
    }
}

@Composable
private fun IconText(text: String, size: Int) =
    Text(text, color = Color.White, style = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = size.sp))

/** CSS `.trow`: surface card, 48dp coloured icon tile with its own solid shadow, title and muted line. */
@Composable
private fun TrophyRow(
    color: Color,
    shadow: Color,
    title: String,
    sub: String,
    icon: @Composable () -> Unit,
) {
    ChunkyCard(
        color = C.Surface,
        shadowColor = C.Surface,
        shadowOffset = 0.dp,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 12.dp).fillMaxWidth(),
    ) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            ChunkySurface(
                color = color, shadowColor = shadow, shadowOffset = 4.dp,
                shape = RoundedCornerShape(15.dp), contentAlignment = Alignment.Center,
                modifier = Modifier.size(48.dp),
            ) { icon() }
            Column(Modifier.weight(1f)) {
                Text(title, color = Color.White, style = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 17.sp))
                Text(sub, color = C.Muted, style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 13.sp))
            }
        }
    }
}
