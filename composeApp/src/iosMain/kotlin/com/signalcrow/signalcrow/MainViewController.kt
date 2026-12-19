package com.signalcrow.signalcrow

import androidx.compose.ui.window.ComposeUIViewController
import com.signalcrow.signalcrow.service.IosCellularSignalService
import com.signalcrow.signalcrow.service.createIosAntennaCacheService
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController {
    val cacheService = createIosAntennaCacheService()
    val signalService = IosCellularSignalService()
    val initialCamera = cacheService.loadCamera()
    val initialStyle = cacheService.loadStyle()

    return ComposeUIViewController {
        SignalCrowApp(
            cacheService = cacheService,
            signalService = signalService,
            initialCamera = initialCamera,
            initialStyle = initialStyle,
        )
    }
}
