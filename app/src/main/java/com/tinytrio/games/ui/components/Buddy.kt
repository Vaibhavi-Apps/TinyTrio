package com.tinytrio.games.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The mascot: a rounded square with two white rounded eyes (CSS `.buddy`).
 * Defaults are the CSS defaults (7×9 eyes, 6 gap); pass others for the bigger/smaller buddies.
 */
@Composable
fun Buddy(
    size: Dp,
    color: Color,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = size * 0.3f,
    shadowColor: Color? = null,
    shadowOffset: Dp = 4.dp,
    eyeWidth: Dp = 7.dp,
    eyeHeight: Dp = 9.dp,
    eyeGap: Dp = 6.dp,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Row(
        modifier = modifier
            .size(size)
            .let { if (shadowColor != null) it.solidShadow(shadowColor, shadowOffset, shape) else it }
            .clip(shape)
            .background(color),
        horizontalArrangement = Arrangement.spacedBy(eyeGap, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(2) {
            Box(Modifier.size(eyeWidth, eyeHeight).clip(RoundedCornerShape(5.dp)).background(Color.White))
        }
    }
}
