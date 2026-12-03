package com.tinytrio.games.ui.common

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.tinytrio.games.R
import com.tinytrio.games.data.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject
import javax.inject.Singleton

/** The six short sounds from the HTML. */
enum class Sfx(val res: Int) {
    Tap(R.raw.sfx_tap), Flip(R.raw.sfx_flip), Match(R.raw.sfx_match),
    Miss(R.raw.sfx_miss), Win(R.raw.sfx_win), Lose(R.raw.sfx_lose),
}

/** Plays the short sounds with a [SoundPool]. Does nothing when "Sounds" is off in Settings. */
@Singleton
class SoundPlayer @Inject constructor(
    @ApplicationContext context: Context,
    settings: SettingsRepository,
) {
    private val pool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()
    private val ids: Map<Sfx, Int> = Sfx.entries.associateWith { pool.load(context, it.res, 1) }

    @Volatile private var enabled = true

    init {
        settings.settings.onEach { enabled = it.sound }
            .launchIn(CoroutineScope(SupervisorJob() + Dispatchers.Default))
    }

    fun play(sfx: Sfx) {
        if (!enabled) return
        ids[sfx]?.let { pool.play(it, 1f, 1f, 1, 0, 1f) }
    }
}
