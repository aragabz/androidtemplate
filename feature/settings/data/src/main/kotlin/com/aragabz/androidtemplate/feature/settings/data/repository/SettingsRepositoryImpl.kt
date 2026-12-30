package com.aragabz.androidtemplate.feature.settings.data.repository

import com.aragabz.androidtemplate.core.common.error.runSuspendCatching
import com.aragabz.androidtemplate.core.common.result.AppResult
import com.aragabz.androidtemplate.core.datastore.UserPreferencesRepository
import com.aragabz.androidtemplate.core.datastore.model.AppTheme
import com.aragabz.androidtemplate.feature.settings.data.locale.AppLocaleStore
import com.aragabz.androidtemplate.feature.settings.domain.model.SettingsPreferences
import com.aragabz.androidtemplate.feature.settings.domain.model.ThemePreference
import com.aragabz.androidtemplate.feature.settings.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl
    @Inject
    constructor(
        private val userPreferencesRepository: UserPreferencesRepository,
        private val appLocaleStore: AppLocaleStore,
    ) : SettingsRepository {
        override fun observeSettings(): Flow<SettingsPreferences> =
            combine(userPreferencesRepository.userPreferences, appLocaleStore.language) { prefs, language ->
                SettingsPreferences(
                    theme =
                        when (prefs.theme) {
                            AppTheme.SYSTEM -> ThemePreference.SYSTEM
                            AppTheme.LIGHT -> ThemePreference.LIGHT
                            AppTheme.DARK -> ThemePreference.DARK
                        },
                    language = language,
                )
            }

        override fun updateTheme(theme: ThemePreference): Flow<AppResult<Unit>> =
            flow {
                emit(AppResult.Loading)
                runSuspendCatching {
                    userPreferencesRepository.updateTheme(
                        when (theme) {
                            ThemePreference.SYSTEM -> AppTheme.SYSTEM
                            ThemePreference.LIGHT -> AppTheme.LIGHT
                            ThemePreference.DARK -> AppTheme.DARK
                        },
                    )
                }.onSuccess {
                    emit(AppResult.Success(Unit))
                }.onFailure {
                    emit(AppResult.Error(it))
                }
            }

        override fun updateLanguage(language: String): Flow<AppResult<Unit>> =
            flow {
                emit(AppResult.Loading)
                runSuspendCatching {
                    appLocaleStore.setLanguage(language)
                }.onSuccess {
                    emit(AppResult.Success(Unit))
                }.onFailure {
                    emit(AppResult.Error(it))
                }
            }
    }
