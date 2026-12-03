package com.tinytrio.games

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tinytrio.games.ui.common.Haptics
import com.tinytrio.games.ui.common.Sfx
import com.tinytrio.games.ui.components.LocalTapFeedback
import com.tinytrio.games.ui.nav.TinyTrioNavHost
import com.tinytrio.games.ui.theme.TinyTrioTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        // Always dark: light status/navigation bar icons on the night background.
        val night = AndroidColor.rgb(0x15, 0x16, 0x3A)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(night),
            navigationBarStyle = SystemBarStyle.dark(night),
        )
        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val haptics = remember { Haptics(applicationContext) }
            val vibrate = settings.haptics
            val sounds = viewModel.sounds
            val tap = remember(vibrate) { { if (vibrate) haptics.buzz(*Haptics.TAP); sounds.play(Sfx.Tap) } }
            TinyTrioTheme {
                CompositionLocalProvider(LocalTapFeedback provides tap) {
                    TinyTrioNavHost()
                }
            }
        }
    }
}
