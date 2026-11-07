package com.aragabz.androidtemplate

import com.aragabz.androidtemplate.core.datastore.model.AppTheme

/**
 * App-level state: the native splash stays on screen while [Loading].
 */
sealed interface MainUiState {
    data object Loading : MainUiState

    /**
     * @param theme the user's stored theme, so the first frame is drawn in the right one.
     */
    data class Ready(
        val theme: AppTheme,
    ) : MainUiState
}
