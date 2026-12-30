package com.aragabz.androidtemplate.feature.settings.data.locale

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeAppLocaleStore(
    initial: String = "en",
) : AppLocaleStore {
    val current = MutableStateFlow(initial)

    override val language: Flow<String> = current

    override suspend fun setLanguage(code: String) {
        current.value = code
    }
}
