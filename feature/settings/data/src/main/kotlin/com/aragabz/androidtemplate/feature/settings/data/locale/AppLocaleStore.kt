package com.aragabz.androidtemplate.feature.settings.data.locale

import kotlinx.coroutines.flow.Flow

/**
 * The app's language. The per-app locale that Android (API 33+) or AppCompat (below) stores is the only
 * source of truth, so the setting can't drift from what the app shows, e.g. after the user changes the
 * app's language in the system settings.
 */
interface AppLocaleStore {
    /** Language code the app is shown in; emits again whenever it changes, inside or outside the app. */
    val language: Flow<String>

    /** Applies [code] as the per-app language; Android or AppCompat persists it and recreates activities. */
    suspend fun setLanguage(code: String)
}
