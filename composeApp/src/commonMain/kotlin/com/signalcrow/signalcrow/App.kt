package com.signalcrow.signalcrow

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.signalcrow.signalcrow.designsystem.LocalScThemeController
import com.signalcrow.signalcrow.designsystem.ScTheme
import com.signalcrow.signalcrow.designsystem.ScThemeController
import com.signalcrow.signalcrow.designsystem.ScThemeData
import com.signalcrow.signalcrow.designsystem.ScThemePreferences
import com.signalcrow.signalcrow.designsystem.components.LocalScToast
import com.signalcrow.signalcrow.designsystem.components.ScToastController
import com.signalcrow.signalcrow.designsystem.components.ScToastHost
import com.signalcrow.signalcrow.screens.HomeScreen
import com.signalcrow.signalcrow.service.AntennaCacheService
import com.signalcrow.signalcrow.service.CachedCamera
import com.signalcrow.signalcrow.service.CellularSignalService
import com.signalcrow.signalcrow.service.OpenFreeMapStyle

@Composable
internal fun SignalCrowApp(
    cacheService: AntennaCacheService,
    signalService: CellularSignalService,
    initialCamera: CachedCamera = remember { cacheService.loadCamera() },
    initialStyle: OpenFreeMapStyle = remember { cacheService.loadStyle() },
    initialThemePreferences: ScThemePreferences = remember { cacheService.loadThemePreferences() },
) {
    val systemIsDark = isSystemInDarkTheme()
    var themePreferences by remember { mutableStateOf(initialThemePreferences) }
    val activePreset = themePreferences.resolvePreset(systemIsDark)
    // Instant theme switching (no crossfades, per DESIGN.md Section 2)
    val scTheme = remember(activePreset) { ScThemeData.fromPreset(activePreset) }
    val themeController = remember(themePreferences, activePreset) {
        ScThemeController(
            preferences = themePreferences,
            activePreset = activePreset,
            onUpdate = { updated ->
                themePreferences = updated
                cacheService.saveThemePreferences(updated)
            },
        )
    }
    val toastController = remember { ScToastController() }

    ScTheme(data = scTheme) {
        CompositionLocalProvider(
            LocalScThemeController provides themeController,
            LocalScToast provides toastController,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                HomeScreen(
                    cacheService = cacheService,
                    signalService = signalService,
                    initialCamera = initialCamera,
                    initialStyle = initialStyle,
                )
                ScToastHost(controller = toastController)
            }
        }
    }
}
