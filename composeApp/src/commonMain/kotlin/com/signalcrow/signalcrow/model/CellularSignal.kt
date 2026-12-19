package com.signalcrow.signalcrow.model

import kotlin.math.round

internal enum class CellularTechnology(
    val shortLabel: String,
    val fullLabel: String,
) {
    NR_SA("5G SA", "5G New Radio (SA)"),
    NR_NSA("5G NSA", "5G Non-Standalone"),
    LTE("4G LTE", "4G LTE"),
    WCDMA("3G", "3G WCDMA / UMTS"),
    GSM("2G", "2G GSM"),
    UNKNOWN("—", "Sin red móvil"),
}

internal enum class SignalQuality(
    val label: String,
    val bars: Int,
) {
    EXCELLENT("Excelente", 4),
    GOOD("Buena", 3),
    FAIR("Moderada", 2),
    POOR("Débil", 1),
    NONE("Sin señal", 0),
}

internal enum class SignalPermissionStatus {
    GRANTED,
    DENIED,
    NOT_REQUIRED,
    RESTRICTED_BY_OS,
}

internal data class RfBandInfo(
    val name: String,
    val downlinkMhz: Double?,
    val duplexMode: String = "FDD",
)

internal data class ServingCellInfo(
    val technology: CellularTechnology = CellularTechnology.UNKNOWN,
    val operatorName: String? = null,
    val simOperatorName: String? = null,
    val mcc: String? = null,
    val mnc: String? = null,
    val isRoaming: Boolean = false,
    val primaryDbm: Int? = null,
    val primaryMetricLabel: String = "RSRP",
    val rsrqDb: Int? = null,
    val sinrDb: Int? = null,
    val rssiDbm: Int? = null,
    val cqi: Int? = null,
    val timingAdvance: Int? = null,
    val level: Int = 0,
    val band: String? = null,
    val frequencyMhz: Double? = null,
    val bandwidthKhz: Int? = null,
    val arfcn: Int? = null,
    val arfcnLabel: String = "EARFCN",
    val pci: Int? = null,
    val pciLabel: String = "PCI",
    val tac: Int? = null,
    val tacLabel: String = "TAC",
    val cellId: Long? = null,
    val enodebId: Int? = null,
    val sectorId: Int? = null,
    val secondaryNrBand: String? = null,
    val secondaryNrDbm: Int? = null,
) {
    val plmn: String?
        get() = if (!mcc.isNullOrBlank() && !mnc.isNullOrBlank()) "$mcc-$mnc" else null

    val quality: SignalQuality
        get() = RfBandCalculator.classifyQuality(technology, primaryDbm, level)

    val bandwidthMhzLabel: String?
        get() {
            val khz = bandwidthKhz ?: return null
            if (khz <= 0) return null
            val mhz = khz / 1000.0
            return if (mhz == mhz.toInt().toDouble()) {
                "${mhz.toInt()} MHz"
            } else {
                "${round(mhz * 10.0) / 10.0} MHz"
            }
        }
}

internal data class NeighborCellInfo(
    val technology: CellularTechnology,
    val band: String? = null,
    val frequencyMhz: Double? = null,
    val pci: Int? = null,
    val arfcn: Int? = null,
    val dbm: Int? = null,
    val rsrqDb: Int? = null,
    val quality: SignalQuality = RfBandCalculator.classifyQuality(technology, dbm),
)

internal data class SignalSample(
    val timestampMs: Long,
    val dbm: Int,
    val technology: CellularTechnology,
)

internal data class CellularSignalSnapshot(
    val permissionStatus: SignalPermissionStatus = SignalPermissionStatus.GRANTED,
    val platformLimitationMessage: String? = null,
    val servingCell: ServingCellInfo? = null,
    val neighborCells: List<NeighborCellInfo> = emptyList(),
    val updatedAtMs: Long = 0L,
    val isRefreshing: Boolean = false,
)

/**
 * 3GPP RF frequency / band conversion and signal quality helpers.
 */
internal object RfBandCalculator {

    private data class LteBandRange(
        val band: String,
        val fDlLowMhz: Double,
        val nOffsDl: Int,
        val minEarfcn: Int,
        val maxEarfcn: Int,
        val duplex: String = "FDD",
    )

    // Major European/Spanish and global E-UTRA operating bands (3GPP TS 36.101)
    private val lteBands = listOf(
        LteBandRange("B1", 2110.0, 0, 0, 599),
        LteBandRange("B2", 1930.0, 600, 600, 1199),
        LteBandRange("B3", 1805.0, 1200, 1200, 1949),
        LteBandRange("B4", 2110.0, 1950, 1950, 2399),
        LteBandRange("B5", 869.0, 2400, 2400, 2649),
        LteBandRange("B7", 2620.0, 2750, 2750, 3449),
        LteBandRange("B8", 925.0, 3450, 3450, 3799),
        LteBandRange("B12", 729.0, 5010, 5010, 5179),
        LteBandRange("B20", 791.0, 6150, 6150, 6449),
        LteBandRange("B28", 758.0, 9210, 9210, 9659),
        LteBandRange("B32", 1452.0, 9920, 9920, 10359, "SDL"),
        LteBandRange("B38", 2570.0, 37750, 37750, 38249, "TDD"),
        LteBandRange("B40", 2300.0, 38650, 38650, 39649, "TDD"),
        LteBandRange("B41", 2496.0, 39650, 39650, 41589, "TDD"),
        LteBandRange("B42", 3400.0, 41590, 41590, 43589, "TDD"),
        LteBandRange("B66", 2110.0, 66436, 66436, 67335),
    )

    fun fromEarfcn(earfcn: Int): RfBandInfo? {
        if (earfcn < 0) return null
        val match = lteBands.firstOrNull { earfcn in it.minEarfcn..it.maxEarfcn } ?: return null
        val freqMhz = round((match.fDlLowMhz + 0.1 * (earfcn - match.nOffsDl)) * 10.0) / 10.0
        return RfBandInfo(name = match.band, downlinkMhz = freqMhz, duplexMode = match.duplex)
    }

    /**
     * Converts a 5G NR-ARFCN to frequency (MHz) and common European/global NR band
     * per 3GPP TS 38.104 Section 5.4.2.1.
     */
    fun fromNrArfcn(nrarfcn: Int): RfBandInfo? {
        if (nrarfcn < 0 || nrarfcn > 3279165) return null
        val freqMhz = when {
            nrarfcn <= 599999 -> nrarfcn * 0.005
            nrarfcn <= 2016666 -> 3000.0 + (nrarfcn - 600000) * 0.015
            else -> 24250.08 + (nrarfcn - 2016667) * 0.06
        }
        val rounded = round(freqMhz * 10.0) / 10.0
        val (band, duplex) = when {
            rounded in 758.0..803.0 -> "N28" to "FDD"
            rounded in 791.0..821.0 -> "N20" to "FDD"
            rounded in 925.0..960.0 -> "N8" to "FDD"
            rounded in 1805.0..1880.0 -> "N3" to "FDD"
            rounded in 2110.0..2170.0 -> "N1" to "FDD"
            rounded in 2570.0..2620.0 -> "N38" to "TDD"
            rounded in 2620.0..2690.0 -> "N7" to "FDD"
            rounded in 2496.0..2690.0 -> "N41" to "TDD"
            rounded in 3300.0..3800.0 -> "N78" to "TDD"
            rounded in 3800.0..4200.0 -> "N77" to "TDD"
            rounded in 4400.0..5000.0 -> "N79" to "TDD"
            rounded in 24250.0..27500.0 -> "N258" to "TDD"
            rounded in 26500.0..29500.0 -> "N257" to "TDD"
            else -> "NR" to "TDD"
        }
        return RfBandInfo(name = band, downlinkMhz = rounded, duplexMode = duplex)
    }

    fun fromUarfcn(uarfcn: Int): RfBandInfo? {
        if (uarfcn <= 0) return null
        return when (uarfcn) {
            in 10562..10838 -> RfBandInfo("B1", round(uarfcn * 0.2 * 10.0) / 10.0, "FDD")
            in 2937..3088 -> RfBandInfo("B8", round((340.0 + uarfcn * 0.2) * 10.0) / 10.0, "FDD")
            else -> null
        }
    }

    fun fromArfcn(arfcn: Int): RfBandInfo? {
        if (arfcn < 0) return null
        return when (arfcn) {
            in 0..124 -> RfBandInfo("GSM 900", round((935.0 + 0.2 * arfcn) * 10.0) / 10.0, "FDD")
            in 975..1023 -> RfBandInfo("E-GSM 900", round((935.0 + 0.2 * (arfcn - 1024)) * 10.0) / 10.0, "FDD")
            in 512..885 -> RfBandInfo("DCS 1800", round((1805.2 + 0.2 * (arfcn - 512)) * 10.0) / 10.0, "FDD")
            else -> null
        }
    }

    fun extractLteEnodebId(cellIdentity: Int): Int? {
        if (cellIdentity <= 0 || cellIdentity == Int.MAX_VALUE) return null
        return cellIdentity shr 8
    }

    fun extractLteSectorId(cellIdentity: Int): Int? {
        if (cellIdentity <= 0 || cellIdentity == Int.MAX_VALUE) return null
        return cellIdentity and 0xFF
    }

    fun classifyQuality(
        technology: CellularTechnology,
        primaryDbm: Int?,
        fallbackLevel: Int = 0,
    ): SignalQuality {
        if (primaryDbm == null || primaryDbm == Int.MAX_VALUE || primaryDbm >= 0 || primaryDbm < -150) {
            return when (fallbackLevel.coerceIn(0, 4)) {
                4 -> SignalQuality.EXCELLENT
                3 -> SignalQuality.GOOD
                2 -> SignalQuality.FAIR
                1 -> SignalQuality.POOR
                else -> SignalQuality.NONE
            }
        }
        return when (technology) {
            CellularTechnology.NR_SA,
            CellularTechnology.NR_NSA,
            CellularTechnology.LTE,
            -> when {
                primaryDbm >= -85 -> SignalQuality.EXCELLENT
                primaryDbm >= -95 -> SignalQuality.GOOD
                primaryDbm >= -105 -> SignalQuality.FAIR
                else -> SignalQuality.POOR
            }
            CellularTechnology.WCDMA -> when {
                primaryDbm >= -75 -> SignalQuality.EXCELLENT
                primaryDbm >= -85 -> SignalQuality.GOOD
                primaryDbm >= -95 -> SignalQuality.FAIR
                else -> SignalQuality.POOR
            }
            CellularTechnology.GSM -> when {
                primaryDbm >= -70 -> SignalQuality.EXCELLENT
                primaryDbm >= -85 -> SignalQuality.GOOD
                primaryDbm >= -100 -> SignalQuality.FAIR
                else -> SignalQuality.POOR
            }
            CellularTechnology.UNKNOWN -> SignalQuality.NONE
        }
    }

    /**
     * Normalizes a dBm signal strength to [0f..1f] for progress bars and charts.
     */
    fun normalizedStrength(technology: CellularTechnology, dbm: Int?): Float {
        if (dbm == null || dbm >= 0) return 0f
        val (minDbm, maxDbm) = when (technology) {
            CellularTechnology.NR_SA, CellularTechnology.NR_NSA, CellularTechnology.LTE -> -130f to -65f
            CellularTechnology.WCDMA -> -120f to -60f
            CellularTechnology.GSM -> -115f to -55f
            CellularTechnology.UNKNOWN -> -130f to -65f
        }
        return ((dbm - minDbm) / (maxDbm - minDbm)).coerceIn(0f, 1f)
    }
}
