package com.official.tinytrio.ui.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalDensity
import kotlin.random.Random

private val ConfettiColors = listOf(0xFF4285F4, 0xFFEA4335, 0xFFFBBC04, 0xFF34A853, 0xFFA142F4, 0xFF24C1E0).map { Color(it) }

private class Piece(
    var x: Float, var y: Float, var vx: Float, var vy: Float,
    val size: Float, var rot: Float, val vr: Float, val color: Color,
)

/**
 * Confetti burst from 35% of the screen height, same physics as the HTML (120 pieces, ~140 frames).
 * Plays again each time [burst] changes; 0 means none yet.
 */
@Composable
fun ConfettiOverlay(burst: Int, modifier: Modifier = Modifier) {
    val density = LocalDensity.current.density
    var pieces by remember { mutableStateOf<List<Piece>>(emptyList()) }
    var frame by remember { mutableIntStateOf(0) }
    var canvasSize by remember { mutableStateOf(Size.Zero) }

    LaunchedEffect(burst) {
        if (burst == 0) return@LaunchedEffect
        while (canvasSize == Size.Zero) withFrameNanos { }
        val d = density
        pieces = List(120) {
            Piece(
                x = canvasSize.width / 2f, y = canvasSize.height * .35f,
                vx = (Random.nextFloat() - .5f) * 13f * d,
                vy = (-Random.nextFloat() * 13f - 4f) * d,
                size = (5 + Random.nextFloat() * 6) * d,
                rot = Random.nextFloat() * 6, vr = (Random.nextFloat() - .5f) * .3f,
                color = ConfettiColors.random(),
            )
        }
        var last = 0L
        var t = 0f // in 60 fps frames
        while (t < 140f) {
            val now = withFrameNanos { it }
            val step = if (last == 0L) 1f else ((now - last) / 16_666_667f).coerceIn(0f, 3f)
            last = now
            t += step
            for (q in pieces) {
                q.vy += .33f * d * step; q.x += q.vx * step; q.y += q.vy * step; q.rot += q.vr * step
            }
            frame++
        }
        pieces = emptyList()
    }

    Canvas(modifier.fillMaxSize()) {
        canvasSize = size
        frame // read so we redraw every frame
        for (q in pieces) {
            translate(q.x, q.y) {
                rotate(Math.toDegrees(q.rot.toDouble()).toFloat(), Offset.Zero) {
                    drawRect(q.color, Offset(-q.size / 2, -q.size / 4), Size(q.size, q.size / 2))
                }
            }
        }
    }
}
