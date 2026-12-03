package com.tinytrio.games.data

import java.util.TimeZone

/** "What day is it?" as a day number in the phone's time zone. A seam so tests can fake the clock. */
interface DayProvider {
    fun today(): Int
}

object SystemDayProvider : DayProvider {
    override fun today(): Int {
        val now = System.currentTimeMillis()
        return Math.floorDiv(now + TimeZone.getDefault().getOffset(now), 86_400_000L).toInt()
    }
}
