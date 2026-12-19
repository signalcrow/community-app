package com.signalcrow.signalcrow.service

import com.signalcrow.signalcrow.model.Antenna
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ClusterEngineTest {

    @Test
    fun clustersNearbyPointsAndTracksExactParentAncestors() {
        val engine = ClusterEngine(maxZoom = 14, radiusPx = 52.0)
        val antennas = listOf(
            Antenna(id = "a1", lat = 40.4168, lng = -3.7038, operatorName = "Movistar"),
            Antenna(id = "a2", lat = 40.4172, lng = -3.7035, operatorName = "Vodafone"),
            Antenna(id = "a3", lat = 40.4175, lng = -3.7040, operatorName = "Orange"),
            Antenna(id = "far", lat = 41.3874, lng = 2.1686, operatorName = "Digi"),
        )

        engine.load(antennas)
        assertFalse(engine.isEmpty)

        val spainBounds = GeoBounds(west = -10.0, south = 35.0, east = 5.0, north = 44.0)

        // At leafZoom (15), all 4 antennas are individual points.
        val leaves = engine.query(spainBounds, 15)
        assertEquals(4, leaves.size)
        assertTrue(leaves.all { !it.isCluster })

        // At zoom 10, the 3 Madrid antennas merge into 1 cluster of 3, Barcelona stays 1.
        val z10 = engine.query(spainBounds, 10)
        assertEquals(2, z10.size)
        val madridCluster = z10.first { it.isCluster }
        assertEquals(3, madridCluster.pointCount)
        assertEquals("3", madridCluster.formattedCount)
        assertTrue(madridCluster.expansionZoom > 10)

        // Every Madrid leaf resolves via ancestorAtZoom to that exact cluster.
        val madridLeaves = leaves.filter { it.antenna?.id != "far" }
        assertEquals(3, madridLeaves.size)
        for (leaf in madridLeaves) {
            val ancestor = engine.ancestorAtZoom(leaf, 10)
            assertNotNull(ancestor)
            assertEquals(madridCluster.id, ancestor.id)
        }

        // At zoom 2, all 4 merge into 1 cluster.
        val z2 = engine.query(spainBounds, 2)
        assertEquals(1, z2.size)
        assertEquals(4, z2.first().pointCount)
    }

    @Test
    fun compactGeoJsonIncludesCoordinatesIdAndOperatorColor() {
        val antennas = listOf(
            Antenna(id = "ES-01", lat = 40.4168, lng = -3.7038, operatorName = "Movistar"),
            Antenna(id = "ES-02", lat = 40.4200, lng = -3.7000, operatorName = "Movistar, Vodafone"),
        )
        val geoJson = Antenna.toCompactGeoJsonText(antennas)
        assertTrue(geoJson.contains("\"type\":\"FeatureCollection\""))
        assertTrue(geoJson.contains("\"id\":\"ES-01\""))
        assertTrue(geoJson.contains("\"c\":\"#019DF4\""))
        assertTrue(geoJson.contains("\"c\":\"#9333EA\""))
    }
}
