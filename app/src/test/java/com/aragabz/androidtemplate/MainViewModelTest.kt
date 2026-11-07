package com.aragabz.androidtemplate

import com.aragabz.androidtemplate.core.datastore.UserPreferencesRepository
import com.aragabz.androidtemplate.core.datastore.model.AppTheme
import com.aragabz.androidtemplate.core.datastore.model.UserPreferences
import com.aragabz.androidtemplate.core.testing.FakeUserPreferencesRepository
import com.aragabz.androidtemplate.core.testing.MainDispatcherRule
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MainViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val testDispatcher = mainDispatcherRule.dispatcher
    private val userPreferencesRepository = FakeUserPreferencesRepository()
    private val preferences = userPreferencesRepository.preferences

    @Test
    fun `is loading until preferences are read`() {
        val repository =
            object : UserPreferencesRepository by userPreferencesRepository {
                override val userPreferences = MutableSharedFlow<UserPreferences>()
            }

        assertEquals(MainUiState.Loading, MainViewModel(repository).uiState.value)
    }

    @Test
    fun `ready state follows the stored theme`() =
        runTest(testDispatcher) {
            preferences.value = UserPreferences(theme = AppTheme.DARK)
            val viewModel = MainViewModel(userPreferencesRepository)
            advanceUntilIdle()

            assertEquals(MainUiState.Ready(theme = AppTheme.DARK), viewModel.uiState.value)

            preferences.value = preferences.value.copy(theme = AppTheme.LIGHT)
            advanceUntilIdle()

            assertEquals(MainUiState.Ready(theme = AppTheme.LIGHT), viewModel.uiState.value)
        }

    @Test
    fun `language changes skip the stored value`() =
        runTest(testDispatcher) {
            val viewModel = MainViewModel(userPreferencesRepository)
            val languages = mutableListOf<String>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.languageChanges.collect { languages += it }
            }
            advanceUntilIdle()

            preferences.value = preferences.value.copy(language = "es")
            advanceUntilIdle()

            assertEquals(listOf("es"), languages)
        }
}
