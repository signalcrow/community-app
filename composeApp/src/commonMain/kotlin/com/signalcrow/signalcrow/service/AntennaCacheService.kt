package com.signalcrow.signalcrow.service

import com.signalcrow.signalcrow.designsystem.ScAppearanceMode
import com.signalcrow.signalcrow.designsystem.ScThemePreferences
import com.signalcrow.signalcrow.designsystem.ScThemePreset
import com.signalcrow.signalcrow.model.Antenna
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor

internal data class UserSession(
    val email: String,
    val displayName: String,
    val signedInAtMillis: Long,
) {
    val initial: String
        get() = (displayName.firstOrNull() ?: email.firstOrNull() ?: 'U').uppercaseChar().toString()
}

internal data class CachedCamera(
    val lat: Double,
    val lng: Double,
    val zoom: Double,
) {
    companion object {
        val Default = CachedCamera(
            lat = 40.4168,
            lng = -3.7038,
            zoom = 13.5,
        )
    }
}

internal data class OpenFreeMapStyle(
    val id: String,
    val label: String,
    val url: String,
) {
    companion object {
        val All = listOf(
            OpenFreeMapStyle(
                id = "liberty",
                label = "Liberty",
                url = "https://tiles.openfreemap.org/styles/liberty",
            ),
            OpenFreeMapStyle(
                id = "bright",
                label = "Bright",
                url = "https://tiles.openfreemap.org/styles/bright",
            ),
            OpenFreeMapStyle(
                id = "positron",
                label = "Positron",
                url = "https://tiles.openfreemap.org/styles/positron",
            ),
            OpenFreeMapStyle(
                id = "dark",
                label = "Dark",
                url = "https://tiles.openfreemap.org/styles/dark",
            ),
        )

        fun byId(id: String?): OpenFreeMapStyle =
            All.firstOrNull { it.id == id } ?: All.first()
    }
}

internal class AntennaCacheService(
    private val kv: KeyValueStorage,
    private val files: CacheFileStorage,
) {
    companion object {
        private const val K_CAM_LAT = "cam_lat"
        private const val K_CAM_LNG = "cam_lng"
        private const val K_CAM_ZOOM = "cam_zoom"
        private const val K_STYLE_ID = "map_style_id"
        private const val K_COUNTRY_ASSET = "country_es_asset"
        private const val K_TOWERS_UPDATED_AT = "towers_updated_at"
        private const val K_TOWERS_SCHEMA_VERSION = "towers_schema_version"
        private const val K_USER_EMAIL = "user_session_email"
        private const val K_USER_DISPLAY_NAME = "user_session_display_name"
        private const val K_USER_SIGNED_IN_AT = "user_session_signed_in_at"
        private const val K_THEME_APPEARANCE = "theme_appearance_mode"
        private const val K_THEME_LIGHT_PRESET = "theme_light_preset"
        private const val K_THEME_DARK_PRESET = "theme_dark_preset"
        private const val CURRENT_SCHEMA_VERSION = 3
        private const val CACHE_FILE_NAME = "signalcrow_antennas_cache.json"
        private const val GRID_CELL_DEG = 0.05
    }

    private val json = Json { ignoreUnknownKeys = true }

    private val antennasMap = LinkedHashMap<String, Antenna>()
    private var antennaList: List<Antenna> = emptyList()
    private val spatialGrid = HashMap<Long, MutableList<Antenna>>()
    private var spatialGridDirty = true

    val antennas: List<Antenna>
        get() = antennaList

    fun getById(id: String): Antenna? = antennasMap[id]

    private fun cellKey(latCell: Int, lngCell: Int): Long =
        (latCell.toLong() shl 32) xor (lngCell.toLong() and 0xFFFFFFFFL)

    private fun ensureSpatialGrid() {
        if (!spatialGridDirty) return
        spatialGrid.clear()
        for (a in antennaList) {
            val key = cellKey(
                floor(a.lat / GRID_CELL_DEG).toInt(),
                floor(a.lng / GRID_CELL_DEG).toInt(),
            )
            spatialGrid.getOrPut(key) { mutableListOf() }.add(a)
        }
        spatialGridDirty = false
    }

    fun findNearest(lat: Double, lng: Double, maxDegrees: Double): Antenna? {
        ensureSpatialGrid()
        val maxDistSq = maxDegrees * maxDegrees
        val centerLatCell = floor(lat / GRID_CELL_DEG).toInt()
        val centerLngCell = floor(lng / GRID_CELL_DEG).toInt()
        val cellRadius = ceil(maxDegrees / GRID_CELL_DEG).toInt().coerceIn(1, 3)

        var best: Antenna? = null
        var bestDistSq = maxDistSq
        for (dLatCell in -cellRadius..cellRadius) {
            for (dLngCell in -cellRadius..cellRadius) {
                val bucket = spatialGrid[cellKey(centerLatCell + dLatCell, centerLngCell + dLngCell)]
                    ?: continue
                for (a in bucket) {
                    val dLat = a.lat - lat
                    if (abs(dLat) > maxDegrees) continue
                    val dLng = a.lng - lng
                    if (abs(dLng) > maxDegrees) continue
                    val distSq = dLat * dLat + dLng * dLng
                    if (distSq < bestDistSq) {
                        bestDistSq = distSq
                        best = a
                    }
                }
            }
        }
        return best
    }

    fun loadCamera(): CachedCamera {
        val lat = kv.getDouble(K_CAM_LAT)
        val lng = kv.getDouble(K_CAM_LNG)
        val zoom = kv.getDouble(K_CAM_ZOOM)
        if (lat == null || lng == null || zoom == null) {
            return CachedCamera.Default
        }
        return CachedCamera(lat = lat, lng = lng, zoom = zoom)
    }

    fun saveCamera(camera: CachedCamera) {
        kv.putDouble(K_CAM_LAT, camera.lat)
        kv.putDouble(K_CAM_LNG, camera.lng)
        kv.putDouble(K_CAM_ZOOM, camera.zoom)
    }

    fun loadStyle(): OpenFreeMapStyle = OpenFreeMapStyle.byId(kv.getString(K_STYLE_ID))

    fun saveStyle(style: OpenFreeMapStyle) {
        kv.putString(K_STYLE_ID, style.id)
    }

    fun loadThemePreferences(): ScThemePreferences = ScThemePreferences(
        appearanceMode = ScAppearanceMode.byId(kv.getString(K_THEME_APPEARANCE)),
        lightPreset = ScThemePreset.byId(kv.getString(K_THEME_LIGHT_PRESET), ScThemePreset.Light),
        darkPreset = ScThemePreset.byId(kv.getString(K_THEME_DARK_PRESET), ScThemePreset.Amoled),
    )

    fun saveThemePreferences(prefs: ScThemePreferences) {
        kv.putString(K_THEME_APPEARANCE, prefs.appearanceMode.id)
        kv.putString(K_THEME_LIGHT_PRESET, prefs.lightPreset.id)
        kv.putString(K_THEME_DARK_PRESET, prefs.darkPreset.id)
    }

    fun loadUserSession(): UserSession? {
        val email = kv.getString(K_USER_EMAIL)?.trim()
        if (email.isNullOrEmpty()) return null
        val name = kv.getString(K_USER_DISPLAY_NAME)?.takeIf { it.isNotBlank() }
            ?: email.substringBefore('@')
        val signedInAt = kv.getLong(K_USER_SIGNED_IN_AT) ?: 0L
        return UserSession(
            email = email,
            displayName = name,
            signedInAtMillis = signedInAt,
        )
    }

    fun saveUserSession(session: UserSession) {
        kv.putString(K_USER_EMAIL, session.email)
        kv.putString(K_USER_DISPLAY_NAME, session.displayName)
        kv.putLong(K_USER_SIGNED_IN_AT, session.signedInAtMillis)
    }

    fun clearUserSession() {
        kv.remove(K_USER_EMAIL)
        kv.remove(K_USER_DISPLAY_NAME)
        kv.remove(K_USER_SIGNED_IN_AT)
    }

    fun loadCountryAsset(): String? {
        if (kv.getInt(K_TOWERS_SCHEMA_VERSION) != CURRENT_SCHEMA_VERSION) return null
        return kv.getString(K_COUNTRY_ASSET)
    }

    fun saveCountryAsset(asset: String) {
        kv.putString(K_COUNTRY_ASSET, asset)
        kv.putLong(K_TOWERS_UPDATED_AT, currentTimeMillis())
        kv.putInt(K_TOWERS_SCHEMA_VERSION, CURRENT_SCHEMA_VERSION)
    }

    suspend fun loadCachedAntennas(): List<Antenna> {
        if (kv.getInt(K_TOWERS_SCHEMA_VERSION) != CURRENT_SCHEMA_VERSION) return emptyList()
        return try {
            val raw = files.readText(CACHE_FILE_NAME)
            if (raw.isNullOrEmpty()) return emptyList()
            val parsed = withContext(Dispatchers.Default) {
                json.decodeFromString<List<Antenna>>(raw)
            }
            antennasMap.clear()
            for (antenna in parsed) {
                antennasMap[antenna.id] = antenna
            }
            antennaList = antennasMap.values.toList()
            spatialGridDirty = true
            antennaList
        } catch (_: Throwable) {
            emptyList()
        }
    }

    suspend fun replaceAllAndPersist(incoming: List<Antenna>): Boolean {
        var changed = incoming.size != antennasMap.size
        if (!changed) {
            for (antenna in incoming) {
                if (antennasMap[antenna.id] != antenna) {
                    changed = true
                    break
                }
            }
        }
        if (!changed) return false

        antennasMap.clear()
        for (antenna in incoming) {
            antennasMap[antenna.id] = antenna
        }
        antennaList = antennasMap.values.toList()
        spatialGridDirty = true

        try {
            val payload = withContext(Dispatchers.Default) {
                json.encodeToString(antennaList)
            }
            files.writeTextAtomic(CACHE_FILE_NAME, payload)
        } catch (_: Throwable) {
            // Non-fatal: in-memory cache is still updated.
        }
        return true
    }
}
