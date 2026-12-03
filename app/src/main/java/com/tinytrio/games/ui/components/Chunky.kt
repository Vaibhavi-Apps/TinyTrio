package com.tinytrio.games.ui.components

import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tinytrio.games.ui.theme.Fredoka

/** Called when a chunky element is pressed. MainActivity provides a vibration that follows the Settings switch. */
val LocalTapFeedback = staticCompositionLocalOf<() -> Unit> { {} }

/** CSS `.chunk:active` — the element drops 4dp and its shadow shrinks to 1dp. */
private val PressTravel = 4.dp
private val PressedShadow = 1.dp

/**
 * A solid (not blurred) darker block [offset] below the element, like CSS `box-shadow: 0 6px 0 colour`.
 * It is drawn outside the layout bounds, so leave room for it below.
 */
fun Modifier.solidShadow(color: Color, offset: Dp, shape: Shape): Modifier = drawBehind {
    val outline = shape.createOutline(size, layoutDirection, this)
    translate(top = offset.toPx()) { drawOutline(outline, color) }
}

/**
 * The base of every chunky thing: a coloured [shape] with a solid shadow block under it.
 * With [onClick] it presses down like a physical button and gives a haptic tap.
 */
@Composable
fun ChunkySurface(
    color: Color,
    shadowColor: Color,
    shape: Shape,
    modifier: Modifier = Modifier,
    shadowOffset: Dp = 6.dp,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    role: Role = Role.Button,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val feedback = LocalTapFeedback.current
    LaunchedEffect(pressed) { if (pressed) feedback() }

    val down = pressed && onClick != null && enabled
    val travel = animateDpAsState(if (down) PressTravel else 0.dp, tween(80), label = "chunkTravel")
    val shadow = animateDpAsState(if (down) PressedShadow else shadowOffset, tween(80), label = "chunkShadow")

    Box(
        modifier = modifier
            .graphicsLayer { translationY = travel.value.toPx() }
            .drawBehind {
                val outline = shape.createOutline(size, layoutDirection, this)
                translate(top = shadow.value.toPx()) { drawOutline(outline, shadowColor) }
            }
            .clip(shape)
            .background(color)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = null,
                        enabled = enabled,
                        role = role,
                        onClick = onClick,
                    )
                } else Modifier,
            ),
        contentAlignment = contentAlignment,
        content = content,
    )
}

/** A chunky card. Pass [onClick] to make it pressable. */
@Composable
fun ChunkyCard(
    color: Color,
    shadowColor: Color,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    shadowOffset: Dp = 6.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) = ChunkySurface(
    color = color,
    shadowColor = shadowColor,
    shape = shape,
    modifier = modifier,
    shadowOffset = shadowOffset,
    onClick = onClick,
    content = content,
)

/** The CSS `.btn`: full-width pill-ish button, Fredoka label, optional leading icon in [content]. */
@Composable
fun ChunkyButton(
    onClick: () -> Unit,
    color: Color,
    shadowColor: Color,
    modifier: Modifier = Modifier,
    contentColor: Color = Color.White,
    height: Dp = 56.dp,
    cornerRadius: Dp = 18.dp,
    shadowOffset: Dp = 5.dp,
    textStyle: TextStyle = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 17.sp),
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    ChunkySurface(
        color = color,
        shadowColor = shadowColor,
        shape = RoundedCornerShape(cornerRadius),
        shadowOffset = shadowOffset,
        onClick = onClick,
        enabled = enabled,
        contentAlignment = Alignment.Center,
        modifier = modifier.height(height).alpha(if (enabled) 1f else 0.45f),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.material3.LocalContentColor provides contentColor,
                androidx.compose.material3.LocalTextStyle provides textStyle.copy(color = contentColor),
            ) { content() }
        }
    }
}

/** Convenience: a [ChunkyButton] with just a text label. */
@Composable
fun ChunkyButton(
    text: String,
    onClick: () -> Unit,
    color: Color,
    shadowColor: Color,
    modifier: Modifier = Modifier,
    contentColor: Color = Color.White,
    height: Dp = 56.dp,
    cornerRadius: Dp = 18.dp,
    shadowOffset: Dp = 5.dp,
    textStyle: TextStyle = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 17.sp),
    enabled: Boolean = true,
) = ChunkyButton(
    onClick = onClick, color = color, shadowColor = shadowColor, modifier = modifier,
    contentColor = contentColor, height = height, cornerRadius = cornerRadius, shadowOffset = shadowOffset,
    textStyle = textStyle, enabled = enabled,
) { Text(text) }
