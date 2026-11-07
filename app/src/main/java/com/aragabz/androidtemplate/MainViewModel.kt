package com.aragabz.androidtemplate

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aragabz.androidtemplate.core.datastore.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * App-level state: theme and language changes.
 */
@HiltViewModel
class MainViewModel
    @Inject
    constructor(
        userPreferencesRepository: UserPreferencesRepository,
    ) : ViewModel() {
        val uiState: StateFlow<MainUiState> =
            userPreferencesRepository.userPreferences
                .map<_, MainUiState> { MainUiState.Ready(theme = it.theme) }
                .stateIn(viewModelScope, SharingStarted.Eagerly, MainUiState.Loading)

        /**
         * Languages picked in settings. The stored value is skipped, so a user who never picked a language keeps
         * the system one; Android/AppCompat persist each applied choice.
         */
        val languageChanges: Flow<String> =
            userPreferencesRepository.userPreferences
                .map { it.language }
                .distinctUntilChanged()
                .drop(1)
    }
