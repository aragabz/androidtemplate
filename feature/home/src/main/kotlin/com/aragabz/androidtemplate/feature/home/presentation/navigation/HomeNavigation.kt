package com.aragabz.androidtemplate.feature.home.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.aragabz.androidtemplate.core.ui.screens.EmptyScreen
import com.aragabz.androidtemplate.core.ui.screens.ErrorScreen
import com.aragabz.androidtemplate.core.ui.screens.LoadingScreen
import com.aragabz.androidtemplate.core.ui.screens.SuccessScreen
import com.aragabz.androidtemplate.feature.home.R
import com.aragabz.androidtemplate.feature.home.presentation.demos.ChatDemoScreen
import com.aragabz.androidtemplate.feature.home.presentation.demos.ComponentsDemoScreen
import com.aragabz.androidtemplate.feature.home.presentation.demos.DashboardDemoScreen
import com.aragabz.androidtemplate.feature.home.presentation.demos.DemoScaffold
import com.aragabz.androidtemplate.feature.home.presentation.demos.DetailDemoScreen
import com.aragabz.androidtemplate.feature.home.presentation.demos.FormDemoScreen
import com.aragabz.androidtemplate.feature.home.presentation.demos.GridDemoScreen
import com.aragabz.androidtemplate.feature.home.presentation.demos.OnboardingDemoScreen
import com.aragabz.androidtemplate.feature.home.presentation.demos.OverlaysDemoScreen
import com.aragabz.androidtemplate.feature.home.presentation.demos.ScreenDemo
import com.aragabz.androidtemplate.feature.home.presentation.demos.SearchListDemoScreen
import com.aragabz.androidtemplate.feature.home.presentation.demos.TabsDemoScreen
import kotlinx.serialization.Serializable

/** One of the Home tab's gallery demos. */
@Serializable
data class ScreenDemoRoute(
    val demo: ScreenDemo,
)

/**
 * Registers the gallery demos. The home tab itself is hosted by the app's bottom-nav shell.
 */
fun NavGraphBuilder.homeGraph(navController: NavController) {
    composable<ScreenDemoRoute> { entry ->
        ScreenDemoContent(
            demo = entry.toRoute<ScreenDemoRoute>().demo,
            onBack = { navController.popBackStack() },
        )
    }
}

/** Opens a gallery demo above the shell. */
fun NavController.navigateToScreenDemo(demo: ScreenDemo) {
    navigate(ScreenDemoRoute(demo))
}

@Composable
private fun ScreenDemoContent(
    demo: ScreenDemo,
    onBack: () -> Unit,
) {
    when (demo) {
        ScreenDemo.Onboarding -> OnboardingDemoScreen(onFinish = onBack)
        ScreenDemo.Dashboard -> DashboardDemoScreen(onBack = onBack)
        ScreenDemo.SearchList -> SearchListDemoScreen(onBack = onBack)
        ScreenDemo.Grid -> GridDemoScreen(onBack = onBack)
        ScreenDemo.Detail -> DetailDemoScreen(onBack = onBack)
        ScreenDemo.Tabs -> TabsDemoScreen(onBack = onBack)
        ScreenDemo.Chat -> ChatDemoScreen(onBack = onBack)
        ScreenDemo.Form -> FormDemoScreen(onBack = onBack)
        ScreenDemo.Overlays -> OverlaysDemoScreen(onBack = onBack)
        ScreenDemo.Components -> ComponentsDemoScreen(onBack = onBack)
        else -> StateDemo(demo = demo, onBack = onBack)
    }
}

/** The shared full-screen states from `core:ui`, framed by the demo app bar. */
@Composable
private fun StateDemo(
    demo: ScreenDemo,
    onBack: () -> Unit,
) {
    DemoScaffold(title = stringResource(demo.titleRes), onBack = onBack) {
        when (demo) {
            ScreenDemo.Loading -> LoadingScreen(message = stringResource(R.string.state_loading_message))
            ScreenDemo.Empty ->
                EmptyScreen(
                    message = stringResource(R.string.home_empty_screen_message),
                    subtitle = stringResource(R.string.home_empty_screen_subtitle),
                    actionLabel = stringResource(R.string.home_empty_screen_action),
                    onAction = onBack,
                )
            ScreenDemo.Error -> ErrorScreen(message = stringResource(R.string.home_error_message), onRetry = onBack)
            else ->
                SuccessScreen(
                    message = stringResource(R.string.state_success_message),
                    subtitle = stringResource(R.string.state_success_subtitle),
                    actionLabel = stringResource(R.string.home_empty_screen_action),
                    onAction = onBack,
                )
        }
    }
}
