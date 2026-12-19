package com.signalcrow.signalcrow.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.signalcrow.signalcrow.designsystem.LocalScTheme
import com.signalcrow.signalcrow.designsystem.ScColors
import com.signalcrow.signalcrow.designsystem.ScDurations
import com.signalcrow.signalcrow.designsystem.ScIcon
import com.signalcrow.signalcrow.designsystem.ScIconType
import com.signalcrow.signalcrow.designsystem.ScLayout
import com.signalcrow.signalcrow.designsystem.ScRadius
import com.signalcrow.signalcrow.designsystem.ScSpacing
import com.signalcrow.signalcrow.designsystem.components.ScAlertBanner
import com.signalcrow.signalcrow.designsystem.components.ScDivider
import com.signalcrow.signalcrow.designsystem.components.ScFeedbackTone
import com.signalcrow.signalcrow.designsystem.components.ScIconButton
import com.signalcrow.signalcrow.designsystem.components.ScIconButtonVariant
import com.signalcrow.signalcrow.designsystem.components.ScOptionMenuDialog
import com.signalcrow.signalcrow.designsystem.components.ScOptionMenuItem
import com.signalcrow.signalcrow.designsystem.components.ScSpinner
import com.signalcrow.signalcrow.model.Antenna
import com.signalcrow.signalcrow.model.CoverageManifestDto
import com.signalcrow.signalcrow.model.SearchDataDto
import com.signalcrow.signalcrow.service.AntennaCacheService
import com.signalcrow.signalcrow.service.CachedCamera
import com.signalcrow.signalcrow.service.OpenFreeMapStyle
import com.signalcrow.signalcrow.service.SignalCrowApi
import com.signalcrow.signalcrow.service.SignalCrowApiException
import com.signalcrow.signalcrow.service.UserSession
import com.signalcrow.signalcrow.service.supportsMapLibreLayers
import com.signalcrow.signalcrow.service.webNativeScroll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.rememberCameraState
import org.maplibre.compose.expressions.dsl.Feature
import org.maplibre.compose.expressions.dsl.asNumber
import org.maplibre.compose.expressions.dsl.asString
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.expressions.dsl.convertToColor
import org.maplibre.compose.expressions.dsl.interpolate
import org.maplibre.compose.expressions.dsl.linear
import org.maplibre.compose.expressions.dsl.not
import org.maplibre.compose.expressions.dsl.step
import org.maplibre.compose.expressions.dsl.zoom
import org.maplibre.compose.expressions.value.SymbolAnchor
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.layers.RasterLayer
import org.maplibre.compose.layers.SymbolLayer
import org.maplibre.compose.map.MapOptions
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.OrnamentOptions
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.GeoJsonOptions
import org.maplibre.compose.sources.TileSetOptions
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.sources.rememberRasterSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.compose.util.ClickResult
import org.maplibre.spatialk.geojson.Point
import org.maplibre.spatialk.geojson.Position
import kotlin.math.max
import kotlin.math.min
import kotlin.time.Duration.Companion.milliseconds

private enum class MapViewMode(val label: String) {
    Antennas("Antenas"),
    Coverage("Cobertura"),
}

private data class FilterOption(val key: String?, val label: String)

private val OperatorFilterOptions = listOf(
    FilterOption(null, "Todas"),
    FilterOption("movistar", "Movistar"),
    FilterOption("vodafone", "Vodafone"),
    FilterOption("orange", "Orange"),
    FilterOption("masmovil", "MásMóvil"),
    FilterOption("digi", "Digi"),
)

private val BandFilterOptions = listOf(
    FilterOption(null, "Todas"),
    FilterOption("5g", "5G (n78/n28)"),
    FilterOption("n78", "5G n78 · 3500"),
    FilterOption("n28", "5G n28 · 700"),
    FilterOption("b20", "4G B20 · 800"),
    FilterOption("b8", "2G/4G B8 · 900"),
    FilterOption("b3", "4G B3 · 1800"),
    FilterOption("b1", "4G B1 · 2100"),
    FilterOption("b7", "4G B7 · 2600"),
)

private const val UNCLUSTERED_LAYER_ID = "antennas-unclustered-layer"
private const val CLUSTER_HALO_LAYER_ID = "antennas-cluster-halo-layer"
private const val CLUSTER_CIRCLE_LAYER_ID = "antennas-cluster-circle-layer"
private const val CLUSTER_COUNT_LAYER_ID = "antennas-cluster-count-layer"
private const val COVERAGE_LAYER_ID = "signalcrow-coverage-layer"

@OptIn(FlowPreview::class)
@Composable
internal fun MapScreen(
    cacheService: AntennaCacheService,
    initialCamera: CachedCamera,
    initialStyle: OpenFreeMapStyle,
    userSession: UserSession? = null,
    onAccountClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val theme = LocalScTheme.current
    val scope = rememberCoroutineScope()
    val api = remember { SignalCrowApi() }

    DisposableEffect(api) {
        onDispose { api.close() }
    }

    var currentStyle by remember { mutableStateOf(initialStyle) }
    var viewMode by remember { mutableStateOf(MapViewMode.Antennas) }
    var selectedOperator by remember { mutableStateOf(OperatorFilterOptions.first()) }
    var selectedBand by remember { mutableStateOf(BandFilterOptions.first()) }

    var showStylePicker by remember { mutableStateOf(false) }
    var showOperatorPicker by remember { mutableStateOf(false) }
    var showBandPicker by remember { mutableStateOf(false) }

    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isSyncing by remember { mutableStateOf(false) }
    var syncAttempt by remember { mutableIntStateOf(0) }
    var allAntennas by remember { mutableStateOf(cacheService.antennas) }
    var selectedAntenna by remember { mutableStateOf<Antenna?>(null) }
    var coverageManifest by remember { mutableStateOf<CoverageManifestDto?>(null) }

    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<SearchDataDto?>(null) }
    var isSearching by remember { mutableStateOf(false) }

    var geoJsonText by remember {
        mutableStateOf("""{"type":"FeatureCollection","features":[]}""")
    }

    val cameraState = rememberCameraState(
        firstPosition = CameraPosition(
            target = Position(latitude = initialCamera.lat, longitude = initialCamera.lng),
            zoom = initialCamera.zoom,
        ),
    )

    LaunchedEffect(allAntennas, selectedOperator, selectedBand) {
        if (!supportsMapLibreLayers) return@LaunchedEffect
        geoJsonText = withContext(Dispatchers.Default) {
            val filtered = if (selectedOperator.key == null && selectedBand.key == null) {
                allAntennas
            } else {
                allAntennas.filter {
                    it.matchesOperator(selectedOperator.key) && it.matchesBand(selectedBand.key)
                }
            }
            Antenna.toCompactGeoJsonText(filtered)
        }
    }

    LaunchedEffect(searchQuery) {
        val q = searchQuery.trim()
        if (q.length < 2) {
            searchResults = null
            isSearching = false
            return@LaunchedEffect
        }
        isSearching = true
        delay(280)
        try {
            searchResults = api.search(q, limit = 8)
        } catch (_: Throwable) {
            searchResults = SearchDataDto()
        } finally {
            isSearching = false
        }
    }

    LaunchedEffect(viewMode) {
        if (viewMode == MapViewMode.Coverage && coverageManifest == null) {
            try {
                coverageManifest = api.fetchCoverageManifest()
            } catch (_: Throwable) {
                // Non-fatal
            }
        }
    }

    LaunchedEffect(cameraState) {
        snapshotFlow { cameraState.position }
            .distinctUntilChanged()
            .debounce(500L)
            .collect { pos ->
                cacheService.saveCamera(
                    CachedCamera(
                        lat = pos.target.latitude,
                        lng = pos.target.longitude,
                        zoom = pos.zoom,
                    ),
                )
            }
    }

    LaunchedEffect(syncAttempt) {
        if (allAntennas.isEmpty()) {
            val cached = cacheService.loadCachedAntennas()
            if (cached.isNotEmpty()) {
                allAntennas = cached
            }
        }

        statusMessage = null
        isSyncing = true
        try {
            val result = api.fetchCountrySnapshot(
                country = "ES",
                cachedAsset = if (allAntennas.isNotEmpty()) cacheService.loadCountryAsset() else null,
            )
            cacheService.saveCountryAsset(result.asset)
            if (!result.notModified && result.antennas.isNotEmpty()) {
                cacheService.replaceAllAndPersist(result.antennas)
                allAntennas = cacheService.antennas
            }
            statusMessage = null
        } catch (e: SignalCrowApiException) {
            statusMessage = e.message
        } catch (t: Throwable) {
            if (allAntennas.isEmpty()) {
                statusMessage = "No se pudieron cargar las antenas. Comprueba la conexión y vuelve a intentarlo."
            }
        } finally {
            isSyncing = false
        }
    }

    val markerStrokeColor = if (theme.isDark) theme.surface else ScColors.white

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(theme.page),
    ) {
        MaplibreMap(
            modifier = Modifier.fillMaxSize(),
            baseStyle = BaseStyle.Uri(currentStyle.url),
            cameraState = cameraState,
            options = MapOptions(
                ornamentOptions = OrnamentOptions(
                    isLogoEnabled = false,
                    isAttributionEnabled = true, // Provider credit always visible (Section 9)
                    isScaleBarEnabled = false,
                ),
            ),
            onMapClick = { _, _ ->
                if (selectedAntenna != null) selectedAntenna = null
                if (searchResults != null) searchResults = null
                ClickResult.Pass
            },
        ) {
            if (!supportsMapLibreLayers) return@MaplibreMap

            val manifest = coverageManifest
            if (viewMode == MapViewMode.Coverage && manifest != null && manifest.snapshot.isNotEmpty()) {
                val tileUrl = remember(manifest.snapshot, selectedOperator.key, selectedBand.key) {
                    api.buildCoverageTileUrl(
                        snapshot = manifest.snapshot,
                        operatorFilter = selectedOperator.key,
                        bandFilter = selectedBand.key,
                    )
                }
                key(tileUrl) {
                    val coverageSource = rememberRasterSource(
                        tiles = listOf(tileUrl),
                        options = TileSetOptions(
                            minZoom = manifest.minZoom,
                            maxZoom = manifest.maxZoom,
                        ),
                        tileSize = manifest.tileSize,
                    )
                    RasterLayer(
                        id = COVERAGE_LAYER_ID,
                        source = coverageSource,
                        opacity = const(0.65f),
                    )
                }
            }

            val antennasSource = rememberGeoJsonSource(
                data = GeoJsonData.JsonString(geoJsonText),
                options = GeoJsonOptions(
                    maxZoom = 14,
                    buffer = 64,
                    cluster = true,
                    clusterRadius = 28,
                    clusterMaxZoom = 11,
                ),
            )

            // Individual tower markers: point at z8-10, growing circle at z11-12, full pin from z13 (Section 9)
            CircleLayer(
                id = UNCLUSTERED_LAYER_ID,
                source = antennasSource,
                filter = !Feature.has("point_count"),
                color = Feature.get("c").convertToColor(),
                radius = interpolate(
                    type = linear(),
                    input = zoom(),
                    8 to const(3.5.dp),
                    11 to const(5.5.dp),
                    13 to const(8.dp),
                    16 to const(10.dp),
                ),
                strokeColor = const(markerStrokeColor),
                strokeWidth = const(2.dp),
                onClick = { features ->
                    val first = features.firstOrNull()
                    val id = (first?.properties?.get("id") as? JsonPrimitive)?.contentOrNull
                    val found = id?.let { cacheService.getById(it) }
                    if (found != null) {
                        searchResults = null
                        selectedAntenna = found
                        ClickResult.Consume
                    } else {
                        ClickResult.Pass
                    }
                },
            )

            // Cluster halo: 44dp diameter (22dp radius) at 18% accent opacity (Section 9)
            CircleLayer(
                id = CLUSTER_HALO_LAYER_ID,
                source = antennasSource,
                filter = Feature.has("point_count"),
                color = const(theme.accent.copy(alpha = 0.18f)),
                radius = step(
                    input = Feature.get("point_count").asNumber(),
                    fallback = const(22.dp),
                    100 to const(26.dp),
                    500 to const(30.dp),
                ),
            )

            // Cluster core: 28dp diameter (14dp radius) in theme accent (Section 9)
            CircleLayer(
                id = CLUSTER_CIRCLE_LAYER_ID,
                source = antennasSource,
                filter = Feature.has("point_count"),
                color = const(theme.accent),
                radius = step(
                    input = Feature.get("point_count").asNumber(),
                    fallback = const(14.dp),
                    100 to const(17.dp),
                    500 to const(20.dp),
                ),
                onClick = { features ->
                    val cluster = features.firstOrNull()
                    val point = cluster?.geometry as? Point
                    if (point != null) {
                        selectedAntenna = null
                        searchResults = null
                        val currentPos = cameraState.position
                        val targetZoom = min(17.0, currentPos.zoom + 2.2)
                        scope.launch {
                            cameraState.animateTo(
                                finalPosition = currentPos.copy(
                                    target = point.coordinates,
                                    zoom = targetZoom,
                                ),
                                duration = 300.milliseconds,
                            )
                        }
                        ClickResult.Consume
                    } else {
                        ClickResult.Pass
                    }
                },
            )

            SymbolLayer(
                id = CLUSTER_COUNT_LAYER_ID,
                source = antennasSource,
                filter = Feature.has("point_count"),
                textField = Feature.get("point_count_abbreviated").asString(),
                textFont = const(listOf("Noto Sans Bold", "Noto Sans Regular")),
                textSize = const(0.75.em),
                textColor = const(ScColors.white),
                textAnchor = const(SymbolAnchor.Center),
                textAllowOverlap = const(true),
                textIgnorePlacement = const(true),
            )
        }

        // Top floating controls (surface pills, max 520dp on wide screens so center stays open)
        Column(
            verticalArrangement = Arrangement.spacedBy(ScSpacing.sm),
            modifier = Modifier
                .align(Alignment.TopStart)
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = ScSpacing.lg, vertical = ScSpacing.md),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ScSpacing.sm),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .height(ScLayout.touchTarget)
                        .shadow(
                            elevation = 4.dp,
                            shape = ScRadius.shapeFull,
                            ambientColor = Color(0x26000000),
                            spotColor = Color(0x26000000),
                        )
                        .clip(ScRadius.shapeFull)
                        .background(theme.surface)
                        .padding(start = ScSpacing.lg, end = ScSpacing.xs),
                ) {
                    ScIcon(icon = ScIconType.Search, color = theme.textMuted, size = 18.dp)
                    Spacer(Modifier.width(ScSpacing.sm))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            BasicText(
                                text = "Buscar estación, eNB o municipio…",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = theme.typography.body.copy(color = theme.textMuted),
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = theme.typography.body.copy(color = theme.textStrong),
                            cursorBrush = SolidColor(theme.accentText),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (isSearching) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(36.dp),
                        ) {
                            ScSpinner(size = 16.dp, color = theme.accentText, strokeWidth = 2.dp)
                        }
                    } else if (searchQuery.isNotEmpty()) {
                        ScIconButton(
                            icon = ScIconType.Close,
                            variant = ScIconButtonVariant.Ghost,
                            size = 36.dp,
                            iconSize = 18.dp,
                            semanticLabel = "Limpiar búsqueda",
                            onClick = {
                                searchQuery = ""
                                searchResults = null
                            },
                        )
                    }
                }

                AccountAvatarButton(
                    session = userSession,
                    onClick = onAccountClick,
                    size = ScLayout.touchTarget,
                    circular = true,
                )
            }

            // Live search dropdown
            val results = searchResults
            val hasResults = results != null && (results.towers.isNotEmpty() || results.municipalities.isNotEmpty())
            val showEmptySearch = results != null && !hasResults && !isSearching && searchQuery.trim().length >= 2
            if (hasResults || showEmptySearch) {
                val searchScrollState = rememberScrollState()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp)
                        .shadow(
                            elevation = 8.dp,
                            shape = ScRadius.shapeCard,
                            ambientColor = Color(0x26000000),
                            spotColor = Color(0x26000000),
                        )
                        .clip(ScRadius.shapeCard)
                        .background(theme.surface)
                        .webNativeScroll(searchScrollState, isVertical = true)
                        .verticalScroll(searchScrollState)
                        .padding(ScSpacing.sm),
                ) {
                    if (showEmptySearch) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(ScSpacing.md),
                        ) {
                            ScIcon(icon = ScIconType.Search, color = theme.textMuted, size = 18.dp)
                            Spacer(Modifier.width(ScSpacing.sm))
                            BasicText(
                                text = "Sin resultados para «${searchQuery.trim()}»",
                                style = theme.typography.bodySmall.copy(color = theme.textSecondary),
                            )
                        }
                    }
                    if (results.municipalities.isNotEmpty()) {
                        BasicText(
                            text = "Municipios",
                            style = theme.typography.labelSmall.copy(color = theme.textMuted),
                            modifier = Modifier.padding(horizontal = ScSpacing.sm, vertical = ScSpacing.xs),
                        )
                        for (m in results.municipalities.take(4)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = ScLayout.touchTarget)
                                    .clip(ScRadius.shapeSmall)
                                    .clickable {
                                        searchQuery = m.name
                                        searchResults = null
                                        scope.launch {
                                            cameraState.animateTo(
                                                finalPosition = CameraPosition(
                                                    target = Position(latitude = m.latitude, longitude = m.longitude),
                                                    zoom = 13.0,
                                                ),
                                                duration = 300.milliseconds,
                                            )
                                        }
                                    }
                                    .padding(horizontal = ScSpacing.sm, vertical = ScSpacing.sm),
                            ) {
                                ScIcon(icon = ScIconType.MapPin, color = theme.textSecondary, size = 18.dp)
                                Spacer(Modifier.width(ScSpacing.md))
                                Column(modifier = Modifier.weight(1f)) {
                                    BasicText(text = m.name, style = theme.typography.rowLabel)
                                    val sub = listOfNotNull(
                                        m.province,
                                        m.towerCount?.let { "$it antenas" },
                                    ).joinToString(" · ")
                                    if (sub.isNotEmpty()) {
                                        BasicText(
                                            text = sub,
                                            style = theme.typography.bodySmall.copy(color = theme.textMuted),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (results.towers.isNotEmpty()) {
                        if (results.municipalities.isNotEmpty()) {
                            ScDivider(verticalMargin = ScSpacing.xs)
                        }
                        BasicText(
                            text = "Antenas",
                            style = theme.typography.labelSmall.copy(color = theme.textMuted),
                            modifier = Modifier.padding(horizontal = ScSpacing.sm, vertical = ScSpacing.xs),
                        )
                        for (t in results.towers.take(5)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = ScLayout.touchTarget)
                                    .clip(ScRadius.shapeSmall)
                                    .clickable {
                                        searchQuery = t.codigo.ifBlank { t.id.toString() }
                                        searchResults = null
                                        val matched = cacheService.getById(t.id.toString()) ?: Antenna(
                                            id = t.id.toString(),
                                            lat = t.lat,
                                            lng = t.lng,
                                            operatorName = t.operadora,
                                            technologies = t.tecnologias?.split(",")?.map { it.trim() }.orEmpty(),
                                            towerIds = t.colocatedTowerIds.ifEmpty { listOf(t.id) },
                                            address = t.direccion,
                                        )
                                        selectedAntenna = matched
                                        scope.launch {
                                            cameraState.animateTo(
                                                finalPosition = CameraPosition(
                                                    target = Position(latitude = t.lat, longitude = t.lng),
                                                    zoom = 15.5,
                                                ),
                                                duration = 300.milliseconds,
                                            )
                                        }
                                    }
                                    .padding(horizontal = ScSpacing.sm, vertical = ScSpacing.sm),
                            ) {
                                ScIcon(icon = ScIconType.Antenna, color = theme.textSecondary, size = 18.dp)
                                Spacer(Modifier.width(ScSpacing.md))
                                Column(modifier = Modifier.weight(1f)) {
                                    BasicText(
                                        text = listOfNotNull(t.codigo.takeIf { it.isNotBlank() }, t.operadora).joinToString(" · "),
                                        style = theme.typography.rowLabel,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    val sub = t.direccion ?: t.tecnologias ?: ""
                                    if (sub.isNotEmpty()) {
                                        BasicText(
                                            text = sub,
                                            style = theme.typography.bodySmall.copy(color = theme.textMuted),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Mode & Filter floating pills
            val hasActiveFilters = selectedOperator.key != null || selectedBand.key != null
            val filterBarScrollState = rememberScrollState()
            Row(
                horizontalArrangement = Arrangement.spacedBy(ScSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .webNativeScroll(filterBarScrollState, isVertical = false)
                    .horizontalScroll(filterBarScrollState),
            ) {
                // Mode switch pill (Antenas | Cobertura)
                Row(
                    modifier = Modifier
                        .shadow(
                            elevation = 3.dp,
                            shape = ScRadius.shapeFull,
                            ambientColor = Color(0x22000000),
                            spotColor = Color(0x22000000),
                        )
                        .clip(ScRadius.shapeFull)
                        .background(theme.surface)
                        .padding(ScSpacing.xs),
                ) {
                    for (mode in MapViewMode.entries) {
                        val isSelected = viewMode == mode
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .semantics { selected = isSelected }
                                .clip(ScRadius.shapeFull)
                                .background(if (isSelected) theme.well else Color.Transparent)
                                .clickable(role = Role.Tab) { viewMode = mode }
                                .padding(horizontal = ScSpacing.md, vertical = 6.dp),
                        ) {
                            BasicText(
                                text = mode.label,
                                style = theme.typography.control.copy(
                                    color = if (isSelected) theme.accentText else theme.textSecondary,
                                ),
                            )
                        }
                    }
                }

                MapFilterPill(
                    label = if (selectedOperator.key == null) "Operadora" else selectedOperator.label,
                    active = selectedOperator.key != null,
                    onClick = { showOperatorPicker = true },
                )

                MapFilterPill(
                    label = if (selectedBand.key == null) "Bandas" else selectedBand.label,
                    active = selectedBand.key != null,
                    onClick = { showBandPicker = true },
                )

                if (hasActiveFilters) {
                    MapFilterPill(
                        label = "Limpiar",
                        active = false,
                        leadingIcon = ScIconType.Close,
                        onClick = {
                            selectedOperator = OperatorFilterOptions.first()
                            selectedBand = BandFilterOptions.first()
                        },
                    )
                }
            }

            if (isSyncing && allAntennas.isEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .shadow(
                            elevation = 4.dp,
                            shape = ScRadius.shapeFull,
                            ambientColor = Color(0x22000000),
                            spotColor = Color(0x22000000),
                        )
                        .clip(ScRadius.shapeFull)
                        .background(theme.surface)
                        .padding(horizontal = ScSpacing.lg, vertical = ScSpacing.sm),
                ) {
                    ScSpinner(size = 16.dp, color = theme.accentText, strokeWidth = 2.dp)
                    Spacer(Modifier.width(ScSpacing.sm))
                    BasicText(
                        text = "Cargando antenas…",
                        style = theme.typography.bodySmall.copy(color = theme.text),
                    )
                }
            } else if (statusMessage != null) {
                ScAlertBanner(
                    message = statusMessage ?: "",
                    tone = ScFeedbackTone.Warning,
                    actionLabel = "Reintentar",
                    onAction = { syncAttempt++ },
                )
            }
        }

        // Right-side floating controls in `surface` pills (Section 9)
        Column(
            verticalArrangement = Arrangement.spacedBy(ScSpacing.sm),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = ScSpacing.lg),
        ) {
            ScIconButton(
                icon = ScIconType.Layers,
                variant = ScIconButtonVariant.Surface,
                circular = true,
                semanticLabel = "Estilo del mapa",
                onClick = { showStylePicker = true },
            )
            Column(
                modifier = Modifier
                    .shadow(
                        elevation = 4.dp,
                        shape = ScRadius.shapeFull,
                        ambientColor = Color(0x26000000),
                        spotColor = Color(0x26000000),
                    )
                    .clip(ScRadius.shapeFull)
                    .background(theme.surface),
            ) {
                ScIconButton(
                    icon = ScIconType.Plus,
                    variant = ScIconButtonVariant.Ghost,
                    semanticLabel = "Acercar",
                    onClick = {
                        val pos = cameraState.position
                        scope.launch {
                            cameraState.animateTo(
                                finalPosition = pos.copy(zoom = min(19.0, pos.zoom + 1.2)),
                                duration = 220.milliseconds,
                            )
                        }
                    },
                )
                Box(
                    modifier = Modifier
                        .width(ScLayout.touchTarget)
                        .height(1.dp)
                        .background(theme.border),
                )
                ScIconButton(
                    icon = ScIconType.Minus,
                    variant = ScIconButtonVariant.Ghost,
                    semanticLabel = "Alejar",
                    onClick = {
                        val pos = cameraState.position
                        scope.launch {
                            cameraState.animateTo(
                                finalPosition = pos.copy(zoom = max(3.0, pos.zoom - 1.2)),
                                duration = 220.milliseconds,
                            )
                        }
                    },
                )
            }
        }

        // Antenna details (384dp side panel on wide screens, bottom sheet on mobile)
        AntennaCardSheet(
            antenna = selectedAntenna,
            api = api,
            onClose = { selectedAntenna = null },
            modifier = Modifier.fillMaxSize(),
        )

        if (showStylePicker) {
            ScOptionMenuDialog(
                title = "Estilo del mapa",
                selectedValue = currentStyle,
                items = OpenFreeMapStyle.All.map { style ->
                    ScOptionMenuItem(value = style, label = style.label)
                },
                onSelect = { selected ->
                    showStylePicker = false
                    if (selected.id != currentStyle.id) {
                        cacheService.saveStyle(selected)
                        currentStyle = selected
                    }
                },
                onDismiss = { showStylePicker = false },
            )
        }

        if (showOperatorPicker) {
            ScOptionMenuDialog(
                title = "Filtrar por operadora",
                selectedValue = selectedOperator,
                items = OperatorFilterOptions.map { opt ->
                    ScOptionMenuItem(
                        value = opt,
                        label = opt.label,
                        dotColor = opt.key?.let { operatorColor(opt.label) },
                    )
                },
                onSelect = { selected ->
                    showOperatorPicker = false
                    selectedOperator = selected
                },
                onDismiss = { showOperatorPicker = false },
            )
        }

        if (showBandPicker) {
            ScOptionMenuDialog(
                title = "Filtrar por banda",
                selectedValue = selectedBand,
                items = BandFilterOptions.map { ScOptionMenuItem(value = it, label = it.label) },
                onSelect = { selected ->
                    showBandPicker = false
                    selectedBand = selected
                },
                onDismiss = { showBandPicker = false },
            )
        }
    }
}

@Composable
private fun MapFilterPill(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    leadingIcon: ScIconType? = null,
) {
    val theme = LocalScTheme.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = tween(ScDurations.FAST),
        label = "filterPillScale",
    )
    val bg = if (active) theme.accent else theme.surface
    val fg = if (active) theme.onAccent else theme.text

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .semantics { selected = active }
            .defaultMinSize(minHeight = 36.dp)
            .scale(scale)
            .shadow(
                elevation = 3.dp,
                shape = ScRadius.shapeFull,
                ambientColor = Color(0x22000000),
                spotColor = Color(0x22000000),
            )
            .clip(ScRadius.shapeFull)
            .background(bg)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            )
            .padding(horizontal = ScSpacing.md, vertical = ScSpacing.sm),
    ) {
        if (leadingIcon != null) {
            ScIcon(icon = leadingIcon, color = fg, size = 14.dp)
            Spacer(Modifier.width(ScSpacing.xs))
        }
        BasicText(
            text = label,
            style = theme.typography.control.copy(color = fg),
        )
    }
}
