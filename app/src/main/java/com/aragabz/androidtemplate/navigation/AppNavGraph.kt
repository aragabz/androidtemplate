package com.aragabz.androidtemplate.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.aragabz.androidtemplate.feature.home.presentation.navigation.HomeRoute
import com.aragabz.androidtemplate.feature.home.presentation.navigation.homeGraph
import com.aragabz.androidtemplate.feature.settings.ui.presentation.navigation.settingsGraph

/**
 * App navigation graph: starts at the Home tab and composes each feature's graph. Tabs and the screens
 * they open share this one back stack; [MainScreen] shows the tabs' bar or rail on the tab destinations.
 */
@Composable
fun AppNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = HomeRoute,
        modifier = modifier,
    ) {
        homeGraph(navController = navController)
        settingsGraph(navController = navController)
    }
}
