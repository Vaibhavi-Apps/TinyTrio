package com.official.tinytrio.ui.common

/** One-off things a ViewModel asks its screen to do. */
sealed interface GameEvent {
    class Buzz(val pattern: LongArray) : GameEvent
    data class Snack(val message: String) : GameEvent
}
