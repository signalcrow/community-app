package com.signalcrow.signalcrow.service

import com.signalcrow.signalcrow.model.CellularSignalSnapshot

internal interface CellularSignalService {
    suspend fun readSnapshot(): CellularSignalSnapshot
    fun hasPermission(): Boolean
    fun requestPermission(onResult: (Boolean) -> Unit)
}
