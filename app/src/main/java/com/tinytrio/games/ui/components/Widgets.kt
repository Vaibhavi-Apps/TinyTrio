package com.tinytrio.games.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tinytrio.games.ui.common.ArcadeIcons
import com.tinytrio.games.ui.theme.Fredoka
import com.tinytrio.games.ui.theme.Nunito
import com.tinytrio.games.ui.theme.NightArcade as C

/** Content never gets wider than this, centred on tablets and in landscape (CSS `.col`). */
val ContentMaxWidth = 440.dp

/** Full-screen night background with the centred 440dp column (CSS `.screen > .col`). */
@Composable
fun ArcadeScreen(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier.fillMaxSize().background(C.Bg), contentAlignment = Alignment.TopCenter) {
        Box(Modifier.widthIn(max = ContentMaxWidth).fillMaxHeight().fillMaxWidth()) { content() }
    }
}

/** CSS `.stat`: a small card with an uppercase label above a big Fredoka number. */
@Composable
fun StatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
    color: Color = if (highlight) C.Indigo else C.Surface,
    shadowColor: Color? = if (highlight) C.IndigoDk else null,
    labelColor: Color = if (highlight) Color(0xFFDADBFF) else C.Muted,
    valueColor: Color = Color.White,
    valueSize: Int = 24,
    cornerRadius: Dp = 16.dp,
    centered: Boolean = true,
) {
    ChunkySurface(
        color = color,
        shadowColor = shadowColor ?: color,
        shadowOffset = if (shadowColor != null) 4.dp else 0.dp,
        shape = RoundedCornerShape(cornerRadius),
        modifier = modifier,
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = if (centered) 6.dp else 14.dp, vertical = 10.dp),
            horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
        ) {
            Text(
                label.uppercase(),
                color = labelColor,
                style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp, letterSpacing = 0.5.sp),
            )
            Text(
                value,
                color = valueColor,
                maxLines = 1,
                style = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.Bold, fontSize = valueSize.sp),
            )
        }
    }
}

/**
 * CSS `.seg`: a pill with equal segments; the selected one is a coloured chunky block.
 * The caller adds the outer margin (the HTML uses 12dp top, 20dp sides).
 */
@Composable
fun SegmentedSelector(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    selectedColor: Color,
    selectedShadow: Color,
    modifier: Modifier = Modifier,
) {
    val tap = LocalTapFeedback.current
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(C.Surface)
            .padding(horizontal = 5.dp, vertical = 1.dp) // items are 48dp tall (touch size) with a 40dp look
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEachIndexed { i, label ->
            val selected = i == selectedIndex
            val shape = RoundedCornerShape(12.dp)
            Box(
                Modifier
                    .weight(1f)
                    .height(48.dp)
                    .selectable(selected = selected, role = Role.RadioButton, onClick = {
                        if (!selected) { tap(); onSelect(i) }
                    }),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .fillMaxWidth().height(40.dp)
                        .then(if (selected) Modifier.solidShadow(selectedShadow, 3.dp, shape) else Modifier)
                        .clip(shape)
                        .background(if (selected) selectedColor else Color.Transparent),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        label,
                        color = if (selected) Color.White else C.Muted,
                        style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp),
                    )
                }
            }
        }
    }
}

/** CSS `.bar`: rounded track with a rounded fill that animates (0.3s). */
@Composable
fun ArcadeProgressBar(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    height: Dp = 12.dp,
    trackColor: Color = C.Surface,
) {
    val p by animateFloatAsState(progress.coerceIn(0f, 1f), tween(300), label = "bar")
    val shape = RoundedCornerShape(height / 2)
    Box(modifier.fillMaxWidth().height(height).clip(shape).background(trackColor)) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(p).clip(shape).background(color))
    }
}

/** CSS `.sq`: the 44dp square chunky icon button used in the top bar. */
@Composable
fun SquareIconButton(icon: ImageVector, description: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    ChunkySurface(
        color = C.Surface,
        shadowColor = C.BgDeep,
        shape = RoundedCornerShape(14.dp),
        shadowOffset = 4.dp,
        onClick = onClick,
        contentAlignment = Alignment.Center,
        modifier = modifier.size(48.dp).semantics { contentDescription = description },
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
    }
}

/** Title + small uppercase subtitle, centred (CSS `.title`). */
@Composable
fun TopBarTitle(title: String, subtitle: String? = null, subtitleColor: Color = C.IndigoLt) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, color = Color.White, style = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 20.sp))
        if (subtitle != null) {
            Text(
                subtitle.uppercase(),
                color = subtitleColor,
                textAlign = TextAlign.Center,
                style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, letterSpacing = 1.sp),
            )
        }
    }
}

/**
 * CSS `.topbar`: square back button, centred title, square help button.
 * Pass null for [onBack] / [onHelp] to leave an empty 44dp slot (the Trophies screen does this).
 */
@Composable
fun TopBar(
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    onHelp: (() -> Unit)? = null,
    title: @Composable () -> Unit,
) {
    Row(
        modifier.fillMaxWidth().statusBarsPadding().padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) SquareIconButton(ArcadeIcons.Back, "Back", onBack) else Spacer(Modifier.width(48.dp))
        title()
        if (onHelp != null) SquareIconButton(ArcadeIcons.Help, "How to play", onHelp) else Spacer(Modifier.width(48.dp))
    }
}

enum class MainTab { Play, Trophies }

/** CSS `.tabs`: Play · Trophies · Settings. Settings is not a screen, it opens a dialog. */
@Composable
fun MainTabBar(selected: MainTab, onTab: (MainTab) -> Unit, onSettings: () -> Unit) {
    val tap = LocalTapFeedback.current
    Row(
        Modifier
            .fillMaxWidth()
            .background(C.Bar)
            .navigationBarsPadding()
            .padding(start = 24.dp, end = 24.dp, top = 10.dp, bottom = 18.dp),
        horizontalArrangement = Arrangement.SpaceAround,
    ) {
        TabItem(ArcadeIcons.TabPlay, "Play", selected == MainTab.Play) { tap(); onTab(MainTab.Play) }
        TabItem(ArcadeIcons.TabTrophy, "Trophies", selected == MainTab.Trophies) { tap(); onTab(MainTab.Trophies) }
        TabItem(ArcadeIcons.TabGear, "Settings", false) { tap(); onSettings() }
    }
}

@Composable
private fun TabItem(icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    val tint = if (selected) Color.White else C.Muted
    Column(
        Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) C.TabSelected else Color.Transparent)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .padding(horizontal = 18.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Text(label, color = tint, style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp))
    }
}
