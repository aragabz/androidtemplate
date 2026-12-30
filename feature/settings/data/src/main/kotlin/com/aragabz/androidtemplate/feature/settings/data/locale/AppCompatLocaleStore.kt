package com.aragabz.androidtemplate.feature.settings.data.locale

import android.content.ComponentCallbacks
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.ConfigurationCompat
import androidx.core.os.LocaleListCompat
import com.aragabz.androidtemplate.core.common.di.MainDispatcher
import com.aragabz.androidtemplate.feature.settings.domain.model.AppLanguage
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppCompatLocaleStore
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        @MainDispatcher private val mainDispatcher: CoroutineDispatcher,
    ) : AppLocaleStore {
        // Below API 33 AppCompat applies a new locale per activity, so the application's configuration
        // doesn't change: our own writes trigger a re-read too.
        private val writes = MutableStateFlow(0)

        override val language: Flow<String> =
            merge(configurationChanges(), writes)
                .map {
                    resolveAppLanguage(
                        appLocales = AppCompatDelegate.getApplicationLocales().toList(),
                        systemLocales = ConfigurationCompat.getLocales(Resources.getSystem().configuration).toList(),
                    )
                }.distinctUntilChanged()

        override suspend fun setLanguage(code: String) {
            // AppCompat recreates activities below API 33, which must happen on the main thread.
            withContext(mainDispatcher) {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(code))
            }
            writes.update { it + 1 }
        }

        /** Emits on collection and on each configuration change, which a system-side language change causes. */
        private fun configurationChanges(): Flow<Unit> =
            callbackFlow {
                val callbacks =
                    object : ComponentCallbacks {
                        override fun onConfigurationChanged(newConfig: Configuration) {
                            trySend(Unit)
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onLowMemory() = Unit
                    }
                context.registerComponentCallbacks(callbacks)
                send(Unit)
                awaitClose { context.unregisterComponentCallbacks(callbacks) }
            }
    }

private fun LocaleListCompat.toList(): List<Locale> = (0 until size()).mapNotNull(::get)

/**
 * The language the app is shown in: the per-app choice if there is one; otherwise the first system language
 * the app is translated into, as Android's resource lookup picks it; otherwise the default (English)
 * resources.
 */
internal fun resolveAppLanguage(
    appLocales: List<Locale>,
    systemLocales: List<Locale>,
): String {
    val candidates = appLocales.ifEmpty { systemLocales }
    val supported = AppLanguage.entries.map { it.code }
    return candidates.firstNotNullOfOrNull { locale -> supported.firstOrNull { it == locale.language } }
        ?: AppLanguage.ENGLISH.code
}
