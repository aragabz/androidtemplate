package com.aragabz.androidtemplate.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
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
 * Tabs of the app's navigation (bar or rail), each a feature's top-level route.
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
 * App shell: the [AppNavGraph], with the tabs' navigation while a tab's destination is showing. The
 * navigation adapts to the window: a bottom bar on phones, a navigation rail on tablets, foldables and
 * landscape. Screens a tab opens are full screen, without it.
 */
@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    MainShell(navController = navController, modifier = modifier) {
        AppNavGraph(navController = navController)
    }
}

/** Connects the tabs' navigation to [navController]; [content] hosts its NavHost. */
@Composable
internal fun MainShell(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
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
 * Opens [tab] the way top-level navigation should: one entry per tab above the start destination, so
 * back from any tab returns to Home before leaving the app, and each tab's back stack and state are saved
 * and restored when switching.
 */
internal fun NavController.navigateToTab(tab: MainTab) {
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/**
 * The navigation to show: none on a screen a tab opened ([selectedTab] null), otherwise the one Material
 * recommends for the window (bar when compact, rail when medium or expanded).
 */
internal fun navigationSuiteTypeFor(
    selectedTab: MainTab?,
    adaptiveInfo: WindowAdaptiveInfo,
): NavigationSuiteType =
    if (selectedTab == null) {
        NavigationSuiteType.None
    } else {
        NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(adaptiveInfo)
    }

/**
 * @param selectedTab the tab showing, or null on a screen a tab opened: the navigation is hidden then.
 * @param content the screens. The scaffold consumes the insets on the navigation's side, so screens that
 * pad the system bars (`safeDrawingPadding()`) only pad what is left.
 */
@Composable
internal fun MainScreenContent(
    selectedTab: MainTab?,
    onTabSelected: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
    adaptiveInfo: WindowAdaptiveInfo = currentWindowAdaptiveInfoV2(),
    content: @Composable () -> Unit,
) {
    NavigationSuiteScaffold(
        navigationSuiteItems = {
            MainTab.entries.forEach { tab ->
                val selected = selectedTab == tab
                item(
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
        },
        modifier = modifier,
        layoutType = navigationSuiteTypeFor(selectedTab, adaptiveInfo),
        content = content,
    )
}

@PreviewLightDark
@PreviewScreenSizes
@Composable
private fun MainScreenContentPreview() {
    AppTheme {
        MainScreenContent(selectedTab = MainTab.Home, onTabSelected = {}) {
            Text(text = stringResource(id = MainTab.Home.labelRes))
        }
    }
}
