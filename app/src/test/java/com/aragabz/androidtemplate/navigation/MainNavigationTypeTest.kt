package com.aragabz.androidtemplate.navigation

import android.app.Application
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.ui.test.junit4.createComposeRule
import com.aragabz.androidtemplate.core.screenshottesting.TestDevices
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Which navigation the shell shows for each window size. A plain Application keeps Hilt out. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class)
class MainNavigationTypeTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private fun navigationTypeFor(selectedTab: MainTab?): NavigationSuiteType {
        var type: NavigationSuiteType? = null
        composeTestRule.setContent { type = navigationSuiteTypeFor(selectedTab, currentWindowAdaptiveInfoV2()) }
        composeTestRule.waitForIdle()
        return checkNotNull(type)
    }

    @Test
    @Config(qualifiers = TestDevices.PHONE)
    fun phone_showsTheBottomBar() {
        assertEquals(NavigationSuiteType.NavigationBar, navigationTypeFor(MainTab.Home))
    }

    @Test
    @Config(qualifiers = TestDevices.FOLDABLE)
    fun unfoldedFoldable_showsTheRail() {
        assertEquals(NavigationSuiteType.NavigationRail, navigationTypeFor(MainTab.Home))
    }

    @Test
    @Config(qualifiers = TestDevices.TABLET)
    fun tablet_showsTheRail() {
        assertEquals(NavigationSuiteType.NavigationRail, navigationTypeFor(MainTab.Settings))
    }

    @Test
    @Config(qualifiers = TestDevices.TABLET)
    fun screensOpenedFromATab_showNoNavigation_onAnyWindow() {
        assertEquals(NavigationSuiteType.None, navigationTypeFor(selectedTab = null))
    }
}
