package com.signalcrow.signalcrow.service

import com.signalcrow.signalcrow.model.CellularSignalSnapshot
import com.signalcrow.signalcrow.model.SignalPermissionStatus

internal class WebCellularSignalService : CellularSignalService {
    override fun hasPermission(): Boolean = true

    override fun requestPermission(onResult: (Boolean) -> Unit) {
        onResult(true)
    }

    override suspend fun readSnapshot(): CellularSignalSnapshot = CellularSignalSnapshot(
        permissionStatus = SignalPermissionStatus.RESTRICTED_BY_OS,
        platformLimitationMessage = "El navegador web no permite acceder a métricas de radio celular (RSRP, PCI, EARFCN o Cell ID). Usa la app en Android para ver los datos de señal en tiempo real.",
        servingCell = null,
        neighborCells = emptyList(),
        updatedAtMs = currentTimeMillis(),
    )
}
