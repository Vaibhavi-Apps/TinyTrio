package com.tinytrio.games.ui.common

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * Icons copied from the SVG symbols in tiny_trio.html (24×24 view box).
 * They are drawn in black; tint them with `Icon(tint = …)`.
 */
object ArcadeIcons {
    private fun filled(name: String, path: String) = ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
        addPath(addPathNodes(path), fill = SolidColor(Color.Black))
    }.build()

    private fun stroked(name: String, width: Float, vararg paths: String) =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            paths.forEach {
                addPath(
                    addPathNodes(it),
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = width,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                )
            }
        }.build()

    val Star by lazy { filled("Star", "M12 2.5l2.9 6 6.6.9-4.8 4.6 1.2 6.5L12 17.4 6.1 20.5l1.2-6.5L2.5 9.4l6.6-.9z") }
    val Flame by lazy { filled("Flame", "M12 2c1 4 5 5.5 5 10.5A5 5 0 0 1 7 12.5c0-2 1-3.5 2-4.5 0 2 1 3 2 3 0-3 0-6 1-9z") }
    val Play by lazy { filled("Play", "M8 5l11 7-11 7z") }

    val Back by lazy { stroked("Back", 2.5f, "M15 6l-6 6 6 6") }
    val Restart by lazy { stroked("Restart", 2.5f, "M3 12a9 9 0 1 0 3-6.7L3 8", "M3 3v5h5") }
    val Undo by lazy { stroked("Undo", 2.5f, "M9 14L4 9l5-5", "M4 9h11a5 5 0 0 1 0 10h-3") }
    val Help by lazy {
        stroked("Help", 2.2f, "M12 3a9 9 0 1 1 0 18 9 9 0 0 1 0-18z", "M9.5 9.5a2.5 2.5 0 1 1 3.5 2.3c-.7.3-1 .9-1 1.7M12 17h.01")
    }
    val Bulb by lazy {
        stroked("Bulb", 2.5f, "M9 18h6M10 21h4M12 3a6 6 0 0 0-3.5 10.9c.6.5 1 1.2 1 2.1h5c0-.9.4-1.6 1-2.1A6 6 0 0 0 12 3z")
    }
    val Arrow by lazy { stroked("Arrow", 2.8f, "M5 12h14M13 6l6 6-6 6") }
    val Close by lazy { stroked("Close", 2.5f, "M6 6l12 12M18 6L6 18") }
    val Swipe by lazy {
        stroked("Swipe", 2.2f, "M12 3v18M3 12h18M8 7l4-4 4 4M8 17l4 4 4-4M7 8l-4 4 4 4M17 8l4 4-4 4")
    }

    // Bottom tab bar
    val TabPlay by lazy {
        stroked(
            "TabPlay", 2f,
            "M8 7h8a5 5 0 0 1 5 5v2a5 5 0 0 1-5 5H8a5 5 0 0 1-5-5v-2a5 5 0 0 1 5-5z",
            "M8 11v4M6 13h4M15 12h.01M17 14h.01",
        )
    }
    val TabTrophy by lazy {
        stroked(
            "TabTrophy", 2f,
            "M8 21h8M12 17v4M7 4h10v5a5 5 0 0 1-10 0z",
            "M17 5h3v2a3 3 0 0 1-3 3M7 5H4v2a3 3 0 0 0 3 3",
        )
    }
    val TabGear by lazy {
        stroked(
            "TabGear", 2f,
            "M12 9a3 3 0 1 1 0 6 3 3 0 0 1 0-6z",
            "M12 2v3M12 19v3M4.9 4.9l2.1 2.1M17 17l2.1 2.1M2 12h3M19 12h3M4.9 19.1L7 17M17 7l2.1-2.1",
        )
    }
}
