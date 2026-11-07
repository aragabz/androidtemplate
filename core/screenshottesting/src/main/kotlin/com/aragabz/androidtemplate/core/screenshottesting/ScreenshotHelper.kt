package com.aragabz.androidtemplate.core.screenshottesting

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onRoot
import com.aragabz.androidtemplate.core.designsystem.theme.AppTheme
import com.github.takahirom.roborazzi.captureRoboImage
import org.robolectric.RuntimeEnvironment
import java.util.Locale

/**
 * Robolectric qualifiers for the devices screenshot tests render on. Use them in
 * `@Config(qualifiers = TestDevices.TABLET)`; the screen size is set there, never in code.
 */
object TestDevices {
    const val PHONE = "w360dp-h640dp-xhdpi"
    const val FOLDABLE = "w600dp-h900dp-xhdpi"
    const val TABLET = "w1280dp-h800dp-xhdpi"
}

private const val FOLDABLE_MIN_WIDTH_DP = 600
private const val TABLET_MIN_WIDTH_DP = 840

/**
 * Renders [content] on a themed surface and records it to `src/test/snapshots/<name>_<device>_<lang>_<theme>.png`
 * of the calling module. The device label comes from the configuration actually rendered, so the
 * file name can't disagree with the image.
 */
fun captureAppScreenshot(
    composeTestRule: ComposeContentTestRule,
    name: String,
    locale: Locale = Locale.ENGLISH,
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    setLocale(locale)

    composeTestRule.setContent {
        AppTheme(darkTheme = darkTheme) {
            // The app always draws on a themed surface (Scaffold), never on the bare window.
            Surface(content = content)
        }
    }

    val suffix = "_${renderedDeviceName()}_${locale.language}_${if (darkTheme) "dark" else "light"}"

    composeTestRule.onRoot().captureRoboImage(
        filePath = "src/test/snapshots/${name}$suffix.png",
    )
}

private fun renderedDeviceName(): String {
    val widthDp = RuntimeEnvironment
        .getApplication()
        .resources.configuration.screenWidthDp
    return when {
        widthDp >= TABLET_MIN_WIDTH_DP -> "Tablet"
        widthDp >= FOLDABLE_MIN_WIDTH_DP -> "Foldable"
        else -> "Phone"
    }
}

/**
 * Set the locale for the test environment.
 */
@Suppress("DEPRECATION") // updateConfiguration is the only way to change Robolectric's app resources in place.
private fun setLocale(locale: Locale) {
    Locale.setDefault(locale)
    val resources = RuntimeEnvironment.getApplication().resources
    val config = resources.configuration
    config.setLocale(locale)
    resources.updateConfiguration(config, resources.displayMetrics)
}
