package com.tinytrio.games.ui.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tinytrio.games.data.Settings
import com.tinytrio.games.ui.components.ChunkyButton
import com.tinytrio.games.ui.components.ChunkySurface
import com.tinytrio.games.ui.components.LocalTapFeedback
import com.tinytrio.games.ui.theme.Fredoka
import com.tinytrio.games.ui.theme.Nunito
import com.tinytrio.games.ui.theme.NightArcade as C

/** The Settings sheet from the HTML: three switches and a Done button, on a dimmed scrim. */
@Composable
fun SettingsDialog(
    settings: Settings,
    onSound: (Boolean) -> Unit,
    onHaptics: (Boolean) -> Unit,
    onTips: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(C.Scrim)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss)
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            ChunkySurface(
                color = C.Surface,
                shadowColor = C.SheetShadow,
                shape = RoundedCornerShape(32.dp),
                shadowOffset = 8.dp,
                modifier = Modifier
                    .widthIn(max = 360.dp)
                    .fillMaxWidth()
                    // Swallow taps so they don't reach the scrim and close the sheet.
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
            ) {
                Column(Modifier.fillMaxWidth().padding(start = 22.dp, end = 22.dp, top = 24.dp, bottom = 22.dp)) {
                    Text(
                        "Settings",
                        color = Color.White,
                        modifier = Modifier.padding(bottom = 8.dp).align(Alignment.CenterHorizontally),
                        style = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.Bold, fontSize = 28.sp),
                    )
                    SwitchRow("Sounds", "Pops, flips and cheers", settings.sound, onSound)
                    SwitchRow("Vibration", "Little buzz on moves and wins", settings.haptics, onHaptics)
                    SwitchRow("Tips", "Show a How to play tip the first time you open a game", settings.tips, onTips)
                    ChunkyButton(
                        text = "Done",
                        onClick = onDismiss,
                        color = C.Indigo,
                        shadowColor = C.IndigoDk,
                        height = 58.dp,
                        cornerRadius = 18.dp,
                        shadowOffset = 6.dp,
                        textStyle = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 19.sp),
                        modifier = Modifier.padding(top = 20.dp),
                    )
                    Text(
                        "Tiny Trio works offline. No ads, no sign-in, no data collected.",
                        color = C.Muted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
                        style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 12.sp, lineHeight = 17.sp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SwitchRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val tap = LocalTapFeedback.current
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .toggleable(value = checked, role = Role.Switch, onValueChange = { tap(); onChange(it) })
                .heightIn(min = 48.dp)
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, color = Color.White, style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 16.sp))
                Text(subtitle, color = C.Muted, style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 13.sp))
            }
            ArcadeSwitch(checked)
        }
        HorizontalDivider(color = C.Line, thickness = 1.dp)
    }
}

/** CSS `.switch`: 52×32 track, 24dp thumb. Teal + white thumb when on. */
@Composable
private fun ArcadeSwitch(on: Boolean) {
    val track by animateColorAsState(if (on) C.Teal else C.Surface2, tween(200), label = "track")
    val thumb by animateColorAsState(if (on) Color.White else C.Muted, tween(200), label = "thumb")
    val x by animateDpAsState(if (on) 24.dp else 4.dp, tween(200), label = "thumbX")
    Box(Modifier.size(52.dp, 32.dp).clip(RoundedCornerShape(16.dp)).background(track)) {
        Box(Modifier.offset(x = x, y = 4.dp).size(24.dp).clip(CircleShape).background(thumb))
    }
}
