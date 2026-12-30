package com.aragabz.androidtemplate.core.flags.di

import com.aragabz.androidtemplate.core.flags.DefaultFeatureFlagManager
import com.aragabz.androidtemplate.core.flags.FeatureFlagManager
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Release builds: flags are their defaults; stored debug overrides are ignored (see src/debug).
 */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class FeatureFlagsModule {
    @Binds
    abstract fun bindFeatureFlagManager(impl: DefaultFeatureFlagManager): FeatureFlagManager
}
