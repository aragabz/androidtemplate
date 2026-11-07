package com.aragabz.androidtemplate.core.designsystem.util

import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.DpSize

/**
 * The [WindowSizeClass] of the window hosting this composition.
 *
 * Reads [LocalWindowInfo], so it recomposes on resize (multi-window, foldables, rotation) and works
 * the same in activities, previews and tests.
 */
@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun rememberWindowSizeClass(): WindowSizeClass {
    val containerSize = LocalWindowInfo.current.containerSize
    val density = LocalDensity.current

    return remember(containerSize, density) {
        val size = with(density) { DpSize(containerSize.width.toDp(), containerSize.height.toDp()) }
        WindowSizeClass.calculateFromSize(size)
    }
}
