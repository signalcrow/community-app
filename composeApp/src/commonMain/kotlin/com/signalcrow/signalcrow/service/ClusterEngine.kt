package com.signalcrow.signalcrow.service

import androidx.compose.ui.graphics.Color
import com.signalcrow.signalcrow.model.Antenna
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

internal data class GeoBounds(
    val west: Double,
    val south: Double,
    val east: Double,
    val north: Double,
)

internal class ClusterItem(
    val id: Int,
    val zoom: Int,
    val lat: Double,
    val lng: Double,
    val mx: Double,
    val my: Double,
    val pointCount: Int,
    val color: Color,
    val antenna: Antenna? = null,
    var expansionZoom: Int = 15,
) {
    var parent: ClusterItem? = null

    val isCluster: Boolean
        get() = pointCount > 1

    val formattedCount: String
        get() {
            if (pointCount < 1000) return "$pointCount"
            if (pointCount < 10000) {
                val tenths = ((pointCount / 100.0).roundToInt()) / 10.0
                val whole = tenths.toInt()
                return if (tenths == whole.toDouble()) "${whole}k" else "${tenths}k"
            }
            return "${(pointCount / 1000.0).roundToInt()}k"
        }
}

private class ClusterLevel(
    val items: List<ClusterItem>,
    val grid: Map<Long, List<ClusterItem>>,
    val cellSize: Double,
)

/**
 * Pure-Kotlin hierarchical spatial clusterer (Supercluster-style).
 *
 * Builds levels bottom-up from [maxZoom + 1] (individual antennas) down to 0,
 * preserving exact parent pointers so zoom transitions can animate every child
 * directly to/from its parent cluster with zero async queries.
 */
internal class ClusterEngine(
    val maxZoom: Int = 12,
    val radiusPx: Double = 28.0,
) {
    private var levels: List<ClusterLevel> = emptyList()

    val isEmpty: Boolean
        get() = levels.isEmpty()

    val leafZoom: Int
        get() = maxZoom + 1

    fun load(antennas: Iterable<Antenna>) {
        val antennaList = antennas as? List<Antenna> ?: antennas.toList()
        if (antennaList.isEmpty()) {
            levels = emptyList()
            return
        }

        val totalLevels = leafZoom + 1
        val builtLevels = arrayOfNulls<ClusterLevel>(totalLevels)
        var nextId = 0

        // 1. Build leaf level (zoom = maxZoom + 1).
        val leaves = ArrayList<ClusterItem>(antennaList.size)
        val leafCellSize = 1.0 / (1 shl 12)
        val leafGrid = HashMap<Long, MutableList<ClusterItem>>()

        for (a in antennaList) {
            val mx = lngToMercatorX(a.lng)
            val my = latToMercatorY(a.lat)
            val item = ClusterItem(
                id = nextId++,
                zoom = leafZoom,
                lat = a.lat,
                lng = a.lng,
                mx = mx,
                my = my,
                pointCount = 1,
                color = parseHexColor(a.markerColorHex),
                antenna = a,
                expansionZoom = leafZoom,
            )
            leaves.add(item)
            val key = cellKey(floor(mx / leafCellSize).toInt(), floor(my / leafCellSize).toInt())
            leafGrid.getOrPut(key) { mutableListOf() }.add(item)
        }

        builtLevels[leafZoom] = ClusterLevel(
            items = leaves,
            grid = leafGrid,
            cellSize = leafCellSize,
        )

        // 2. Build clustered levels bottom-up from maxZoom down to 0.
        for (z in maxZoom downTo 0) {
            val prevItems = builtLevels[z + 1]!!.items
            val r = radiusPx / (256.0 * (1 shl z))
            val rSq = r * r

            val prevGrid = HashMap<Long, MutableList<Int>>()
            for (i in prevItems.indices) {
                val item = prevItems[i]
                val key = cellKey(floor(item.mx / r).toInt(), floor(item.my / r).toInt())
                prevGrid.getOrPut(key) { mutableListOf() }.add(i)
            }

            val visited = BooleanArray(prevItems.size)
            val currentItems = mutableListOf<ClusterItem>()
            val currentGrid = HashMap<Long, MutableList<ClusterItem>>()

            for (i in prevItems.indices) {
                if (visited[i]) continue
                visited[i] = true

                val seed = prevItems[i]
                val cx = floor(seed.mx / r).toInt()
                val cy = floor(seed.my / r).toInt()

                var members: MutableList<ClusterItem>? = null

                for (dx in -1..1) {
                    for (dy in -1..1) {
                        val bucket = prevGrid[cellKey(cx + dx, cy + dy)] ?: continue
                        for (j in bucket) {
                            if (visited[j]) continue
                            val candidate = prevItems[j]
                            val dmx = candidate.mx - seed.mx
                            val dmy = candidate.my - seed.my
                            if (dmx * dmx + dmy * dmy <= rSq) {
                                visited[j] = true
                                if (members == null) members = mutableListOf(seed)
                                members.add(candidate)
                            }
                        }
                    }
                }

                val node = if (members == null) {
                    ClusterItem(
                        id = seed.id,
                        zoom = z,
                        lat = seed.lat,
                        lng = seed.lng,
                        mx = seed.mx,
                        my = seed.my,
                        pointCount = seed.pointCount,
                        color = seed.color,
                        antenna = seed.antenna,
                        expansionZoom = seed.expansionZoom,
                    ).also { seed.parent = it }
                } else {
                    var totalCount = 0
                    var sumLat = 0.0
                    var sumLng = 0.0
                    var sumMx = 0.0
                    var sumMy = 0.0
                    for (m in members) {
                        val w = m.pointCount
                        totalCount += w
                        sumLat += m.lat * w
                        sumLng += m.lng * w
                        sumMx += m.mx * w
                        sumMy += m.my * w
                    }
                    ClusterItem(
                        id = nextId++,
                        zoom = z,
                        lat = sumLat / totalCount,
                        lng = sumLng / totalCount,
                        mx = sumMx / totalCount,
                        my = sumMy / totalCount,
                        pointCount = totalCount,
                        color = seed.color,
                        antenna = null,
                        expansionZoom = z + 1,
                    ).also { created ->
                        for (m in members) {
                            m.parent = created
                        }
                    }
                }

                currentItems.add(node)
                val key = cellKey(floor(node.mx / r).toInt(), floor(node.my / r).toInt())
                currentGrid.getOrPut(key) { mutableListOf() }.add(node)
            }

            builtLevels[z] = ClusterLevel(
                items = currentItems,
                grid = currentGrid,
                cellSize = r,
            )
        }

        levels = builtLevels.map { it!! }
    }

    fun query(bounds: GeoBounds, zoom: Int, paddingFraction: Double = 0.25): List<ClusterItem> {
        if (levels.isEmpty()) return emptyList()
        val z = zoom.coerceIn(0, leafZoom)
        val level = levels[z]
        if (level.items.isEmpty()) return emptyList()

        var minMx = lngToMercatorX(bounds.west)
        var maxMx = lngToMercatorX(bounds.east)
        if (minMx > maxMx) {
            return level.items
        }
        var minMy = latToMercatorY(bounds.north)
        var maxMy = latToMercatorY(bounds.south)
        if (minMy > maxMy) {
            val tmp = minMy
            minMy = maxMy
            maxMy = tmp
        }

        val padX = max((maxMx - minMx) * paddingFraction, level.cellSize * 1.5)
        val padY = max((maxMy - minMy) * paddingFraction, level.cellSize * 1.5)
        minMx = (minMx - padX).coerceIn(0.0, 1.0)
        maxMx = (maxMx + padX).coerceIn(0.0, 1.0)
        minMy = (minMy - padY).coerceIn(0.0, 1.0)
        maxMy = (maxMy + padY).coerceIn(0.0, 1.0)

        val minCx = floor(minMx / level.cellSize).toInt()
        val maxCx = floor(maxMx / level.cellSize).toInt()
        val minCy = floor(minMy / level.cellSize).toInt()
        val maxCy = floor(maxMy / level.cellSize).toInt()

        val cellCount = (maxCx - minCx + 1L) * (maxCy - minCy + 1L)
        val result = mutableListOf<ClusterItem>()

        if (cellCount > 400L || level.items.size < 250) {
            for (item in level.items) {
                if (item.mx in minMx..maxMx && item.my in minMy..maxMy) {
                    result.add(item)
                }
            }
            return result
        }

        for (cx in minCx..maxCx) {
            for (cy in minCy..maxCy) {
                val bucket = level.grid[cellKey(cx, cy)] ?: continue
                for (item in bucket) {
                    if (item.mx in minMx..maxMx && item.my in minMy..maxMy) {
                        result.add(item)
                    }
                }
            }
        }
        return result
    }

    fun ancestorAtZoom(item: ClusterItem, targetZoom: Int): ClusterItem? {
        var cur: ClusterItem? = item
        while (cur != null && cur.zoom > targetZoom) {
            cur = cur.parent
        }
        return cur
    }

    /**
     * Pre-computes a zero-allocation 60-120fps transition plan between [fromZoom] and [toZoom]
     * for only the visible viewport items.
     */
    class TransitionPlan(
        val fromLng: DoubleArray,
        val fromLat: DoubleArray,
        val deltaLng: DoubleArray,
        val deltaLat: DoubleArray,
        val colors: Array<Color>,
        val isCluster: BooleanArray,
        val pointCounts: IntArray,
        val labels: Array<String>,
        val targetClusterLng: DoubleArray,
        val targetClusterLat: DoubleArray,
        val targetClusterCounts: IntArray,
        val targetClusterLabels: Array<String>,
        val splitting: Boolean,
    ) {
        val count: Int get() = fromLng.size
        val isEmpty: Boolean get() = fromLng.isEmpty()
    }

    fun prepareTransition(
        bounds: GeoBounds?,
        fromZoom: Int,
        toZoom: Int,
    ): TransitionPlan {
        if (levels.isEmpty()) {
            return TransitionPlan(
                DoubleArray(0), DoubleArray(0), DoubleArray(0), DoubleArray(0),
                emptyArray(), BooleanArray(0), IntArray(0), emptyArray(),
                DoubleArray(0), DoubleArray(0), IntArray(0), emptyArray(),
                splitting = true,
            )
        }
        val fz = fromZoom.coerceIn(0, leafZoom)
        val tz = toZoom.coerceIn(0, leafZoom)
        val splitting = tz > fz
        val sourceZoom = if (splitting) tz else fz
        val ancestorZoom = if (splitting) fz else tz

        val rawItems = if (bounds == null) {
            levels[sourceZoom].items
        } else {
            query(bounds, sourceZoom, paddingFraction = 0.12)
        }
        val maxTransitionItems = 350
        val items = if (rawItems.size > maxTransitionItems && bounds != null) {
            val centerLat = (bounds.south + bounds.north) * 0.5
            val centerLng = (bounds.west + bounds.east) * 0.5
            rawItems
                .sortedBy { item ->
                    val dLat = item.lat - centerLat
                    val dLng = item.lng - centerLng
                    dLat * dLat + dLng * dLng
                }
                .subList(0, maxTransitionItems)
        } else if (rawItems.size > maxTransitionItems) {
            rawItems.subList(0, maxTransitionItems)
        } else {
            rawItems
        }

        val n = items.size
        val fLng = DoubleArray(n)
        val fLat = DoubleArray(n)
        val dLng = DoubleArray(n)
        val dLat = DoubleArray(n)
        val colors = Array(n) { Color(0xFF10B981) }
        val isCl = BooleanArray(n)
        val counts = IntArray(n)
        val labels = Array(n) { "" }

        val targetClusters = LinkedHashMap<Int, ClusterItem>()

        for (i in 0 until n) {
            val item = items[i]
            val ancestor = ancestorAtZoom(item, ancestorZoom)
            if (ancestor != null && ancestor.id != item.id) {
                if (splitting) {
                    fLng[i] = ancestor.lng
                    fLat[i] = ancestor.lat
                    dLng[i] = item.lng - ancestor.lng
                    dLat[i] = item.lat - ancestor.lat
                } else {
                    fLng[i] = item.lng
                    fLat[i] = item.lat
                    dLng[i] = ancestor.lng - item.lng
                    dLat[i] = ancestor.lat - item.lat
                }
                if (ancestor.isCluster) {
                    targetClusters[ancestor.id] = ancestor
                }
            } else {
                fLng[i] = item.lng
                fLat[i] = item.lat
                dLng[i] = 0.0
                dLat[i] = 0.0
            }

            colors[i] = if (item.isCluster) Color(0xFF3700FF) else item.color
            isCl[i] = item.isCluster
            counts[i] = item.pointCount
            labels[i] = if (item.isCluster) item.formattedCount else ""
        }

        val tcList = targetClusters.values.toList()
        val tcLng = DoubleArray(tcList.size) { tcList[it].lng }
        val tcLat = DoubleArray(tcList.size) { tcList[it].lat }
        val tcCounts = IntArray(tcList.size) { tcList[it].pointCount }
        val tcLabels = Array(tcList.size) { tcList[it].formattedCount }

        return TransitionPlan(
            fromLng = fLng,
            fromLat = fLat,
            deltaLng = dLng,
            deltaLat = dLat,
            colors = colors,
            isCluster = isCl,
            pointCounts = counts,
            labels = labels,
            targetClusterLng = tcLng,
            targetClusterLat = tcLat,
            targetClusterCounts = tcCounts,
            targetClusterLabels = tcLabels,
            splitting = splitting,
        )
    }

    /**
     * Exports visible items at settled integer [zoom] as a compact GeoJSON FeatureCollection
     * for 100% pixel-locked native MapLibre GL rendering.
     */
    fun toGeoJsonForZoom(bounds: GeoBounds?, zoom: Int): String {
        if (levels.isEmpty()) return EMPTY_GEOJSON
        val z = zoom.coerceIn(0, leafZoom)
        val items = if (bounds == null || z <= 8 || levels[z].items.size <= 500) {
            levels[z].items
        } else {
            query(bounds, z, paddingFraction = 0.55)
        }
        return encodeItems(items) { item -> item.lng to item.lat }
    }

    private fun appendPropertiesSuffix(sb: StringBuilder, item: ClusterItem) {
        sb.append("""]},"properties":{"cl":""")
        sb.append(if (item.isCluster) "true" else "false")
        sb.append(""","cnt":""")
        sb.append(item.pointCount)
        sb.append(""","ez":""")
        sb.append(item.expansionZoom)
        if (item.isCluster) {
            sb.append(""","lbl":"""")
            sb.append(item.formattedCount)
            sb.append("""","c":"#3700FF"}}""")
        } else {
            sb.append(""","id":""")
            appendJsonString(sb, item.antenna?.id ?: item.id.toString())
            sb.append(""","c":"""")
            sb.append(item.antenna?.markerColorHex ?: "#10B981")
            sb.append("""\"}}""".replace("\\\"", "\""))
        }
    }

    private inline fun encodeItems(
        items: List<ClusterItem>,
        coordsFor: (ClusterItem) -> Pair<Double, Double>,
    ): String {
        if (items.isEmpty()) return EMPTY_GEOJSON
        val sb = StringBuilder(maxOf(64, items.size * 145))
        sb.append("""{"type":"FeatureCollection","features":[""")
        var first = true
        for (item in items) {
            val (lng, lat) = coordsFor(item)
            if (!lat.isFinite() || !lng.isFinite()) continue
            if (!first) sb.append(',')
            first = false
            sb.append("""{"type":"Feature","geometry":{"type":"Point","coordinates":[""")
            sb.append(lng)
            sb.append(',')
            sb.append(lat)
            appendPropertiesSuffix(sb, item)
        }
        sb.append("]}")
        return sb.toString()
    }

    companion object {
        const val EMPTY_GEOJSON = """{"type":"FeatureCollection","features":[]}"""

        private fun appendJsonString(sb: StringBuilder, value: String) {
            sb.append('"')
            for (ch in value) {
                when (ch) {
                    '"' -> sb.append("\\\"")
                    '\\' -> sb.append("\\\\")
                    '\n' -> sb.append("\\n")
                    '\r' -> sb.append("\\r")
                    '\t' -> sb.append("\\t")
                    else -> sb.append(ch)
                }
            }
            sb.append('"')
        }
        private fun cellKey(x: Int, y: Int): Long =
            (x.toLong() shl 32) xor (y.toLong() and 0xFFFFFFFFL)

        private fun lngToMercatorX(lng: Double): Double =
            ((lng + 180.0) / 360.0).coerceIn(0.0, 1.0)

        private fun latToMercatorY(lat: Double): Double {
            val clamped = lat.coerceIn(-85.05112878, 85.05112878)
            val sinLat = sin(clamped * PI / 180.0)
            val y = 0.5 - 0.25 * ln((1.0 + sinLat) / (1.0 - sinLat)) / PI
            return y.coerceIn(0.0, 1.0)
        }

        fun parseHexColor(hex: String): Color {
            val cleaned = hex.removePrefix("#")
            val parsed = when (cleaned.length) {
                6 -> ("FF$cleaned").toLongOrNull(16)
                8 -> cleaned.toLongOrNull(16)
                else -> null
            }
            return if (parsed != null) Color(parsed) else Color(0xFF10B981)
        }
    }
}
