package com.aragabz.androidtemplate.navigation

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import com.aragabz.androidtemplate.core.screenshottesting.TestDevices
import com.aragabz.androidtemplate.core.screenshottesting.captureAppScreenshot
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The shell's navigation per window size: bottom bar on phones, rail on foldables and tablets. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], application = Application::class)
class MainScreenScreenshotTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private fun captureShell() {
        captureAppScreenshot(composeTestRule, name = "MainScreen") {
            MainScreenContent(selectedTab = MainTab.Home, onTabSelected = {}) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Tab content", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }

    @Test
    @Config(qualifiers = TestDevices.PHONE)
    fun phone() = captureShell()

    @Test
    @Config(qualifiers = TestDevices.FOLDABLE)
    fun foldable() = captureShell()

    @Test
    @Config(qualifiers = TestDevices.TABLET)
    fun tablet() = captureShell()
}
