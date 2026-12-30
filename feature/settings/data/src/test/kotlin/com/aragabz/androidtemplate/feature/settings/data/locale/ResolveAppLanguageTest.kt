package com.aragabz.androidtemplate.feature.settings.data.locale

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class ResolveAppLanguageTest {
    private val spanish = Locale.forLanguageTag("es-MX")
    private val french = Locale.FRENCH

    @Test
    fun `the per-app language wins over the system languages`() {
        assertEquals("es", resolveAppLanguage(appLocales = listOf(spanish), systemLocales = listOf(Locale.ENGLISH)))
    }

    @Test
    fun `without a per-app language the first translated system language is shown`() {
        assertEquals("es", resolveAppLanguage(appLocales = emptyList(), systemLocales = listOf(french, spanish)))
    }

    @Test
    fun `untranslated languages fall back to the default English resources`() {
        assertEquals("en", resolveAppLanguage(appLocales = emptyList(), systemLocales = listOf(french)))
        assertEquals("en", resolveAppLanguage(appLocales = emptyList(), systemLocales = emptyList()))
    }
}
