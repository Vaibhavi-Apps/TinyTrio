package com.tinytrio.games.domain

import com.tinytrio.games.ui.game2048.swipeDirection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SwipeTest {
    @Test fun shortDragIsIgnored() = assertNull(swipeDirection(8f, 2f, 12f))
    @Test fun shortSwipeCounts() = assertEquals(Direction.Right, swipeDirection(14f, 3f, 12f))
    @Test fun axes() {
        assertEquals(Direction.Left, swipeDirection(-40f, 5f, 12f))
        assertEquals(Direction.Up, swipeDirection(4f, -40f, 12f))
        assertEquals(Direction.Down, swipeDirection(-4f, 40f, 12f))
    }
    @Test fun diagonalIsIgnored() {
        assertNull(swipeDirection(40f, 40f, 12f))
        assertNull(swipeDirection(-40f, 30f, 12f))
    }
}
