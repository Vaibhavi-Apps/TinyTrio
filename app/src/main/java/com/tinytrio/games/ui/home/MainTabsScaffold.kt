package com.tinytrio.games.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tinytrio.games.ui.components.ArcadeScreen
import com.tinytrio.games.ui.components.MainTab
import com.tinytrio.games.ui.components.MainTabBar
import com.tinytrio.games.ui.settings.SettingsDialog
import com.tinytrio.games.ui.settings.SettingsViewModel

/** Shared frame of the two tab screens: content on top, tab bar below, Settings dialog on demand. */
@Composable
fun MainTabsScaffold(
    selected: MainTab,
    onTab: (MainTab) -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val settingsVm: SettingsViewModel = hiltViewModel()
    val settings by settingsVm.settings.collectAsStateWithLifecycle()
    var showSettings by rememberSaveable { mutableStateOf(false) }

    ArcadeScreen {
        Column(Modifier.fillMaxSize()) {
            content()
            MainTabBar(selected = selected, onTab = onTab, onSettings = { showSettings = true })
        }
    }

    if (showSettings) {
        SettingsDialog(
            settings = settings,
            onSound = settingsVm::setSound,
            onHaptics = settingsVm::setHaptics,
            onTips = settingsVm::setTips,
            onDismiss = { showSettings = false },
        )
    }
}
