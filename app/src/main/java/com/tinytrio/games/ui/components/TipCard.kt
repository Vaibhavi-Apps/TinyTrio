package com.tinytrio.games.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tinytrio.games.ui.common.ArcadeIcons
import com.tinytrio.games.ui.theme.Nunito
import com.tinytrio.games.ui.theme.NightArcade as C

/** CSS `.howto`: "**How to play:** …" with a close button. [boldLead] is shown in white, [text] in light lavender. */
@Composable
fun ArcadeTipCard(boldLead: String, text: String, onClose: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(C.Surface)
            .padding(start = 14.dp, top = 4.dp, bottom = 4.dp, end = 0.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold)) { append(boldLead) }
                append(" ")
                append(text)
            },
            color = Color(0xFFDADBFF),
            modifier = Modifier.weight(1f).padding(vertical = 8.dp),
            style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp),
        )
        Box(
            Modifier.size(48.dp).clickable(role = Role.Button, onClick = onClose),
            contentAlignment = Alignment.Center,
        ) {
            Icon(ArcadeIcons.Close, contentDescription = "Close tip", tint = C.Muted, modifier = Modifier.size(20.dp))
        }
    }
}
