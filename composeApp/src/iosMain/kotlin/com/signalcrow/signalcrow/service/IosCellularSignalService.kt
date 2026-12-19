package com.signalcrow.signalcrow.service

import com.signalcrow.signalcrow.model.CellularSignalSnapshot
import com.signalcrow.signalcrow.model.CellularTechnology
import com.signalcrow.signalcrow.model.ServingCellInfo
import com.signalcrow.signalcrow.model.SignalPermissionStatus
import platform.CoreTelephony.CTCarrier
import platform.CoreTelephony.CTRadioAccessTechnologyEdge
import platform.CoreTelephony.CTRadioAccessTechnologyGPRS
import platform.CoreTelephony.CTRadioAccessTechnologyHSDPA
import platform.CoreTelephony.CTRadioAccessTechnologyHSUPA
import platform.CoreTelephony.CTRadioAccessTechnologyLTE
import platform.CoreTelephony.CTRadioAccessTechnologyNR
import platform.CoreTelephony.CTRadioAccessTechnologyNRNSA
import platform.CoreTelephony.CTRadioAccessTechnologyWCDMA
import platform.CoreTelephony.CTTelephonyNetworkInfo

internal class IosCellularSignalService : CellularSignalService {

    private val networkInfo = CTTelephonyNetworkInfo()

    override fun hasPermission(): Boolean = true

    override fun requestPermission(onResult: (Boolean) -> Unit) {
        onResult(true)
    }

    override suspend fun readSnapshot(): CellularSignalSnapshot {
        val now = currentTimeMillis()
        val radioMap = networkInfo.serviceCurrentRadioAccessTechnology
        val firstRadio = radioMap?.values?.firstOrNull() as? String
        val tech = mapRadioTechnology(firstRadio)

        val carriers = networkInfo.serviceSubscriberCellularProviders
        val firstCarrier = carriers?.values?.firstOrNull() as? CTCarrier
        val carrierName = firstCarrier?.carrierName?.takeIf { it.isNotBlank() && it != "--" }
        val mcc = firstCarrier?.mobileCountryCode?.takeIf { it.isNotBlank() && it != "65535" }
        val mnc = firstCarrier?.mobileNetworkCode?.takeIf { it.isNotBlank() && it != "65535" }

        val servingCell = if (tech != CellularTechnology.UNKNOWN || carrierName != null) {
            ServingCellInfo(
                technology = tech,
                operatorName = carrierName,
                mcc = mcc,
                mnc = mnc,
                primaryMetricLabel = when (tech) {
                    CellularTechnology.NR_SA, CellularTechnology.NR_NSA -> "SS-RSRP"
                    CellularTechnology.LTE -> "RSRP"
                    CellularTechnology.WCDMA -> "RSCP"
                    else -> "RSSI"
                },
            )
        } else {
            null
        }

        return CellularSignalSnapshot(
            permissionStatus = SignalPermissionStatus.RESTRICTED_BY_OS,
            platformLimitationMessage = "iOS restringe el acceso a métricas RF en bruto (RSRP, PCI, EARFCN y Cell ID) en apps estándar. Puedes ver detalles completos en Android o marcando *3001#12345#* (Field Test).",
            servingCell = servingCell,
            neighborCells = emptyList(),
            updatedAtMs = now,
        )
    }

    private fun mapRadioTechnology(raw: String?): CellularTechnology = when (raw) {
        CTRadioAccessTechnologyNR -> CellularTechnology.NR_SA
        CTRadioAccessTechnologyNRNSA -> CellularTechnology.NR_NSA
        CTRadioAccessTechnologyLTE -> CellularTechnology.LTE
        CTRadioAccessTechnologyWCDMA,
        CTRadioAccessTechnologyHSDPA,
        CTRadioAccessTechnologyHSUPA,
        -> CellularTechnology.WCDMA
        CTRadioAccessTechnologyGPRS,
        CTRadioAccessTechnologyEdge,
        -> CellularTechnology.GSM
        else -> CellularTechnology.UNKNOWN
    }
}
