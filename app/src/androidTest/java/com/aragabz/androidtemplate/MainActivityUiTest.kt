package com.aragabz.androidtemplate

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import com.aragabz.androidtemplate.feature.home.R as HomeR

class MainActivityUiTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun launch_showsHomeGallery() {
        val firstDemo = composeTestRule.activity.getString(HomeR.string.demo_onboarding_title)
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText(firstDemo).fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule.onNodeWithText(firstDemo).assertIsDisplayed()
    }
}
