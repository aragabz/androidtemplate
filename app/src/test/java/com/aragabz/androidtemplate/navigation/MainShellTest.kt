package com.aragabz.androidtemplate.navigation

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.aragabz.androidtemplate.core.designsystem.theme.AppTheme
import com.aragabz.androidtemplate.feature.home.presentation.navigation.HomeRoute
import com.aragabz.androidtemplate.feature.settings.ui.presentation.navigation.SettingsRoute
import kotlinx.serialization.Serializable
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@Serializable
internal data object PushedRoute

/**
 * The shell with the real tab routes; simple screens stand in for the features' Hilt-backed ones.
 * A plain Application keeps Hilt and WorkManager setup out of this UI test.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class)
class MainShellTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var navController: NavHostController

    private fun label(tab: MainTab): String = composeTestRule.activity.getString(tab.labelRes)

    @Before
    fun setUp() {
        composeTestRule.setContent {
            AppTheme {
                navController = rememberNavController()
                MainShell(navController = navController) { contentModifier ->
                    NavHost(navController, startDestination = HomeRoute, modifier = contentModifier) {
                        composable<HomeRoute> {
                            var taps by rememberSaveable { mutableIntStateOf(0) }
                            Column {
                                Text("Home screen")
                                Button(onClick = { taps++ }) { Text("Home taps: $taps") }
                                Button(onClick = { navController.navigate(PushedRoute) }) { Text("Open") }
                            }
                        }
                        composable<SettingsRoute> { Text("Settings screen") }
                        composable<PushedRoute> { Text("Pushed screen") }
                    }
                }
            }
        }
    }

    private fun pressBack() {
        composeTestRule.runOnUiThread { composeTestRule.activity.onBackPressedDispatcher.onBackPressed() }
        composeTestRule.waitForIdle()
    }

    @Test
    fun tabs_areTheFeaturesRoutes() {
        assertEquals(listOf(HomeRoute, SettingsRoute), MainTab.entries.map { it.route })
    }

    @Test
    fun startsOnHome_withHomeSelected() {
        composeTestRule.onNodeWithText("Home screen").assertExists()
        composeTestRule.onNodeWithText(label(MainTab.Home)).assertIsSelected()
    }

    @Test
    fun backFromSettings_returnsToHome() {
        composeTestRule.onNodeWithText(label(MainTab.Settings)).performClick()
        composeTestRule.onNodeWithText("Settings screen").assertExists()
        composeTestRule.onNodeWithText(label(MainTab.Settings)).assertIsSelected()

        pressBack()

        composeTestRule.onNodeWithText("Home screen").assertExists()
        composeTestRule.onNodeWithText(label(MainTab.Home)).assertIsSelected()
    }

    @Test
    fun switchingTabs_restoresTheTabsState() {
        composeTestRule.onNodeWithText("Home taps: 0").performClick()
        composeTestRule.onNodeWithText("Home taps: 1").assertExists()

        composeTestRule.onNodeWithText(label(MainTab.Settings)).performClick()
        composeTestRule.onNodeWithText("Settings screen").assertExists()
        composeTestRule.onNodeWithText(label(MainTab.Home)).performClick()

        composeTestRule.onNodeWithText("Home taps: 1").assertExists()
    }

    @Test
    fun reselectingTheCurrentTab_addsNoBackStackEntry() {
        composeTestRule.onNodeWithText(label(MainTab.Settings)).performClick()
        composeTestRule.onNodeWithText(label(MainTab.Settings)).performClick()

        pressBack()

        composeTestRule.onNodeWithText("Home screen").assertExists()
    }

    @Test
    fun screensOpenedFromATab_hideTheBar_untilBack() {
        composeTestRule.onNodeWithText("Open").performClick()

        composeTestRule.onNodeWithText("Pushed screen").assertExists()
        composeTestRule.onNodeWithText(label(MainTab.Home)).assertDoesNotExist()

        pressBack()

        composeTestRule.onNodeWithText(label(MainTab.Home)).assertExists()
        assertTrue(navController.currentDestination?.hasRoute(HomeRoute::class) == true)
    }
}
