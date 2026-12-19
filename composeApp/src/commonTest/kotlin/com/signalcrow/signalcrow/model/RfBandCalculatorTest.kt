package com.signalcrow.signalcrow.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RfBandCalculatorTest {

    @Test
    fun earfcnResolvesSpanishLteBandsAndFrequencies() {
        val b3 = RfBandCalculator.fromEarfcn(1300)
        assertNotNull(b3)
        assertEquals("B3", b3.name)
        assertEquals(1815.0, b3.downlinkMhz)

        val b20 = RfBandCalculator.fromEarfcn(6300)
        assertNotNull(b20)
        assertEquals("B20", b20.name)
        assertEquals(806.0, b20.downlinkMhz)

        val b28 = RfBandCalculator.fromEarfcn(9460)
        assertNotNull(b28)
        assertEquals("B28", b28.name)
        assertEquals(783.0, b28.downlinkMhz)

        val b7 = RfBandCalculator.fromEarfcn(3100)
        assertNotNull(b7)
        assertEquals("B7", b7.name)
        assertEquals(2655.0, b7.downlinkMhz)

        assertNull(RfBandCalculator.fromEarfcn(-1))
    }

    @Test
    fun nrArfcnResolves5gBandsAndFrequencies() {
        val n78 = RfBandCalculator.fromNrArfcn(640000)
        assertNotNull(n78)
        assertEquals("N78", n78.name)
        assertEquals(3600.0, n78.downlinkMhz)

        val n28 = RfBandCalculator.fromNrArfcn(154570)
        assertNotNull(n28)
        assertEquals("N28", n28.name)
        assertNotNull(n28.downlinkMhz)
        assertTrue(n28.downlinkMhz in 758.0..803.0)

        assertNull(RfBandCalculator.fromNrArfcn(-5))
    }

    @Test
    fun lteEnodebAndSectorAreExtractedCorrectly() {
        // eNodeB = 123456, sector = 21 -> CI = (123456 shl 8) or 21 = 31604757
        val ci = (123456 shl 8) or 21
        assertEquals(123456, RfBandCalculator.extractLteEnodebId(ci))
        assertEquals(21, RfBandCalculator.extractLteSectorId(ci))
        assertNull(RfBandCalculator.extractLteEnodebId(Int.MAX_VALUE))
    }

    @Test
    fun signalQualityClassifiesDbmThresholds() {
        assertEquals(SignalQuality.EXCELLENT, RfBandCalculator.classifyQuality(CellularTechnology.LTE, -78))
        assertEquals(SignalQuality.GOOD, RfBandCalculator.classifyQuality(CellularTechnology.LTE, -92))
        assertEquals(SignalQuality.FAIR, RfBandCalculator.classifyQuality(CellularTechnology.NR_SA, -102))
        assertEquals(SignalQuality.POOR, RfBandCalculator.classifyQuality(CellularTechnology.LTE, -118))
        assertEquals(SignalQuality.NONE, RfBandCalculator.classifyQuality(CellularTechnology.LTE, null, fallbackLevel = 0))
        assertEquals(SignalQuality.GOOD, RfBandCalculator.classifyQuality(CellularTechnology.LTE, null, fallbackLevel = 3))
    }

    @Test
    fun servingCellFormatsPlmnAndBandwidth() {
        val cell = ServingCellInfo(
            technology = CellularTechnology.LTE,
            mcc = "214",
            mnc = "07",
            bandwidthKhz = 20000,
        )
        assertEquals("214-07", cell.plmn)
        assertEquals("20 MHz", cell.bandwidthMhzLabel)
    }
}
