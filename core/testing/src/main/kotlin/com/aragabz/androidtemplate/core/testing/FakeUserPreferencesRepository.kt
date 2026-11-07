package com.aragabz.androidtemplate.core.testing

import com.aragabz.androidtemplate.core.datastore.UserPreferencesRepository
import com.aragabz.androidtemplate.core.datastore.model.AppTheme
import com.aragabz.androidtemplate.core.datastore.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * In-memory [UserPreferencesRepository]. Set [preferences] directly to arrange a test; writes update it.
 */
class FakeUserPreferencesRepository(
    initial: UserPreferences = UserPreferences(),
) : UserPreferencesRepository {
    val preferences = MutableStateFlow(initial)

    override val userPreferences: Flow<UserPreferences> = preferences

    override suspend fun updateTheme(theme: AppTheme) {
        preferences.value = preferences.value.copy(theme = theme)
    }

    override suspend fun updateLanguage(language: String) {
        preferences.value = preferences.value.copy(language = language)
    }
}
