package com.aragabz.androidtemplate.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.aragabz.androidtemplate.R
import com.aragabz.androidtemplate.core.designsystem.theme.AppTheme
import com.aragabz.androidtemplate.feature.home.presentation.navigation.HomeRoute
import com.aragabz.androidtemplate.feature.settings.ui.presentation.navigation.SettingsRoute

/**
 * Tabs of the bottom navigation bar, each a feature's top-level route.
 */
enum class MainTab(
    val route: Any,
    @StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    Home(HomeRoute, R.string.main_tab_home, Icons.Filled.Home, Icons.Outlined.Home),
    Settings(SettingsRoute, R.string.main_tab_settings, Icons.Filled.Settings, Icons.Outlined.Settings),
}

/**
 * App shell: the [AppNavGraph], with a bottom navigation bar while a tab's destination is showing.
 * Screens a tab opens are full screen, without the bar.
 */
@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    MainShell(navController = navController, modifier = modifier) { contentModifier ->
        AppNavGraph(navController = navController, modifier = contentModifier)
    }
}

/** Connects the bar to [navController]; [content] hosts its NavHost. */
@Composable
internal fun MainShell(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    content: @Composable (Modifier) -> Unit,
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentTab =
        backStackEntry?.destination?.let { destination ->
            MainTab.entries.firstOrNull { tab -> destination.hierarchy.any { it.hasRoute(tab.route::class) } }
        }

    MainScreenContent(
        selectedTab = currentTab,
        onTabSelected = navController::navigateToTab,
        modifier = modifier,
        content = content,
    )
}

/**
 * Opens [tab] the way a bottom bar should: one entry per tab above the start destination, so back from
 * any tab returns to Home before leaving the app, and each tab's back stack and state are saved and
 * restored when switching.
 */
internal fun NavController.navigateToTab(tab: MainTab) {
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/**
 * @param selectedTab the tab showing, or null on a screen a tab opened: the bar is hidden then.
 * @param content the screens, given the modifier that keeps them clear of the bar.
 */
@Composable
internal fun MainScreenContent(
    selectedTab: MainTab?,
    onTabSelected: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (Modifier) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        // Screens handle their own system-bar insets, so screens a tab opens can draw edge to edge.
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (selectedTab != null) {
                NavigationBar {
                    MainTab.entries.forEach { tab ->
                        val selected = selectedTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { onTabSelected(tab) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = null,
                                )
                            },
                            label = { Text(stringResource(id = tab.labelRes)) },
                        )
                    }
                }
            }
        },
    ) { paddingValues ->
        content(Modifier.padding(paddingValues).consumeWindowInsets(paddingValues))
    }
}

@PreviewLightDark
@Composable
private fun MainScreenContentPreview() {
    AppTheme {
        MainScreenContent(selectedTab = MainTab.Home, onTabSelected = {}) { contentModifier ->
            Text(text = stringResource(id = MainTab.Home.labelRes), modifier = contentModifier)
        }
    }
}
