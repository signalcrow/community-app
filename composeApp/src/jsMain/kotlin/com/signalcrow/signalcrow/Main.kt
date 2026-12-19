package com.signalcrow.signalcrow

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.signalcrow.signalcrow.service.WebCellularSignalService
import com.signalcrow.signalcrow.service.createWebAntennaCacheService
import kotlinx.browser.document
import org.jetbrains.skiko.wasm.onWasmReady

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    onWasmReady {
        val root = document.getElementById("root") ?: document.body ?: return@onWasmReady
        val cacheService = createWebAntennaCacheService()
        val signalService = WebCellularSignalService()
        ComposeViewport(root) {
            SignalCrowApp(
                cacheService = cacheService,
                signalService = signalService,
            )
        }
    }
}
