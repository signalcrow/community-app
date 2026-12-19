package com.signalcrow.signalcrow.screens

import com.signalcrow.signalcrow.model.CellularTechnology
import com.signalcrow.signalcrow.model.NeighborCellInfo
import com.signalcrow.signalcrow.model.ServingCellInfo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class RfBandVisualsTest {

    @Test
    fun spectrumStatesHighlightPrimaryAndSecondaryNsaAndNeighbors() {
        val serving = ServingCellInfo(
            technology = CellularTechnology.NR_NSA,
            operatorName = "Movistar",
            primaryDbm = -88,
            band = "B3",
            frequencyMhz = 1815.0,
            bandwidthKhz = 20000,
            arfcn = 1300,
            pci = 312,
            secondaryNrBand = "N78",
            secondaryNrDbm = -91,
        )
        val neighbors = listOf(
            NeighborCellInfo(technology = CellularTechnology.LTE, band = "B20", frequencyMhz = 806.0, pci = 14, dbm = -95),
            NeighborCellInfo(technology = CellularTechnology.LTE, band = "B20", frequencyMhz = 806.0, pci = 15, dbm = -102),
            NeighborCellInfo(technology = CellularTechnology.LTE, band = "B7", frequencyMhz = 2655.0, pci = 88, dbm = -105),
        )

        val states = buildSpectrumSlotStates(serving, neighbors)
        assertEquals(StandardSpectrumSlots.size, states.size)

        val b3 = states.first { it.slot.id == "1800" }
        assertTrue(b3.isPrimaryConnected)
        assertFalse(b3.isSecondaryNrConnected)
        assertEquals("B3", b3.displayBandCode)
        assertEquals(-88, b3.representativeDbm)
        assertEquals("20 MHz", b3.activeBandwidthLabel)

        val n78 = states.first { it.slot.id == "3500" }
        assertFalse(n78.isPrimaryConnected)
        assertTrue(n78.isSecondaryNrConnected)
        assertEquals("N78", n78.displayBandCode)
        assertEquals(-91, n78.representativeDbm)

        val b20 = states.first { it.slot.id == "800" }
        assertFalse(b20.isConnected)
        assertTrue(b20.hasNeighbors)
        assertEquals(2, b20.neighbors.size)
        assertEquals(-95, b20.bestNeighborDbm)

        val b28 = states.first { it.slot.id == "700" }
        assertFalse(b28.isDetected)
    }

    @Test
    fun extraNonStandardBandIsAppendedWhenConnected() {
        val serving = ServingCellInfo(
            technology = CellularTechnology.NR_SA,
            primaryDbm = -82,
            band = "N258",
            frequencyMhz = 26000.0,
        )
        val states = buildSpectrumSlotStates(serving, emptyList())
        assertEquals(StandardSpectrumSlots.size + 1, states.size)
        val extra = states.last()
        assertTrue(extra.isPrimaryConnected)
        assertEquals("N258", extra.displayBandCode)
    }

    @Test
    fun spectrumSlotMatchesCommonEuropeanBands() {
        assertEquals("700", findSpectrumSlotForBand("N28")?.id)
        assertEquals("800", findSpectrumSlotForBand("B20")?.id)
        assertEquals("1800", findSpectrumSlotForBand("b3")?.id)
        assertEquals("3500", findSpectrumSlotForBand("n78")?.id)
        assertNotNull(findSpectrumSlotForBand(null, 2140.0))
        assertEquals("2100", findSpectrumSlotForBand(null, 2140.0)?.id)
    }
}
