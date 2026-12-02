package com.official.tinytrio.ui.common

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/** Short vibration helper. Patterns are `[vibrate, pause, vibrate, …]` in ms, like the HTML's `buzz`. */
class Haptics(context: Context) {
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION") context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun buzz(vararg pattern: Long) {
        val v = vibrator?.takeIf { it.hasVibrator() } ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val effect = if (pattern.size == 1) VibrationEffect.createOneShot(pattern[0], VibrationEffect.DEFAULT_AMPLITUDE)
            else VibrationEffect.createWaveform(longArrayOf(0, *pattern), -1)
            v.vibrate(effect)
        } else {
            @Suppress("DEPRECATION")
            if (pattern.size == 1) v.vibrate(pattern[0]) else v.vibrate(longArrayOf(0, *pattern), -1)
        }
    }

    companion object {
        val TAP = longArrayOf(8)
        val MATCH = longArrayOf(20)
        val WIN = longArrayOf(30, 40, 30)
    }
}
