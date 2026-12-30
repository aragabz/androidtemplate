package com.aragabz.androidtemplate.core.flags

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Release implementation of [FeatureFlagManager]: every flag is its [Feature.defaultValue]. Overrides are
 * a debug tool, so release builds neither read nor write them. To drive flags remotely, replace this with a
 * manager backed by your remote-config service.
 */
@Singleton
class DefaultFeatureFlagManager
    @Inject
    constructor() : FeatureFlagManager {
        override suspend fun isEnabled(feature: Feature): Boolean = feature.defaultValue

        override fun observeFeature(feature: Feature): Flow<Boolean> = flowOf(feature.defaultValue)

        override suspend fun setOverride(
            feature: Feature,
            enabled: Boolean,
        ) = Unit

        override suspend fun clearOverride(feature: Feature) = Unit

        override suspend fun clearAllOverrides() = Unit
    }
