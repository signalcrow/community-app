package com.signalcrow.signalcrow.service

import com.signalcrow.signalcrow.model.Antenna
import com.signalcrow.signalcrow.model.CountryBundleDto
import com.signalcrow.signalcrow.model.CoverageManifestDto
import com.signalcrow.signalcrow.model.MapCountryManifestDto
import com.signalcrow.signalcrow.model.MeasurementDto
import com.signalcrow.signalcrow.model.MeasurementsResponseDto
import com.signalcrow.signalcrow.model.SearchDataDto
import com.signalcrow.signalcrow.model.SearchResponseDto
import com.signalcrow.signalcrow.model.TowerDetailDto
import com.signalcrow.signalcrow.model.TowersBatchResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

internal class SignalCrowApiException(
    val statusCode: Int,
    val code: String,
    override val message: String,
) : Exception(message) {
    override fun toString(): String = "SignalCrowApiException($statusCode, $code): $message"
}

internal data class CountrySnapshotResult(
    val asset: String,
    val antennas: List<Antenna>,
    val notModified: Boolean = false,
)

internal class SignalCrowApi(
    private val client: HttpClient = createHttpClient(),
    private val fastApiBaseUrl: String = "https://signalcrow.com/fastapi",
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    /**
     * Fetches the country map manifest (`GET /fastapi/map-country?grid_step=0.0003`)
     * and downloads the country snapshot bundle (`GET /fastapi/map-country?asset=<hash>`)
     * only when the SHA-256 asset hash differs from [cachedAsset].
     */
    suspend fun fetchCountrySnapshot(
        country: String = "ES",
        cachedAsset: String? = null,
    ): CountrySnapshotResult {
        val manifestResp = client.get("$fastApiBaseUrl/map-country") {
            parameter("grid_step", "0.0003")
            header("Accept", "application/json")
        }
        if (manifestResp.status.value != 200) {
            throw SignalCrowApiException(
                statusCode = manifestResp.status.value,
                code = "MANIFEST_HTTP_${manifestResp.status.value}",
                message = "Error al consultar el manifiesto de SignalCrow (HTTP ${manifestResp.status.value})",
            )
        }

        val manifestText = manifestResp.bodyAsText()
        val manifest = withContext(Dispatchers.Default) {
            json.decodeFromString<MapCountryManifestDto>(manifestText)
        }
        val entry = manifest.countries[country]
            ?: throw SignalCrowApiException(
                statusCode = 404,
                code = "COUNTRY_NOT_FOUND",
                message = "País $country no disponible en SignalCrow.",
            )

        if (!cachedAsset.isNullOrEmpty() && cachedAsset == entry.asset) {
            return CountrySnapshotResult(
                asset = entry.asset,
                antennas = emptyList(),
                notModified = true,
            )
        }

        val bundleResp = client.get("$fastApiBaseUrl/map-country") {
            parameter("asset", entry.asset)
            header("Accept", "application/json")
        }
        if (bundleResp.status.value != 200) {
            throw SignalCrowApiException(
                statusCode = bundleResp.status.value,
                code = "BUNDLE_HTTP_${bundleResp.status.value}",
                message = "Error al descargar las antenas de $country (HTTP ${bundleResp.status.value})",
            )
        }

        val bundleText = bundleResp.bodyAsText()
        val antennas = withContext(Dispatchers.Default) {
            val bundle = json.decodeFromString<CountryBundleDto>(bundleText)
            val result = ArrayList<Antenna>(entry.locations.coerceAtLeast(1024))
            for (tileItems in bundle.tiles.values) {
                for (dto in tileItems) {
                    if (dto.a != 0.0 || dto.o != 0.0) {
                        result.add(dto.toAntenna())
                    }
                }
            }
            result
        }

        return CountrySnapshotResult(
            asset = entry.asset,
            antennas = antennas,
            notModified = false,
        )
    }

    /**
     * Fetches full tower details (including frequency ranges, MINETUR refs, altitude,
     * and colocated cross-operator towers) via `GET /fastapi/towers/batch`.
     */
    suspend fun fetchTowerDetails(ids: List<Int>): List<TowerDetailDto> {
        val validIds = ids.filter { it > 0 }.distinct()
        if (validIds.isEmpty()) return emptyList()

        val resp = client.get("$fastApiBaseUrl/towers/batch") {
            parameter("ids", validIds.joinToString(","))
            parameter("grid_step", "0.0003")
            parameter("spectrum", "2")
            header("Accept", "application/json")
        }
        if (resp.status.value != 200) return emptyList()
        val body = resp.bodyAsText()
        return withContext(Dispatchers.Default) {
            json.decodeFromString<TowersBatchResponseDto>(body).data
        }
    }

    /**
     * Fetches official MINETUR EM exposure readings (V/m) via `GET /fastapi/measurements`.
     */
    suspend fun fetchMeasurements(codigo: String): List<MeasurementDto> {
        if (codigo.isBlank()) return emptyList()
        val resp = client.get("$fastApiBaseUrl/measurements") {
            parameter("codigo", codigo.trim())
            header("Accept", "application/json")
        }
        if (resp.status.value != 200) return emptyList()
        val body = resp.bodyAsText()
        return withContext(Dispatchers.Default) {
            json.decodeFromString<MeasurementsResponseDto>(body).data
        }
    }

    /**
     * Searches antennas (by code / eNB / name) and Spanish municipalities via `GET /fastapi/search`.
     */
    suspend fun search(query: String, limit: Int = 8): SearchDataDto {
        val trimmed = query.trim()
        if (trimmed.length < 2) return SearchDataDto()
        val resp = client.get("$fastApiBaseUrl/search") {
            parameter("q", trimmed)
            parameter("limit", limit.toString())
            parameter("is_pro", "0")
            header("Accept", "application/json")
        }
        if (resp.status.value != 200) return SearchDataDto()
        val body = resp.bodyAsText()
        return withContext(Dispatchers.Default) {
            json.decodeFromString<SearchResponseDto>(body).data
        }
    }

    /**
     * Fetches the COST-231 coverage map manifest via `GET /fastapi/coverage/manifest`.
     */
    suspend fun fetchCoverageManifest(): CoverageManifestDto? {
        val resp = client.get("$fastApiBaseUrl/coverage/manifest") {
            header("Accept", "application/json")
        }
        if (resp.status.value != 200) return null
        val body = resp.bodyAsText()
        return withContext(Dispatchers.Default) {
            json.decodeFromString<CoverageManifestDto>(body)
        }
    }

    fun buildCoverageTileUrl(
        snapshot: String,
        operatorFilter: String? = null,
        bandFilter: String? = null,
    ): String {
        val operators = operatorFilter ?: "digi,masmovil,movistar,orange,others,vodafone"
        val bands = when (bandFilter) {
            null -> "b1,b20,b3,b7,b8,n1,n28,n78"
            "5g" -> "n1,n28,n78"
            else -> bandFilter.lowercase()
        }
        return "$fastApiBaseUrl/coverage/tiles/{z}/{x}/{y}.png?snapshot=$snapshot&operators=$operators&bands=$bands"
    }

    fun close() {
        client.close()
    }
}
