package com.aragabz.androidtemplate.core.datastore

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.aragabz.androidtemplate.core.datastore.model.AppTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UserPreferencesRepositoryImplAndroidTest {
    private lateinit var repository: UserPreferencesRepositoryImpl

    @Before
    fun setUp() =
        runBlocking {
            repository = UserPreferencesRepositoryImpl(context = ApplicationProvider.getApplicationContext())
            repository.updateTheme(AppTheme.SYSTEM)
            repository.updateLanguage("en")
        }

    @Test
    fun persistsUpdatedPreferences() =
        runBlocking {
            repository.updateTheme(AppTheme.DARK)
            repository.updateLanguage("ar")

            val preferences = repository.userPreferences.first()

            assertEquals(AppTheme.DARK, preferences.theme)
            assertEquals("ar", preferences.language)
        }
}
