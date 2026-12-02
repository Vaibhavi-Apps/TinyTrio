package com.official.tinytrio.ui.nav

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.official.tinytrio.ui.game2048.Game2048Screen
import com.official.tinytrio.ui.home.HomeScreen
import com.official.tinytrio.ui.memory.MemoryScreen
import com.official.tinytrio.ui.tictactoe.TicTacToeScreen

object Routes {
    const val HOME = "home"
    const val MEMORY = "memory"
    const val TTT = "ttt"
    const val G2048 = "g2048"
}

@Composable
fun TinyTrioNavHost() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = Routes.HOME) {
        composable(Routes.HOME) { HomeScreen(onOpenGame = { nav.navigate(it) }) }
        composable(Routes.MEMORY) { MemoryScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.TTT) { TicTacToeScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.G2048) { Game2048Screen(onBack = { nav.popBackStack() }) }
    }
}

/** Placeholder until each game screen is built in a later step. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ComingSoon(title: String, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            Text("Coming soon")
        }
    }
}
