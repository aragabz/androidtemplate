package com.aragabz.androidtemplate.core.flags

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DebugFeatureFlagManagerTest {
    private enum class TestFlag(
        override val key: String,
        override val defaultValue: Boolean,
    ) : Feature {
        NEW_SCREEN("new_screen", false),
    }

    private val store =
        object : FeatureFlagStore {
            val overrides = MutableStateFlow<Map<String, Boolean>>(emptyMap())

            override fun getOverride(feature: Feature): Flow<Boolean?> = overrides.map { it[feature.key] }

            override suspend fun setOverride(
                feature: Feature,
                enabled: Boolean,
            ) {
                overrides.value += feature.key to enabled
            }

            override suspend fun clearOverride(feature: Feature) {
                overrides.value -= feature.key
            }

            override suspend fun clearAllOverrides() {
                overrides.value = emptyMap()
            }
        }

    private val manager = DebugFeatureFlagManager(store)

    @Test
    fun `a flag is its default until overridden, and again once the override is cleared`() =
        runTest {
            assertFalse(manager.isEnabled(TestFlag.NEW_SCREEN))

            manager.setOverride(TestFlag.NEW_SCREEN, enabled = true)
            assertTrue(manager.isEnabled(TestFlag.NEW_SCREEN))

            manager.clearOverride(TestFlag.NEW_SCREEN)
            assertFalse(manager.isEnabled(TestFlag.NEW_SCREEN))
        }
}
