package com.aragabz.androidtemplate.core.ui.components

import androidx.compose.ui.test.junit4.createComposeRule
import com.aragabz.androidtemplate.core.designsystem.components.AppButton
import com.aragabz.androidtemplate.core.designsystem.components.AppButtonVariant
import com.aragabz.androidtemplate.core.screenshottesting.TestDevices
import com.aragabz.androidtemplate.core.screenshottesting.captureAppScreenshot
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = TestDevices.PHONE)
class AppButtonScreenshotTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun primaryButton_light() {
        captureAppScreenshot(
            composeTestRule = composeTestRule,
            name = "AppButton_Primary",
            darkTheme = false,
        ) {
            AppButton(text = "Primary Button", onClick = {})
        }
    }

    @Test
    fun primaryButton_dark() {
        captureAppScreenshot(
            composeTestRule = composeTestRule,
            name = "AppButton_Primary",
            darkTheme = true,
        ) {
            AppButton(text = "Primary Button", onClick = {})
        }
    }

    @Test
    fun secondaryButton_light() {
        captureAppScreenshot(
            composeTestRule = composeTestRule,
            name = "AppButton_Secondary",
            darkTheme = false,
        ) {
            AppButton(text = "Secondary Button", onClick = {}, variant = AppButtonVariant.SECONDARY)
        }
    }

    @Test
    fun destructiveButton_light() {
        captureAppScreenshot(
            composeTestRule = composeTestRule,
            name = "AppButton_Destructive",
            darkTheme = false,
        ) {
            AppButton(text = "Destructive Button", onClick = {}, variant = AppButtonVariant.DESTRUCTIVE)
        }
    }

    @Test
    @Config(qualifiers = TestDevices.TABLET)
    fun primaryButton_tablet() {
        captureAppScreenshot(
            composeTestRule = composeTestRule,
            name = "AppButton_Primary_Tablet",
        ) {
            AppButton(text = "Primary Button Tablet", onClick = {})
        }
    }

    @Test
    fun primaryButton_arabic() {
        captureAppScreenshot(
            composeTestRule = composeTestRule,
            name = "AppButton_Primary_Arabic",
            locale = Locale("ar"),
        ) {
            AppButton(text = "زر أساسي", onClick = {})
        }
    }
}
