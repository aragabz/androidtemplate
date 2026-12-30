package com.aragabz.androidtemplate

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aragabz.androidtemplate.core.datastore.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * App-level state: the theme. The language needs no app state: settings applies it as the per-app locale.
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
    }
