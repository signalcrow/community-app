package com.signalcrow.signalcrow.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

@Serializable
internal data class Antenna(
    val id: String,
    val lat: Double,
    val lng: Double,
    val operatorName: String? = null,
    val technologies: List<String> = emptyList(),
    val operatorBands: Map<String, List<String>> = emptyMap(),
    val towerIds: List<Int> = emptyList(),
    val address: String? = null,
    val municipality: String? = null,
    val province: String? = null,
    val updatedAt: String? = null,
    val inactive: Boolean = false,
) {
    val primaryTowerId: Int?
        get() = towerIds.firstOrNull() ?: id.toIntOrNull()

    val operatorsList: List<String>
        get() = (operatorName ?: "")
            .split(",")
            .map { it.trim().lowercase() }
            .filter { it.isNotEmpty() }

    val has5G: Boolean
        get() = technologies.any { it.startsWith("n", ignoreCase = true) || it.contains("5g", ignoreCase = true) }

    val markerColorHex: String
        get() {
            val op = (operatorName ?: "").lowercase()
            if (op.contains(",")) return "#9333EA" // Emplazamiento compartido / comunidad
            if (op.contains("movistar") || op.contains("telefónica") || op.contains("telefonica")) {
                return "#019DF4"
            }
            if (op.contains("vodafone")) return "#EE3023"
            if (op.contains("orange")) return "#FF6600"
            if (op.contains("yoigo") || op.contains("masmovil") || op.contains("másmóvil") || op.contains("xfera")) {
                return "#FFCC00"
            }
            if (op.contains("digi")) return "#0030FF"
            return "#161616"
        }

    fun matchesOperator(filterKey: String?): Boolean {
        if (filterKey == null) return true
        val op = (operatorName ?: "").lowercase()
        return when (filterKey) {
            "movistar" -> op.contains("movistar") || op.contains("telefónica") || op.contains("telefonica")
            "vodafone" -> op.contains("vodafone")
            "orange" -> op.contains("orange")
            "masmovil" -> op.contains("yoigo") || op.contains("masmovil") || op.contains("másmóvil") || op.contains("xfera")
            "digi" -> op.contains("digi")
            else -> true
        }
    }

    fun matchesBand(bandFilter: String?): Boolean {
        if (bandFilter == null) return true
        if (bandFilter == "5g") return has5G
        return technologies.any { it.equals(bandFilter, ignoreCase = true) } ||
            operatorBands.values.any { list -> list.any { it.equals(bandFilter, ignoreCase = true) } }
    }

    companion object {
        /**
         * Builds a minimal GeoJSON FeatureCollection string containing only the
         * coordinates, antenna id, and marker color needed by MapLibre layers.
         */
        fun toCompactGeoJsonText(antennas: List<Antenna>): String {
            val sb = StringBuilder(maxOf(64, antennas.size * 105))
            sb.append("""{"type":"FeatureCollection","features":[""")
            var first = true
            for (a in antennas) {
                if (!a.lat.isFinite() || !a.lng.isFinite()) continue
                if (!first) sb.append(',')
                first = false
                sb.append("""{"type":"Feature","geometry":{"type":"Point","coordinates":[""")
                sb.append(a.lng)
                sb.append(',')
                sb.append(a.lat)
                sb.append("""]},"properties":{"id":""")
                appendJsonString(sb, a.id)
                sb.append(""","c":"""")
                sb.append(a.markerColorHex)
                sb.append("""\"}}""".replace("\\\"", "\""))
            }
            sb.append("]}")
            return sb.toString()
        }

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
    }
}

// --- signalcrow.com /fastapi DTOs ---

@Serializable
internal data class MapCountryManifestDto(
    val revision: String? = null,
    val builtAt: String? = null,
    val dataAsOf: String? = null,
    val countries: Map<String, CountryManifestEntryDto> = emptyMap(),
)

@Serializable
internal data class CountryManifestEntryDto(
    val asset: String = "",
    val bytes: Long = 0,
    val gzipBytes: Long = 0,
    val locations: Int = 0,
)

@Serializable
internal data class CountryBundleDto(
    val country: String? = null,
    val tiles: Map<String, List<CompactTowerDto>> = emptyMap(),
)

@Serializable
internal data class CompactTowerDto(
    val i: Int = 0,
    val a: Double = 0.0,
    val o: Double = 0.0,
    val p: List<String> = emptyList(),
    val t: List<Int> = emptyList(),
    val b: List<String> = emptyList(),
    val w: JsonElement? = null,
    val u: String? = null,
    val x: Boolean = false,
) {
    fun toAntenna(): Antenna {
        val parsedOpBands = buildMap<String, List<String>> {
            val obj = w as? JsonObject ?: return@buildMap
            for ((k, v) in obj) {
                val arr = v as? JsonArray ?: continue
                val bands = arr.mapNotNull { (it as? JsonPrimitive)?.contentOrNull?.trim() }
                    .filter { it.isNotEmpty() }
                if (bands.isNotEmpty()) put(k, bands)
            }
        }
        return Antenna(
            id = i.toString(),
            lat = a,
            lng = o,
            operatorName = p.takeIf { it.isNotEmpty() }?.joinToString(", "),
            technologies = b,
            operatorBands = parsedOpBands,
            towerIds = if (t.isNotEmpty()) t else listOf(i),
            updatedAt = u,
            inactive = x,
        )
    }
}

@Serializable
internal data class TowersBatchResponseDto(
    val data: List<TowerDetailDto> = emptyList(),
)

@Serializable
internal data class TowerDetailDto(
    val id: Int = 0,
    val codigo: String = "",
    val nombre: String? = null,
    val operadora: String? = null,
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val altura: Double? = null,
    val direccion: String? = null,
    val tipo: String? = null,
    val tecnologias: String? = null,
    val source: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    val bands: List<TowerBandDetailDto> = emptyList(),
    val cluster: TowerClusterDto? = null,
    @SerialName("cross_operator_cluster") val crossOperatorCluster: CrossOperatorClusterDto? = null,
)

@Serializable
internal data class TowerBandDetailDto(
    val id: Int = 0,
    val codigo: String? = null,
    val referencia: String? = null,
    val banda: String? = null,
    val operadora: String? = null,
    val technology: String? = null,
)

@Serializable
internal data class TowerClusterDto(
    @SerialName("sibling_ids") val siblingIds: List<Int> = emptyList(),
    @SerialName("all_codes") val allCodes: List<String> = emptyList(),
)

@Serializable
internal data class CrossOperatorClusterDto(
    val towers: List<CrossOperatorTowerDto> = emptyList(),
)

@Serializable
internal data class CrossOperatorTowerDto(
    val id: Int = 0,
    val codigo: String? = null,
    val operadora: String? = null,
)

@Serializable
internal data class MeasurementsResponseDto(
    val data: List<MeasurementDto> = emptyList(),
)

@Serializable
internal data class MeasurementDto(
    val id: Long = 0,
    val codigo: String = "",
    val distancia: Double? = null,
    val acimut: Double? = null,
    @SerialName("valor_medido") val valorMedido: Double? = null,
)

@Serializable
internal data class SearchResponseDto(
    val data: SearchDataDto = SearchDataDto(),
)

@Serializable
internal data class SearchDataDto(
    val towers: List<SearchTowerDto> = emptyList(),
    val municipalities: List<SearchMunicipalityDto> = emptyList(),
)

@Serializable
internal data class SearchTowerDto(
    val id: Int = 0,
    val codigo: String = "",
    val nombre: String? = null,
    val operadora: String? = null,
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val direccion: String? = null,
    val tecnologias: String? = null,
    @SerialName("colocated_tower_ids") val colocatedTowerIds: List<Int> = emptyList(),
)

@Serializable
internal data class SearchMunicipalityDto(
    val id: Int = 0,
    val name: String = "",
    val province: String? = null,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    @SerialName("tower_count") val towerCount: Int? = null,
)

@Serializable
internal data class CoverageManifestDto(
    val enabled: Boolean = true,
    val snapshot: String = "",
    @SerialName("min_zoom") val minZoom: Int = 5,
    @SerialName("max_zoom") val maxZoom: Int = 10,
    @SerialName("tile_size") val tileSize: Int = 256,
    val operators: List<String> = emptyList(),
    val bands: List<String> = emptyList(),
)
