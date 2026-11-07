package com.aragabz.androidtemplate.core.designsystem.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.aragabz.androidtemplate.core.screenshottesting.TestDevices
import com.aragabz.androidtemplate.core.screenshottesting.captureAppScreenshot
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Reference sheet of the palette and type scale: any change to Color.kt or Type.kt shows up here. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = TestDevices.PHONE)
class AppThemeScreenshotTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun appTheme_light() {
        captureAppScreenshot(composeTestRule, name = "AppTheme") { ThemeSheet() }
    }

    @Test
    fun appTheme_dark() {
        captureAppScreenshot(composeTestRule, name = "AppTheme", darkTheme = true) { ThemeSheet() }
    }
}

@Composable
private fun ThemeSheet() {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    Surface {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    colors.primary,
                    colors.secondary,
                    colors.surfaceContainer,
                    colors.surfaceContainerHighest,
                    colors.outline,
                    colors.outlineVariant,
                    colors.error,
                ).forEach { Swatch(it) }
            }
            Text("Display small", style = type.displaySmall)
            Text("Headline medium", style = type.headlineMedium)
            Text("Title large", style = type.titleLarge)
            Text("Title medium", style = type.titleMedium)
            Text("Body large: the quick brown fox", style = type.bodyLarge)
            Text("Body medium: jumps over the lazy dog", style = type.bodyMedium, color = colors.onSurfaceVariant)
            Text("LABEL MEDIUM", style = type.labelMedium)
        }
    }
}

@Composable
private fun Swatch(color: Color) {
    Surface(
        modifier = Modifier.size(40.dp),
        color = color,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {}
}
