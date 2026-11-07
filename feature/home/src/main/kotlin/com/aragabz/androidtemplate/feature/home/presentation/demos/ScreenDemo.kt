package com.aragabz.androidtemplate.feature.home.presentation.demos

import androidx.annotation.Keep
import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.automirrored.outlined.ViewList
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.SwipeRight
import androidx.compose.material.icons.outlined.Tab
import androidx.compose.material.icons.outlined.ToggleOn
import androidx.compose.ui.graphics.vector.ImageVector
import com.aragabz.androidtemplate.feature.home.R

/** Groups of the Home tab's screen gallery. */
enum class ScreenDemoSection(
    @StringRes val titleRes: Int,
) {
    Layouts(R.string.home_section_layouts),
    Interaction(R.string.home_section_interaction),
    States(R.string.home_section_states),
}

/**
 * A screen pattern shown in the Home tab's gallery. Each one is a self-contained, stateless demo
 * built from static sample data, meant to be copied into a feature and wired to a ViewModel.
 *
 * Used as a navigation argument, so it is kept from R8 renaming.
 */
@Keep
enum class ScreenDemo(
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int,
    val icon: ImageVector,
    val section: ScreenDemoSection,
) {
    Onboarding(
        R.string.demo_onboarding_title,
        R.string.demo_onboarding_description,
        Icons.Outlined.SwipeRight,
        ScreenDemoSection.Layouts,
    ),
    Dashboard(
        R.string.demo_dashboard_title,
        R.string.demo_dashboard_description,
        Icons.Outlined.Dashboard,
        ScreenDemoSection.Layouts,
    ),
    SearchList(
        R.string.demo_list_title,
        R.string.demo_list_description,
        Icons.AutoMirrored.Outlined.ViewList,
        ScreenDemoSection.Layouts,
    ),
    Grid(
        R.string.demo_grid_title,
        R.string.demo_grid_description,
        Icons.Outlined.GridView,
        ScreenDemoSection.Layouts,
    ),
    Detail(
        R.string.demo_detail_title,
        R.string.demo_detail_description,
        Icons.AutoMirrored.Outlined.Article,
        ScreenDemoSection.Layouts,
    ),
    Tabs(
        R.string.demo_tabs_title,
        R.string.demo_tabs_description,
        Icons.Outlined.Tab,
        ScreenDemoSection.Layouts,
    ),
    Chat(
        R.string.demo_chat_title,
        R.string.demo_chat_description,
        Icons.AutoMirrored.Outlined.Chat,
        ScreenDemoSection.Layouts,
    ),
    Form(
        R.string.demo_form_title,
        R.string.demo_form_description,
        Icons.Outlined.EditNote,
        ScreenDemoSection.Interaction,
    ),
    Overlays(
        R.string.demo_overlays_title,
        R.string.demo_overlays_description,
        Icons.Outlined.Layers,
        ScreenDemoSection.Interaction,
    ),
    Components(
        R.string.demo_components_title,
        R.string.demo_components_description,
        Icons.Outlined.ToggleOn,
        ScreenDemoSection.Interaction,
    ),
    Loading(
        R.string.demo_loading_title,
        R.string.demo_loading_description,
        Icons.Outlined.HourglassEmpty,
        ScreenDemoSection.States,
    ),
    Empty(
        R.string.demo_empty_title,
        R.string.demo_empty_description,
        Icons.Outlined.Inbox,
        ScreenDemoSection.States,
    ),
    Error(
        R.string.demo_error_title,
        R.string.demo_error_description,
        Icons.Outlined.ErrorOutline,
        ScreenDemoSection.States,
    ),
    Success(
        R.string.demo_success_title,
        R.string.demo_success_description,
        Icons.Outlined.CheckCircle,
        ScreenDemoSection.States,
    ),
}
