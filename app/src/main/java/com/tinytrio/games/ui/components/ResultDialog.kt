package com.tinytrio.games.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tinytrio.games.ui.common.ArcadeIcons
import com.tinytrio.games.ui.theme.Fredoka
import com.tinytrio.games.ui.theme.Nunito
import com.tinytrio.games.ui.theme.NightArcade as C

/** One number in the result dialog, e.g. `Moves` / `12`. */
data class ResultStat(val label: String, val value: String, val valueColor: Color = Color.White)

/**
 * A simple version of the HTML's end-of-game sheet: mascot, stars, title, text, stats, a big main
 * button and a row of small buttons. It is polished in a later step.
 */
@Composable
fun ResultDialog(
    title: String,
    text: String,
    stars: Int?,
    stats: List<ResultStat>,
    mainLabel: String,
    onMain: () -> Unit,
    secondary: List<Pair<String, () -> Unit>>,
    mascot: MascotStyle = MascotStyle.Happy,
    mainColor: Color = C.Teal,
    mainShadow: Color = C.TealDk,
    mainArrow: Boolean = true,
) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false, dismissOnClickOutside = false,
            usePlatformDefaultWidth = false, decorFitsSystemWindows = false,
        ),
    ) {
        // CSS `.scrim` fades in (0.2s) and `.sheet` rises in (0.3s): from 40dp lower, 95% size, transparent.
        val shown = remember { Animatable(0f) }
        LaunchedEffect(Unit) { shown.animateTo(1f, tween(300, easing = CubicBezierEasing(.2f, 0f, 0f, 1f))) }
        val scrimAlpha = (shown.value * 1.5f).coerceAtMost(1f)
        Box(
            Modifier.fillMaxSize().background(C.Scrim.copy(alpha = C.Scrim.alpha * scrimAlpha)).padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
        Box(
            Modifier.padding(top = 44.dp).graphicsLayer {
                val p = shown.value
                translationY = (1f - p) * 40.dp.toPx()
                scaleX = .95f + .05f * p; scaleY = scaleX
                alpha = p
            },
        ) {
            Column(
                Modifier
                    .widthIn(max = 360.dp)
                    .fillMaxWidth()
                    .solidShadow(C.SheetShadow, 8.dp, RoundedCornerShape(32.dp))
                    .clip(RoundedCornerShape(32.dp))
                    .background(C.Surface)
                    .padding(start = 22.dp, end = 22.dp, top = 64.dp, bottom = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (stars != null) {
                    Row(
                        Modifier.semantics(mergeDescendants = true) { contentDescription = "$stars of 3 stars" },
                        horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom,
                    ) {
                        listOf(46 to 1, 62 to 2, 46 to 3).forEach { (size, n) ->
                            Icon(
                                ArcadeIcons.Star, contentDescription = null, modifier = Modifier.size(size.dp),
                                tint = if (stars >= n) C.Amber else Color(0xFF3A3C7A),
                            )
                        }
                    }
                }
                Text(
                    title, color = Color.White, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 10.dp),
                    style = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.Bold, fontSize = 34.sp),
                )
                Text(
                    text, color = C.Muted, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 6.dp),
                    style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 22.sp),
                )
                if (stats.isNotEmpty()) {
                    Row(Modifier.fillMaxWidth().padding(top = 18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        stats.forEach {
                            StatCard(it.label, it.value, Modifier.weight(1f), color = C.Bg, valueColor = it.valueColor)
                        }
                    }
                }
                ChunkyButton(
                    onClick = onMain, color = mainColor, shadowColor = mainShadow,
                    modifier = Modifier.padding(top = 20.dp).fillMaxWidth(), height = 58.dp,
                    textStyle = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 19.sp),
                ) {
                    Text(mainLabel)
                    if (mainArrow) Icon(ArcadeIcons.Arrow, contentDescription = null, modifier = Modifier.size(18.dp))
                }
                Row(Modifier.fillMaxWidth().padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    secondary.forEach { (label, action) ->
                        ChunkyButton(
                            label, action, color = C.Surface2, shadowColor = C.Bg, modifier = Modifier.weight(1f),
                            height = 50.dp, cornerRadius = 16.dp,
                            textStyle = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp),
                        )
                    }
                }
            }
            // The mascot sits half out of the top of the sheet.
            Box(Modifier.align(Alignment.TopCenter).offset(y = (-44).dp).clearAndSetSemantics {}) { DialogMascot(mascot) }
        }
        }
    }
}

/** The face on top of the dialog: its colours and whether it smiles or frowns. */
data class MascotStyle(val color: Color, val shadow: Color, val ink: Color, val sad: Boolean = false) {
    companion object {
        val Happy = MascotStyle(C.Amber, C.AmberDk, C.AmberInk)
        val Draw = MascotStyle(C.Indigo, C.IndigoDk, Color.White)
        val Coral = MascotStyle(C.Coral, C.CoralDk, Color.White)
        val SadCoral = Coral.copy(sad = true)
        val Teal = MascotStyle(C.Teal, C.TealDk, Color.White)
    }
}

@Composable
private fun DialogMascot(style: MascotStyle) {
    val shape = RoundedCornerShape(28.dp)
    Column(
        Modifier.size(96.dp).solidShadow(style.shadow, 7.dp, shape).clip(shape).background(style.color),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            repeat(2) { Box(Modifier.size(12.dp, 15.dp).clip(RoundedCornerShape(6.dp)).background(style.ink)) }
        }
        val mouth = if (style.sad) RoundedCornerShape(topStart = 13.dp, topEnd = 13.dp) else RoundedCornerShape(bottomStart = 13.dp, bottomEnd = 13.dp)
        Box(Modifier.size(26.dp, if (style.sad) 8.dp else 12.dp).clip(mouth).background(style.ink))
    }
}
