package com.aragabz.androidtemplate.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.aragabz.androidtemplate.feature.home.presentation.navigation.homeGraph
import com.aragabz.androidtemplate.feature.settings.ui.presentation.navigation.settingsScreen
import kotlinx.serialization.Serializable

/** The bottom-nav shell ([MainScreen]). */
@Serializable
data object MainRoute

/**
 * App navigation graph: starts at the shell ([MainRoute]) and composes each feature's graph.
 */
@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = MainRoute,
    ) {
        composable<MainRoute> {
            MainScreen(navController = navController)
        }

        // Screens opened from the tabs, pushed above the shell.
        homeGraph(navController = navController)
        settingsScreen(navController = navController)
    }
}
