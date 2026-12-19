package com.signalcrow.signalcrow.service

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.CellIdentityGsm
import android.telephony.CellIdentityLte
import android.telephony.CellIdentityNr
import android.telephony.CellIdentityWcdma
import android.telephony.CellInfo
import android.telephony.CellInfoGsm
import android.telephony.CellInfoLte
import android.telephony.CellInfoNr
import android.telephony.CellInfoWcdma
import android.telephony.CellSignalStrengthLte
import android.telephony.CellSignalStrengthNr
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat
import com.signalcrow.signalcrow.model.CellularSignalSnapshot
import com.signalcrow.signalcrow.model.CellularTechnology
import com.signalcrow.signalcrow.model.NeighborCellInfo
import com.signalcrow.signalcrow.model.RfBandCalculator
import com.signalcrow.signalcrow.model.ServingCellInfo
import com.signalcrow.signalcrow.model.SignalPermissionStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

internal class AndroidCellularSignalService(
    private val context: Context,
    private val permissionRequester: ((Array<String>, (Boolean) -> Unit) -> Unit)? = null,
) : CellularSignalService {

    private val appContext = context.applicationContext

    private val telephonyManager: TelephonyManager?
        get() = appContext.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager

    override fun hasPermission(): Boolean {
        val hasFineLocation = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        val hasPhoneState = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.READ_PHONE_STATE,
        ) == PackageManager.PERMISSION_GRANTED
        return hasFineLocation && hasPhoneState
    }

    override fun requestPermission(onResult: (Boolean) -> Unit) {
        if (hasPermission()) {
            onResult(true)
            return
        }
        val requester = permissionRequester
        if (requester == null) {
            onResult(false)
            return
        }
        requester(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.READ_PHONE_STATE,
            ),
            onResult,
        )
    }

    @SuppressLint("MissingPermission")
    override suspend fun readSnapshot(): CellularSignalSnapshot = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val tm = telephonyManager ?: return@withContext CellularSignalSnapshot(
            permissionStatus = SignalPermissionStatus.GRANTED,
            platformLimitationMessage = "Este dispositivo no dispone de módem celular.",
            updatedAtMs = now,
        )

        if (!hasPermission()) {
            val basicOperator = tm.networkOperatorName?.takeIf { it.isNotBlank() }
                ?: tm.simOperatorName?.takeIf { it.isNotBlank() }
            return@withContext CellularSignalSnapshot(
                permissionStatus = SignalPermissionStatus.DENIED,
                servingCell = basicOperator?.let {
                    ServingCellInfo(
                        operatorName = it,
                        simOperatorName = tm.simOperatorName?.takeIf { s -> s.isNotBlank() },
                        isRoaming = tm.isNetworkRoaming,
                    )
                },
                updatedAtMs = now,
            )
        }

        val cellInfos = fetchFreshCellInfo(tm)
        val operatorName = tm.networkOperatorName?.takeIf { it.isNotBlank() }
            ?: tm.simOperatorName?.takeIf { it.isNotBlank() }
        val simOperatorName = tm.simOperatorName?.takeIf { it.isNotBlank() }
        val isRoaming = tm.isNetworkRoaming
        val fallbackTech = readFallbackTechnology(tm)

        val registered = cellInfos.filter { it.isRegistered }
        val unregistered = cellInfos.filterNot { it.isRegistered }

        // Detect 5G NSA: registered LTE + secondary NR cell present
        val nrCell = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            registered.firstOrNull { it is CellInfoNr }
                ?: unregistered.firstOrNull { it is CellInfoNr }
        } else {
            null
        }
        val primaryRegistered = registered.firstOrNull {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && it is CellInfoNr
        } ?: registered.firstOrNull { it is CellInfoLte }
            ?: registered.firstOrNull { it is CellInfoWcdma }
            ?: registered.firstOrNull { it is CellInfoGsm }
            ?: registered.firstOrNull()

        val servingCell = if (primaryRegistered != null) {
            parseServingCell(
                cell = primaryRegistered,
                secondaryNrCell = if (primaryRegistered is CellInfoLte && nrCell != null) nrCell else null,
                operatorName = operatorName,
                simOperatorName = simOperatorName,
                isRoaming = isRoaming,
                fallbackTech = fallbackTech,
            )
        } else {
            buildFallbackServingCell(
                tm = tm,
                operatorName = operatorName,
                simOperatorName = simOperatorName,
                isRoaming = isRoaming,
                fallbackTech = fallbackTech,
            )
        }

        val neighbors = unregistered
            .mapNotNull { parseNeighborCell(it) }
            .sortedByDescending { it.dbm ?: Int.MIN_VALUE }
            .take(12)

        CellularSignalSnapshot(
            permissionStatus = SignalPermissionStatus.GRANTED,
            servingCell = servingCell,
            neighborCells = neighbors,
            updatedAtMs = now,
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchFreshCellInfo(tm: TelephonyManager): List<CellInfo> {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val fresh = withTimeoutOrNull(1500L) {
                suspendCancellableCoroutine<List<CellInfo>?> { cont ->
                    try {
                        tm.requestCellInfoUpdate(
                            appContext.mainExecutor,
                            object : TelephonyManager.CellInfoCallback() {
                                override fun onCellInfo(cellInfo: MutableList<CellInfo>) {
                                    if (cont.isActive) cont.resume(cellInfo)
                                }

                                override fun onError(errorCode: Int, detail: Throwable?) {
                                    if (cont.isActive) cont.resume(null)
                                }
                            },
                        )
                    } catch (_: Throwable) {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            }
            if (!fresh.isNullOrEmpty()) return fresh
        }
        return try {
            tm.allCellInfo.orEmpty()
        } catch (_: Throwable) {
            emptyList()
        }
    }

    @SuppressLint("MissingPermission")
    private fun readFallbackTechnology(tm: TelephonyManager): CellularTechnology {
        val type = try {
            tm.dataNetworkType
        } catch (_: Throwable) {
            TelephonyManager.NETWORK_TYPE_UNKNOWN
        }
        return when (type) {
            TelephonyManager.NETWORK_TYPE_NR -> CellularTechnology.NR_SA
            TelephonyManager.NETWORK_TYPE_LTE -> CellularTechnology.LTE
            TelephonyManager.NETWORK_TYPE_UMTS,
            TelephonyManager.NETWORK_TYPE_HSDPA,
            TelephonyManager.NETWORK_TYPE_HSUPA,
            TelephonyManager.NETWORK_TYPE_HSPA,
            TelephonyManager.NETWORK_TYPE_HSPAP,
            -> CellularTechnology.WCDMA
            TelephonyManager.NETWORK_TYPE_GPRS,
            TelephonyManager.NETWORK_TYPE_EDGE,
            TelephonyManager.NETWORK_TYPE_GSM,
            -> CellularTechnology.GSM
            else -> CellularTechnology.UNKNOWN
        }
    }

    private fun buildFallbackServingCell(
        tm: TelephonyManager,
        operatorName: String?,
        simOperatorName: String?,
        isRoaming: Boolean,
        fallbackTech: CellularTechnology,
    ): ServingCellInfo {
        val plmn = tm.networkOperator?.takeIf { it.length >= 5 }
        val mcc = plmn?.substring(0, 3)
        val mnc = plmn?.substring(3)
        val signalStrength = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) tm.signalStrength else null
        val level = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) signalStrength?.level ?: 0 else 0
        val firstDbm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            signalStrength?.cellSignalStrengths?.firstOrNull()?.dbm?.let(::cleanDbm)
        } else {
            null
        }
        return ServingCellInfo(
            technology = fallbackTech,
            operatorName = operatorName,
            simOperatorName = simOperatorName,
            mcc = mcc,
            mnc = mnc,
            isRoaming = isRoaming,
            primaryDbm = firstDbm,
            primaryMetricLabel = when (fallbackTech) {
                CellularTechnology.NR_SA, CellularTechnology.NR_NSA -> "SS-RSRP"
                CellularTechnology.LTE -> "RSRP"
                CellularTechnology.WCDMA -> "RSCP"
                else -> "RSSI"
            },
            level = level,
        )
    }

    private fun parseServingCell(
        cell: CellInfo,
        secondaryNrCell: CellInfo?,
        operatorName: String?,
        simOperatorName: String?,
        isRoaming: Boolean,
        fallbackTech: CellularTechnology,
    ): ServingCellInfo {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && cell is CellInfoNr) {
            val id = cell.cellIdentity as? CellIdentityNr
            val sig = cell.cellSignalStrength as? CellSignalStrengthNr
            val nrarfcn = id?.nrarfcn?.let(::cleanNonNegativeInt)
            val bandInfo = nrarfcn?.let { RfBandCalculator.fromNrArfcn(it) }
            val rsrp = sig?.ssRsrp?.let(::cleanDbm) ?: sig?.csiRsrp?.let(::cleanDbm) ?: sig?.dbm?.let(::cleanDbm)
            val rsrq = sig?.ssRsrq?.let(::cleanDb) ?: sig?.csiRsrq?.let(::cleanDb)
            val sinr = sig?.ssSinr?.let(::cleanSinr) ?: sig?.csiSinr?.let(::cleanSinr)
            return ServingCellInfo(
                technology = CellularTechnology.NR_SA,
                operatorName = operatorName ?: id?.operatorAlphaLong?.toString(),
                simOperatorName = simOperatorName,
                mcc = id?.mccString,
                mnc = id?.mncString,
                isRoaming = isRoaming,
                primaryDbm = rsrp,
                primaryMetricLabel = "SS-RSRP",
                rsrqDb = rsrq,
                sinrDb = sinr,
                level = sig?.level ?: 0,
                band = bandInfo?.name,
                frequencyMhz = bandInfo?.downlinkMhz,
                arfcn = nrarfcn,
                arfcnLabel = "NR-ARFCN",
                pci = id?.pci?.let(::cleanNonNegativeInt),
                pciLabel = "PCI",
                tac = id?.tac?.let(::cleanNonNegativeInt),
                tacLabel = "TAC",
                cellId = id?.nci?.let(::cleanNonNegativeLong),
            )
        }

        if (cell is CellInfoLte) {
            val id: CellIdentityLte = cell.cellIdentity
            val sig: CellSignalStrengthLte = cell.cellSignalStrength
            val earfcn = cleanNonNegativeInt(id.earfcn)
            val bandInfo = earfcn?.let { RfBandCalculator.fromEarfcn(it) }
            val ci = cleanNonNegativeInt(id.ci)
            val bandwidthKhz = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                cleanPositiveInt(id.bandwidth)
            } else {
                null
            }
            val mcc = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) id.mccString else cleanNonNegativeInt(id.mcc)?.toString()
            val mnc = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) id.mncString else cleanNonNegativeInt(id.mnc)?.toString()

            val rsrp = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) cleanDbm(sig.rsrp) else cleanDbm(sig.dbm)
            val rsrq = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) cleanDb(sig.rsrq) else null
            val sinr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) cleanSinr(sig.rssnr) else null
            val rssi = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) cleanDbm(sig.rssi) else null
            val cqi = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) cleanNonNegativeInt(sig.cqi) else null
            val ta = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) cleanNonNegativeInt(sig.timingAdvance) else null

            var nrBand: String? = null
            var nrDbm: Int? = null
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && secondaryNrCell is CellInfoNr) {
                val nrId = secondaryNrCell.cellIdentity as? CellIdentityNr
                val nrSig = secondaryNrCell.cellSignalStrength as? CellSignalStrengthNr
                nrBand = nrId?.nrarfcn?.let(::cleanNonNegativeInt)?.let { RfBandCalculator.fromNrArfcn(it)?.name }
                nrDbm = nrSig?.ssRsrp?.let(::cleanDbm) ?: nrSig?.dbm?.let(::cleanDbm)
            }

            val isNsa = nrBand != null || nrDbm != null || fallbackTech == CellularTechnology.NR_SA

            return ServingCellInfo(
                technology = if (isNsa) CellularTechnology.NR_NSA else CellularTechnology.LTE,
                operatorName = operatorName ?: if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) id.operatorAlphaLong?.toString() else null,
                simOperatorName = simOperatorName,
                mcc = mcc,
                mnc = mnc,
                isRoaming = isRoaming,
                primaryDbm = rsrp,
                primaryMetricLabel = "RSRP",
                rsrqDb = rsrq,
                sinrDb = sinr,
                rssiDbm = rssi,
                cqi = cqi,
                timingAdvance = ta,
                level = sig.level,
                band = bandInfo?.name,
                frequencyMhz = bandInfo?.downlinkMhz,
                bandwidthKhz = bandwidthKhz,
                arfcn = earfcn,
                arfcnLabel = "EARFCN",
                pci = cleanNonNegativeInt(id.pci),
                pciLabel = "PCI",
                tac = cleanNonNegativeInt(id.tac),
                tacLabel = "TAC",
                cellId = ci?.toLong(),
                enodebId = ci?.let { RfBandCalculator.extractLteEnodebId(it) },
                sectorId = ci?.let { RfBandCalculator.extractLteSectorId(it) },
                secondaryNrBand = nrBand,
                secondaryNrDbm = nrDbm,
            )
        }

        if (cell is CellInfoWcdma) {
            val id: CellIdentityWcdma = cell.cellIdentity
            val sig = cell.cellSignalStrength
            val uarfcn = cleanPositiveInt(id.uarfcn)
            val bandInfo = uarfcn?.let { RfBandCalculator.fromUarfcn(it) }
            val mcc = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) id.mccString else cleanNonNegativeInt(id.mcc)?.toString()
            val mnc = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) id.mncString else cleanNonNegativeInt(id.mnc)?.toString()
            return ServingCellInfo(
                technology = CellularTechnology.WCDMA,
                operatorName = operatorName,
                simOperatorName = simOperatorName,
                mcc = mcc,
                mnc = mnc,
                isRoaming = isRoaming,
                primaryDbm = cleanDbm(sig.dbm),
                primaryMetricLabel = "RSCP",
                level = sig.level,
                band = bandInfo?.name,
                frequencyMhz = bandInfo?.downlinkMhz,
                arfcn = uarfcn,
                arfcnLabel = "UARFCN",
                pci = cleanNonNegativeInt(id.psc),
                pciLabel = "PSC",
                tac = cleanNonNegativeInt(id.lac),
                tacLabel = "LAC",
                cellId = cleanNonNegativeInt(id.cid)?.toLong(),
            )
        }

        if (cell is CellInfoGsm) {
            val id: CellIdentityGsm = cell.cellIdentity
            val sig = cell.cellSignalStrength
            val arfcn = cleanNonNegativeInt(id.arfcn)
            val bandInfo = arfcn?.let { RfBandCalculator.fromArfcn(it) }
            val mcc = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) id.mccString else cleanNonNegativeInt(id.mcc)?.toString()
            val mnc = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) id.mncString else cleanNonNegativeInt(id.mnc)?.toString()
            return ServingCellInfo(
                technology = CellularTechnology.GSM,
                operatorName = operatorName,
                simOperatorName = simOperatorName,
                mcc = mcc,
                mnc = mnc,
                isRoaming = isRoaming,
                primaryDbm = cleanDbm(sig.dbm),
                primaryMetricLabel = "RSSI",
                level = sig.level,
                band = bandInfo?.name,
                frequencyMhz = bandInfo?.downlinkMhz,
                arfcn = arfcn,
                arfcnLabel = "ARFCN",
                pci = cleanNonNegativeInt(id.bsic),
                pciLabel = "BSIC",
                tac = cleanNonNegativeInt(id.lac),
                tacLabel = "LAC",
                cellId = cleanNonNegativeInt(id.cid)?.toLong(),
            )
        }

        return ServingCellInfo(
            technology = fallbackTech,
            operatorName = operatorName,
            simOperatorName = simOperatorName,
            isRoaming = isRoaming,
        )
    }

    private fun parseNeighborCell(cell: CellInfo): NeighborCellInfo? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && cell is CellInfoNr) {
            val id = cell.cellIdentity as? CellIdentityNr ?: return null
            val sig = cell.cellSignalStrength as? CellSignalStrengthNr ?: return null
            val nrarfcn = cleanNonNegativeInt(id.nrarfcn)
            val bandInfo = nrarfcn?.let { RfBandCalculator.fromNrArfcn(it) }
            val dbm = cleanDbm(sig.ssRsrp) ?: cleanDbm(sig.dbm)
            return NeighborCellInfo(
                technology = CellularTechnology.NR_SA,
                band = bandInfo?.name,
                frequencyMhz = bandInfo?.downlinkMhz,
                pci = cleanNonNegativeInt(id.pci),
                arfcn = nrarfcn,
                dbm = dbm,
                rsrqDb = cleanDb(sig.ssRsrq),
            )
        }

        if (cell is CellInfoLte) {
            val id = cell.cellIdentity
            val sig = cell.cellSignalStrength
            val earfcn = cleanNonNegativeInt(id.earfcn)
            val bandInfo = earfcn?.let { RfBandCalculator.fromEarfcn(it) }
            val dbm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) cleanDbm(sig.rsrp) else cleanDbm(sig.dbm)
            val rsrq = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) cleanDb(sig.rsrq) else null
            return NeighborCellInfo(
                technology = CellularTechnology.LTE,
                band = bandInfo?.name,
                frequencyMhz = bandInfo?.downlinkMhz,
                pci = cleanNonNegativeInt(id.pci),
                arfcn = earfcn,
                dbm = dbm,
                rsrqDb = rsrq,
            )
        }

        if (cell is CellInfoWcdma) {
            val id = cell.cellIdentity
            val sig = cell.cellSignalStrength
            val uarfcn = cleanPositiveInt(id.uarfcn)
            val bandInfo = uarfcn?.let { RfBandCalculator.fromUarfcn(it) }
            return NeighborCellInfo(
                technology = CellularTechnology.WCDMA,
                band = bandInfo?.name,
                frequencyMhz = bandInfo?.downlinkMhz,
                pci = cleanNonNegativeInt(id.psc),
                arfcn = uarfcn,
                dbm = cleanDbm(sig.dbm),
            )
        }

        if (cell is CellInfoGsm) {
            val id = cell.cellIdentity
            val sig = cell.cellSignalStrength
            val arfcn = cleanNonNegativeInt(id.arfcn)
            val bandInfo = arfcn?.let { RfBandCalculator.fromArfcn(it) }
            return NeighborCellInfo(
                technology = CellularTechnology.GSM,
                band = bandInfo?.name,
                frequencyMhz = bandInfo?.downlinkMhz,
                pci = cleanNonNegativeInt(id.bsic),
                arfcn = arfcn,
                dbm = cleanDbm(sig.dbm),
            )
        }

        return null
    }

    private fun cleanDbm(value: Int): Int? =
        value.takeIf { it != Int.MAX_VALUE && it != Int.MIN_VALUE && it in -150..-20 }

    private fun cleanDb(value: Int): Int? =
        value.takeIf { it != Int.MAX_VALUE && it != Int.MIN_VALUE && it in -40..0 }

    private fun cleanSinr(value: Int): Int? =
        value.takeIf { it != Int.MAX_VALUE && it != Int.MIN_VALUE && it in -30..50 }

    private fun cleanNonNegativeInt(value: Int): Int? =
        value.takeIf { it >= 0 && it != Int.MAX_VALUE }

    private fun cleanPositiveInt(value: Int): Int? =
        value.takeIf { it > 0 && it != Int.MAX_VALUE }

    private fun cleanNonNegativeLong(value: Long): Long? =
        value.takeIf { it >= 0L && it != Long.MAX_VALUE }
}
