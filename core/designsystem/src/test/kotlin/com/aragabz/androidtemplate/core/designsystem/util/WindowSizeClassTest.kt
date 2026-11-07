package com.aragabz.androidtemplate.core.designsystem.util

import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class WindowSizeClassTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    @Config(qualifiers = "w360dp-h640dp")
    fun phoneWidth_isCompactAndPhone() {
        assertSizeClass(WindowWidthSizeClass.Compact, DeviceType.Phone)
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp")
    fun tabletWidth_isExpandedAndTablet() {
        assertSizeClass(WindowWidthSizeClass.Expanded, DeviceType.Tablet)
    }

    private fun assertSizeClass(
        expectedWidth: WindowWidthSizeClass,
        expectedDevice: DeviceType,
    ) {
        var width: WindowWidthSizeClass? = null
        var device: DeviceType? = null
        composeTestRule.setContent {
            width = rememberWindowSizeClass().widthSizeClass
            device = rememberDeviceType()
        }
        composeTestRule.waitForIdle()

        assertEquals(expectedWidth, width)
        assertEquals(expectedDevice, device)
    }
}
