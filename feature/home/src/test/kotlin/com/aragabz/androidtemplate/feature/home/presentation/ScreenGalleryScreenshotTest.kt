package com.aragabz.androidtemplate.feature.home.presentation

import androidx.compose.ui.test.junit4.createComposeRule
import com.aragabz.androidtemplate.core.screenshottesting.TestDevices
import com.aragabz.androidtemplate.core.screenshottesting.captureAppScreenshot
import com.aragabz.androidtemplate.feature.home.presentation.demos.ChatDemoScreen
import com.aragabz.androidtemplate.feature.home.presentation.demos.DashboardDemoScreen
import com.aragabz.androidtemplate.feature.home.presentation.demos.FormDemoScreen
import com.aragabz.androidtemplate.feature.home.presentation.demos.GridDemoScreen
import com.aragabz.androidtemplate.feature.home.presentation.home.HomeScreenContent
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = TestDevices.PHONE)
class ScreenGalleryScreenshotTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun gallery_light() {
        captureAppScreenshot(composeTestRule, name = "Gallery") { HomeScreenContent(onOpenDemo = {}) }
    }

    @Test
    fun gallery_dark() {
        captureAppScreenshot(composeTestRule, name = "Gallery", darkTheme = true) {
            HomeScreenContent(onOpenDemo = {})
        }
    }

    @Test
    fun dashboard_light() {
        captureAppScreenshot(composeTestRule, name = "DashboardDemo") { DashboardDemoScreen(onBack = {}) }
    }

    @Test
    fun chat_dark() {
        captureAppScreenshot(composeTestRule, name = "ChatDemo", darkTheme = true) { ChatDemoScreen(onBack = {}) }
    }

    @Test
    fun form_light() {
        captureAppScreenshot(composeTestRule, name = "FormDemo") { FormDemoScreen(onBack = {}) }
    }

    @Test
    @Config(qualifiers = TestDevices.TABLET)
    fun grid_tablet() {
        captureAppScreenshot(composeTestRule, name = "GridDemo") { GridDemoScreen(onBack = {}) }
    }
}
