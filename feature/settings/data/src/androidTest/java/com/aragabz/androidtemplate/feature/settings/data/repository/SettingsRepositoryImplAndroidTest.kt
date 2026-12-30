package com.aragabz.androidtemplate.feature.settings.data.repository

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.aragabz.androidtemplate.core.common.result.AppResult
import com.aragabz.androidtemplate.core.datastore.UserPreferencesRepositoryImpl
import com.aragabz.androidtemplate.core.datastore.model.AppTheme
import com.aragabz.androidtemplate.feature.settings.data.locale.AppCompatLocaleStore
import com.aragabz.androidtemplate.feature.settings.domain.model.ThemePreference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsRepositoryImplAndroidTest {
    private lateinit var preferencesRepository: UserPreferencesRepositoryImpl
    private lateinit var repository: SettingsRepositoryImpl

    @Before
    fun setUp() =
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            preferencesRepository = UserPreferencesRepositoryImpl(context)
            preferencesRepository.updateTheme(AppTheme.SYSTEM)
            repository = SettingsRepositoryImpl(preferencesRepository, AppCompatLocaleStore(context, Dispatchers.Main))
        }

    @After
    fun resetLanguage() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList())
        }
    }

    @Test
    fun updatesTheme_inDataStore_andLanguage_asTheAppLocale() =
        runBlocking {
            val themeResults = repository.updateTheme(ThemePreference.DARK).toList()
            val languageResults = repository.updateLanguage("es").toList()

            assertTrue(themeResults.first() is AppResult.Loading)
            assertTrue(themeResults.last() is AppResult.Success)
            assertTrue(languageResults.first() is AppResult.Loading)
            assertTrue(languageResults.last() is AppResult.Success)

            val settings = repository.observeSettings().first()
            assertEquals(ThemePreference.DARK, settings.theme)
            assertEquals("es", settings.language)
            assertEquals("es", AppCompatDelegate.getApplicationLocales().toLanguageTags())
        }
}
