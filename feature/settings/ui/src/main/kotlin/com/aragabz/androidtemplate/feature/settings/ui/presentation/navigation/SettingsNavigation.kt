package com.aragabz.androidtemplate.feature.settings.ui.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.aragabz.androidtemplate.feature.settings.ui.presentation.SettingsScreen
import com.aragabz.androidtemplate.feature.settings.ui.presentation.language.LanguageSectionScreen
import com.aragabz.androidtemplate.feature.settings.ui.presentation.theme.ThemeSectionScreen
import kotlinx.serialization.Serializable

/** The Settings tab: the settings list. */
@Serializable
data object SettingsRoute

/** Theme settings section. */
@Serializable
data object SettingsThemeRoute

/** Language settings section. */
@Serializable
data object SettingsLanguageRoute

/**
 * Registers the Settings tab ([SettingsRoute]) and its section screens. The app's shell shows its bottom bar
 * on [SettingsRoute] and navigates to it as a tab.
 */
fun NavGraphBuilder.settingsGraph(navController: NavController) {
    composable<SettingsRoute> {
        SettingsScreen(
            onThemeClick = navController::navigateToThemeSettings,
            onLanguageClick = navController::navigateToLanguageSettings,
        )
    }

    composable<SettingsThemeRoute> {
        ThemeSectionScreen(onBack = { navController.popBackStack() })
    }

    composable<SettingsLanguageRoute> {
        LanguageSectionScreen(onBack = { navController.popBackStack() })
    }
}

/**
 * Navigate to theme settings section.
 */
fun NavController.navigateToThemeSettings() {
    navigate(SettingsThemeRoute)
}

/**
 * Navigate to language settings section.
 */
fun NavController.navigateToLanguageSettings() {
    navigate(SettingsLanguageRoute)
}
