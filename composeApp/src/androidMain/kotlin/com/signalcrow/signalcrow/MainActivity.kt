package com.signalcrow.signalcrow

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import com.signalcrow.signalcrow.service.AndroidCellularSignalService
import com.signalcrow.signalcrow.service.createAndroidAntennaCacheService

class MainActivity : ComponentActivity() {
    private var pendingPermissionCallback: ((Boolean) -> Unit)? = null

    private val signalPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { results ->
        val fineGranted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val phoneGranted = results[Manifest.permission.READ_PHONE_STATE] == true
        val callback = pendingPermissionCallback
        pendingPermissionCallback = null
        callback?.invoke(fineGranted && phoneGranted)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val cacheService = createAndroidAntennaCacheService(applicationContext)
        val signalService = AndroidCellularSignalService(
            context = applicationContext,
            permissionRequester = { permissions, onResult ->
                pendingPermissionCallback = onResult
                signalPermissionLauncher.launch(permissions)
            },
        )
        val initialCamera = cacheService.loadCamera()
        val initialStyle = cacheService.loadStyle()

        setContent {
            SignalCrowApp(
                cacheService = cacheService,
                signalService = signalService,
                initialCamera = initialCamera,
                initialStyle = initialStyle,
            )
        }
    }
}
