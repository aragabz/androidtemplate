package com.aragabz.androidtemplate.feature.home.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.aragabz.androidtemplate.core.designsystem.theme.AppTheme
import com.aragabz.androidtemplate.feature.home.presentation.demos.ScreenDemo
import com.aragabz.androidtemplate.feature.home.presentation.home.HomeScreenContent
import com.aragabz.androidtemplate.feature.home.presentation.navigation.ScreenDemoRoute
import com.aragabz.androidtemplate.feature.home.presentation.navigation.homeGraph
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ScreenGalleryTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun clickingAnEntry_opensThatDemo() {
        var opened: ScreenDemo? = null
        composeTestRule.setContent {
            AppTheme { HomeScreenContent(onOpenDemo = { opened = it }) }
        }

        composeTestRule.onNodeWithText("Onboarding").performClick()

        assertEquals(ScreenDemo.Onboarding, opened)
    }

    @Test
    fun demoRoute_carriesTheEnumArgument() {
        composeTestRule.setContent {
            AppTheme {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = ScreenDemoRoute(ScreenDemo.Tabs)) {
                    homeGraph(navController)
                }
            }
        }

        composeTestRule.onNodeWithText("Unread").assertIsDisplayed()
    }
}
