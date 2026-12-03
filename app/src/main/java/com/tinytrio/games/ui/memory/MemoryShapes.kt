package com.tinytrio.games.ui.memory

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp
import com.tinytrio.games.domain.MemoryShape

/**
 * The 10 card pictures as vector paths (24×24), copied from the `SH` table in tiny_trio.html.
 * They are black; draw them with `Icon(tint = …)` using the colour that belongs to the card.
 */
object MemoryShapes {
    private val paths = mapOf(
        MemoryShape.Star to "M12 2.5l2.9 6 6.6.9-4.8 4.6 1.2 6.5L12 17.4 6.1 20.5l1.2-6.5L2.5 9.4l6.6-.9z",
        MemoryShape.Heart to "M12 21s-8-5.2-8-11a4.5 4.5 0 0 1 8-2.8A4.5 4.5 0 0 1 20 10c0 5.8-8 11-8 11z",
        MemoryShape.Moon to "M20 14.5A8 8 0 1 1 9.5 4a6.5 6.5 0 0 0 10.5 10.5z",
        MemoryShape.Bolt to "M13 2L4 14h7l-1 8 9-12h-7z",
        MemoryShape.Drop to "M12 2.5s7 7.6 7 12.5a7 7 0 0 1-14 0c0-4.9 7-12.5 7-12.5z",
        MemoryShape.Diamond to "M12 2l9 10-9 10-9-10z",
        MemoryShape.Circle to "M12 3a9 9 0 1 1 0 18 9 9 0 0 1 0-18z",
        MemoryShape.Triangle to "M12 3l10 18H2z",
        MemoryShape.Square to "M5 3h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2z",
        MemoryShape.Plus to "M9 3h6v6h6v6h-6v6H9v-6H3V9h6z",
    )

    private val cache = HashMap<MemoryShape, ImageVector>()

    fun of(shape: MemoryShape): ImageVector = cache.getOrPut(shape) {
        ImageVector.Builder(shape.name, 24.dp, 24.dp, 24f, 24f).apply {
            addPath(addPathNodes(paths.getValue(shape)), fill = SolidColor(Color.Black))
        }.build()
    }
}
