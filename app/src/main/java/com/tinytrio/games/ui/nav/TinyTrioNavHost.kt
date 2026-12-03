package com.tinytrio.games.ui.nav

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tinytrio.games.domain.GameId
import com.tinytrio.games.ui.components.MainTab
import com.tinytrio.games.ui.game2048.Game2048Screen
import com.tinytrio.games.ui.home.HomeScreen
import com.tinytrio.games.ui.home.TrophiesScreen
import com.tinytrio.games.ui.memory.MemoryScreen
import com.tinytrio.games.ui.tictactoe.TicTacToeScreen

object Routes {
    const val HOME = "home"
    const val TROPHIES = "trophies"
    const val MEMORY = "memory"
    const val TTT = "ttt"
    const val G2048 = "g2048"

    fun of(game: GameId) = when (game) {
        GameId.Memory -> MEMORY
        GameId.TicTacToe -> TTT
        GameId.Game2048 -> G2048
    }
}

/** Play goes back to Home; Trophies sits on top of Home, so Back from Trophies returns there. */
private fun NavController.goTab(tab: MainTab) = when (tab) {
    MainTab.Play -> { popBackStack(Routes.HOME, inclusive = false); Unit }
    MainTab.Trophies -> navigate(Routes.TROPHIES) {
        popUpTo(Routes.HOME)
        launchSingleTop = true
    }
}

@Composable
fun TinyTrioNavHost() {
    val nav = rememberNavController()
    NavHost(
        navController = nav,
        startDestination = Routes.HOME,
        // Screens fade in while sliding up a little; the screen below just fades out. Going back reverses it.
        enterTransition = { fadeIn(tween(260)) + slideInVertically(tween(260)) { it / 14 } },
        exitTransition = { fadeOut(tween(180)) },
        popEnterTransition = { fadeIn(tween(220)) },
        popExitTransition = { fadeOut(tween(200)) + slideOutVertically(tween(220)) { it / 14 } },
    ) {
        composable(Routes.HOME) { HomeScreen(onOpenGame = { nav.navigate(Routes.of(it)) }, onTab = nav::goTab) }
        composable(Routes.TROPHIES) { TrophiesScreen(onTab = nav::goTab) }
        composable(Routes.MEMORY) { MemoryScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.TTT) { TicTacToeScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.G2048) { Game2048Screen(onBack = { nav.popBackStack() }) }
    }
}
