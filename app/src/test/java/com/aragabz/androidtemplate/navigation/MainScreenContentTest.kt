package com.aragabz.androidtemplate.navigation

import android.app.Application
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.aragabz.androidtemplate.core.designsystem.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

// A plain Application keeps Hilt and WorkManager setup out of this UI test.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class)
class MainScreenContentTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private fun label(tab: MainTab): String =
        ApplicationProvider.getApplicationContext<Application>().getString(tab.labelRes)

    @Test
    fun shell_showsHomeAndSettingsTabs_andSwitchesContent() {
        var selected = MainTab.Home
        composeTestRule.setContent {
            AppTheme {
                var tab by remember { mutableStateOf(MainTab.Home) }
                MainScreenContent(
                    selectedTab = tab,
                    onTabSelected = {
                        tab = it
                        selected = it
                    },
                ) { current -> Text(text = current.name, modifier = Modifier.testTag("content")) }
            }
        }

        assertEquals(listOf(MainTab.Home, MainTab.Settings), MainTab.entries)
        composeTestRule.onNodeWithTag("content").assertTextEquals("Home")

        composeTestRule.onNodeWithText(label(MainTab.Settings)).performClick()

        assertEquals(MainTab.Settings, selected)
        composeTestRule.onNodeWithTag("content").assertTextEquals("Settings")
    }
}
