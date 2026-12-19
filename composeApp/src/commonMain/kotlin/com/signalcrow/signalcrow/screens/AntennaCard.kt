package com.signalcrow.signalcrow.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.signalcrow.signalcrow.designsystem.LocalScTheme
import com.signalcrow.signalcrow.designsystem.ScIconType
import com.signalcrow.signalcrow.designsystem.ScLayout
import com.signalcrow.signalcrow.designsystem.ScRadius
import com.signalcrow.signalcrow.designsystem.ScSpacing
import com.signalcrow.signalcrow.designsystem.components.ScDivider
import com.signalcrow.signalcrow.designsystem.components.ScIconButton
import com.signalcrow.signalcrow.designsystem.components.ScIconButtonVariant
import com.signalcrow.signalcrow.designsystem.components.ScSpinner
import com.signalcrow.signalcrow.model.Antenna
import com.signalcrow.signalcrow.model.MeasurementDto
import com.signalcrow.signalcrow.model.TowerDetailDto
import com.signalcrow.signalcrow.service.SignalCrowApi
import com.signalcrow.signalcrow.service.webNativeScroll
import kotlinx.coroutines.launch
import kotlin.math.round

private data class OperatorBandEntry(
    val operatorName: String,
    val bands: List<String>,
)

private fun buildOperatorBandEntries(antenna: Antenna): List<OperatorBandEntry> {
    val rawNames = (antenna.operatorName ?: "")
        .split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }

    if (antenna.operatorBands.isNotEmpty()) {
        val entries = mutableListOf<OperatorBandEntry>()
        val seen = mutableSetOf<String>()

        for (name in rawNames) {
            val matchedKey = antenna.operatorBands.keys.firstOrNull {
                it.equals(name, ignoreCase = true)
            }
            val bands = matchedKey?.let { antenna.operatorBands[it] }.orEmpty()
            seen.add((matchedKey ?: name).lowercase())
            entries.add(OperatorBandEntry(operatorName = name, bands = sortBands(bands)))
        }

        for ((key, value) in antenna.operatorBands) {
            if (!seen.contains(key.lowercase())) {
                entries.add(OperatorBandEntry(operatorName = key, bands = sortBands(value)))
            }
        }

        if (entries.isNotEmpty()) return entries
    }

    val fallbackBands = sortBands(antenna.technologies)
    if (rawNames.isEmpty()) {
        return listOf(OperatorBandEntry(operatorName = "", bands = fallbackBands))
    }
    return rawNames.map { OperatorBandEntry(operatorName = it, bands = fallbackBands) }
}

private fun formatFixedEs(value: Double, decimals: Int): String {
    var factor = 1.0
    repeat(decimals) { factor *= 10.0 }
    val scaled = round(value * factor) / factor
    val str = scaled.toString()
    val dotIdx = str.indexOf('.')
    val raw = if (dotIdx == -1) {
        "$str.${"0".repeat(decimals)}"
    } else {
        val current = str.length - dotIdx - 1
        if (current >= decimals) str.substring(0, dotIdx + decimals + 1) else str + "0".repeat(decimals - current)
    }
    return raw.replace('.', ',')
}

private val SheetEaseOutCubic = CubicBezierEasing(0.33f, 1f, 0.68f, 1f)
private val SheetEaseInCubic = CubicBezierEasing(0.32f, 0f, 0.67f, 0f)

private fun collapsedFractionFor(operatorCount: Int): Float = when {
    operatorCount <= 1 -> 0.26f
    operatorCount == 2 -> 0.32f
    else -> 0.38f
}

/**
 * Antenna detail panel (DESIGN.md Section 4):
 * - On wide screens (>= 640dp): 384dp side panel alongside the map.
 * - On mobile (< 640dp): draggable bottom sheet.
 */
@Composable
internal fun AntennaCardSheet(
    antenna: Antenna?,
    api: SignalCrowApi,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalScTheme.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val currentOnClose by rememberUpdatedState(onClose)

    var displayedAntenna by remember { mutableStateOf(antenna) }
    val sheetHeightPx = remember { Animatable(0f) }
    var isClosing by remember { mutableStateOf(false) }

    if (antenna != null && antenna != displayedAntenna) {
        displayedAntenna = antenna
        isClosing = false
    }

    val current = displayedAntenna ?: return
    val sortedBands = remember(current) { sortBands(current.technologies) }
    val operatorEntries = remember(current) { buildOperatorBandEntries(current) }

    var loadingDetails by remember(current.id) { mutableStateOf(true) }
    var towerDetails by remember(current.id) { mutableStateOf<List<TowerDetailDto>>(emptyList()) }
    var measurements by remember(current.id) { mutableStateOf<List<MeasurementDto>>(emptyList()) }

    LaunchedEffect(current.id) {
        loadingDetails = true
        try {
            val ids = current.towerIds.ifEmpty {
                listOfNotNull(current.primaryTowerId)
            }
            val initial = api.fetchTowerDetails(ids)
            val allIds = buildSet {
                addAll(ids)
                for (t in initial) {
                    t.cluster?.siblingIds?.let { addAll(it) }
                    t.crossOperatorCluster?.towers?.forEach { add(it.id) }
                }
            }.toList()

            val full = if (allIds.size > ids.size) {
                api.fetchTowerDetails(allIds).ifEmpty { initial }
            } else {
                initial
            }
            towerDetails = full

            val primaryCodigo = full.firstOrNull()?.codigo
            if (!primaryCodigo.isNullOrBlank()) {
                measurements = api.fetchMeasurements(primaryCodigo)
            }
        } catch (_: Throwable) {
            // Keep cached summary if offline
        } finally {
            loadingDetails = false
        }
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
    ) {
        val isSidePanel = maxWidth >= ScLayout.sideRailBreakpoint

        if (isSidePanel) {
            if (antenna == null) return@BoxWithConstraints
            val scrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(ScLayout.sidePanelWidth)
                    .fillMaxHeight()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(ScSpacing.md)
                    .shadow(
                        elevation = 8.dp,
                        shape = ScRadius.shapeDialog,
                        ambientColor = Color(0x26000000),
                        spotColor = Color(0x26000000),
                    )
                    .clip(ScRadius.shapeDialog)
                    .background(theme.surface),
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = ScSpacing.lg, top = ScSpacing.lg, end = ScSpacing.sm),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(ScSpacing.sm),
                        modifier = Modifier.weight(1f),
                    ) {
                        for (entry in operatorEntries) {
                            OperatorBandsRow(
                                operatorName = entry.operatorName,
                                bands = entry.bands,
                            )
                        }
                    }
                    ScIconButton(
                        icon = ScIconType.Close,
                        onClick = currentOnClose,
                        variant = ScIconButtonVariant.Ghost,
                        semanticLabel = "Cerrar ficha de antena",
                    )
                }

                ScDivider(verticalMargin = ScSpacing.md)

                AntennaDetailBody(
                    current = current,
                    sortedBands = sortedBands,
                    loadingDetails = loadingDetails,
                    towerDetails = towerDetails,
                    measurements = measurements,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .webNativeScroll(scrollState, isVertical = true)
                        .verticalScroll(scrollState)
                        .padding(horizontal = ScSpacing.lg, vertical = ScSpacing.sm),
                )
            }
            return@BoxWithConstraints
        }

        // Mobile draggable bottom sheet
        val availableHeightPx = with(density) {
            if (maxHeight.value.isFinite() && maxHeight > 0.dp) maxHeight.toPx() else 720.dp.toPx()
        }
        val minCollapsedPx = with(density) { 184.dp.toPx() }
        val maxCollapsedPx = with(density) { 300.dp.toPx() }
        val collapsedHeightPx = (availableHeightPx * collapsedFractionFor(operatorEntries.size))
            .coerceIn(minCollapsedPx, maxCollapsedPx)
        val minExpandedPx = with(density) { 420.dp.toPx() }
        val expandedHeightPx = (availableHeightPx * 0.76f)
            .coerceIn(minExpandedPx.coerceAtMost(availableHeightPx * 0.85f), availableHeightPx * 0.85f)

        val scrollState = rememberScrollState()

        fun animateDismiss() {
            if (isClosing) return
            isClosing = true
            scope.launch {
                sheetHeightPx.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 200, easing = SheetEaseInCubic),
                )
                displayedAntenna = null
                isClosing = false
                currentOnClose()
            }
        }

        fun settleSheet(velocityY: Float) {
            scope.launch {
                val h = sheetHeightPx.value
                val dismissThreshold = collapsedHeightPx * 0.58f
                val expandMidpoint = collapsedHeightPx + (expandedHeightPx - collapsedHeightPx) * 0.38f

                when {
                    velocityY < -650f -> {
                        sheetHeightPx.animateTo(
                            targetValue = expandedHeightPx,
                            animationSpec = tween(durationMillis = 240, easing = SheetEaseOutCubic),
                        )
                    }
                    velocityY > 650f -> {
                        if (h > collapsedHeightPx + 24f) {
                            scrollState.animateScrollTo(0)
                            sheetHeightPx.animateTo(
                                targetValue = collapsedHeightPx,
                                animationSpec = tween(durationMillis = 220, easing = SheetEaseOutCubic),
                            )
                        } else {
                            animateDismiss()
                        }
                    }
                    h < dismissThreshold -> animateDismiss()
                    h >= expandMidpoint -> {
                        sheetHeightPx.animateTo(
                            targetValue = expandedHeightPx,
                            animationSpec = tween(durationMillis = 220, easing = SheetEaseOutCubic),
                        )
                    }
                    else -> {
                        if (scrollState.value > 0) scrollState.animateScrollTo(0)
                        sheetHeightPx.animateTo(
                            targetValue = collapsedHeightPx,
                            animationSpec = tween(durationMillis = 200, easing = SheetEaseOutCubic),
                        )
                    }
                }
            }
        }

        LaunchedEffect(antenna?.id) {
            if (antenna != null) {
                isClosing = false
                scrollState.scrollTo(0)
                sheetHeightPx.animateTo(
                    targetValue = collapsedHeightPx,
                    animationSpec = tween(durationMillis = 240, easing = SheetEaseOutCubic),
                )
            } else if (displayedAntenna != null) {
                isClosing = true
                sheetHeightPx.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 200, easing = SheetEaseInCubic),
                )
                displayedAntenna = null
                isClosing = false
            }
        }

        val nestedScrollConnection = remember(collapsedHeightPx, expandedHeightPx, scrollState) {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    val deltaY = available.y
                    if (deltaY < 0f && sheetHeightPx.value < expandedHeightPx) {
                        val next = (sheetHeightPx.value - deltaY).coerceIn(0f, expandedHeightPx)
                        val consumedY = sheetHeightPx.value - next
                        scope.launch { sheetHeightPx.snapTo(next) }
                        return Offset(0f, consumedY)
                    }
                    if (deltaY > 0f && scrollState.value == 0) {
                        val next = (sheetHeightPx.value - deltaY).coerceIn(0f, expandedHeightPx)
                        val consumedY = sheetHeightPx.value - next
                        scope.launch { sheetHeightPx.snapTo(next) }
                        return Offset(0f, consumedY)
                    }
                    return Offset.Zero
                }

                override fun onPostScroll(
                    consumed: Offset,
                    available: Offset,
                    source: NestedScrollSource,
                ): Offset {
                    if (available.y > 0f && scrollState.value == 0) {
                        val next = (sheetHeightPx.value - available.y).coerceIn(0f, expandedHeightPx)
                        val consumedY = sheetHeightPx.value - next
                        scope.launch { sheetHeightPx.snapTo(next) }
                        return Offset(0f, consumedY)
                    }
                    return Offset.Zero
                }

                override suspend fun onPreFling(available: Velocity): Velocity {
                    val isSheetMoving = sheetHeightPx.value < expandedHeightPx - 1f ||
                        (scrollState.value == 0 && available.y > 0f)
                    if (isSheetMoving) {
                        settleSheet(available.y)
                        return available
                    }
                    return Velocity.Zero
                }
            }
        }

        val headerDragState = rememberDraggableState { deltaY ->
            val next = (sheetHeightPx.value - deltaY).coerceIn(0f, expandedHeightPx)
            scope.launch { sheetHeightPx.snapTo(next) }
        }

        val isExpanded = sheetHeightPx.value >= (collapsedHeightPx + expandedHeightPx) * 0.5f
        val sheetHeightDp = with(density) { sheetHeightPx.value.coerceAtLeast(0f).toDp() }
        val sheetAlpha = if (collapsedHeightPx > 0f) {
            (sheetHeightPx.value / (collapsedHeightPx * 0.45f)).coerceIn(0f, 1f)
        } else {
            1f
        }

        val sheetShape = RoundedCornerShape(topStart = ScRadius.dialog, topEnd = ScRadius.dialog)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(sheetHeightDp)
                .alpha(sheetAlpha)
                .shadow(
                    elevation = 10.dp,
                    shape = sheetShape,
                    ambientColor = Color(0x26000000),
                    spotColor = Color(0x26000000),
                )
                .clip(sheetShape)
                .background(theme.surface)
                .nestedScroll(nestedScrollConnection)
                .navigationBarsPadding(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .draggable(
                        state = headerDragState,
                        orientation = Orientation.Vertical,
                        onDragStopped = { velocity -> settleSheet(velocity) },
                    )
                    .padding(start = ScSpacing.lg, top = ScSpacing.sm, end = ScSpacing.sm),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics {
                            contentDescription = if (isExpanded) "Contraer detalles de antena" else "Expandir detalles de antena"
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Button,
                        ) {
                            scope.launch {
                                val target = if (isExpanded) collapsedHeightPx else expandedHeightPx
                                if (isExpanded && scrollState.value > 0) {
                                    scrollState.animateScrollTo(0)
                                }
                                sheetHeightPx.animateTo(
                                    targetValue = target,
                                    animationSpec = tween(durationMillis = 240, easing = SheetEaseOutCubic),
                                )
                            }
                        }
                        .padding(bottom = ScSpacing.md),
                ) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(4.dp)
                            .clip(ScRadius.shapeFull)
                            .background(theme.borderInput),
                    )
                }

                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(ScSpacing.sm),
                        modifier = Modifier.weight(1f),
                    ) {
                        for (entry in operatorEntries) {
                            OperatorBandsRow(
                                operatorName = entry.operatorName,
                                bands = entry.bands,
                            )
                        }
                    }
                    ScIconButton(
                        icon = ScIconType.Close,
                        onClick = { animateDismiss() },
                        variant = ScIconButtonVariant.Ghost,
                        semanticLabel = "Cerrar ficha de antena",
                    )
                }

                ScDivider(verticalMargin = ScSpacing.md)
            }

            AntennaDetailBody(
                current = current,
                sortedBands = sortedBands,
                loadingDetails = loadingDetails,
                towerDetails = towerDetails,
                measurements = measurements,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .webNativeScroll(scrollState, isVertical = true)
                    .verticalScroll(scrollState)
                    .padding(start = ScSpacing.lg, end = ScSpacing.lg, bottom = ScSpacing.xxl),
            )
        }
    }
}

@Composable
private fun AntennaDetailBody(
    current: Antenna,
    sortedBands: List<String>,
    loadingDetails: Boolean,
    towerDetails: List<TowerDetailDto>,
    measurements: List<MeasurementDto>,
    modifier: Modifier = Modifier,
) {
    val theme = LocalScTheme.current
    val primaryDetail = towerDetails.firstOrNull()
    val displayAddress = primaryDetail?.direccion?.takeIf { it.isNotBlank() } ?: current.address
    val displayCodes = towerDetails.mapNotNull { it.codigo.takeIf { c -> c.isNotBlank() } }.distinct()

    Column(modifier = modifier) {
        if (loadingDetails) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = ScSpacing.md),
            ) {
                ScSpinner(size = 16.dp, color = theme.accentText, strokeWidth = 2.dp)
                Spacer(Modifier.width(ScSpacing.sm))
                BasicText(
                    text = "Cargando detalles de SignalCrow…",
                    style = theme.typography.bodySmall.copy(color = theme.textMuted),
                )
            }
        }

        DetailRow(
            label = "Estación",
            value = if (displayCodes.isNotEmpty()) displayCodes.joinToString(", ") else current.id,
            mono = true,
        )

        if (!primaryDetail?.nombre.isNullOrBlank()) {
            DetailRow(label = "Titular", value = primaryDetail!!.nombre!!)
        } else if (!current.operatorName.isNullOrEmpty()) {
            DetailRow(label = "Operador", value = current.operatorName)
        }

        if (sortedBands.isNotEmpty()) {
            DetailRow(
                label = "Bandas",
                value = sortedBands.joinToString(", ") { formatBandDisplay(it) },
            )
        }

        if (!displayAddress.isNullOrEmpty()) {
            DetailRow(label = "Dirección", value = displayAddress)
        }

        if (primaryDetail?.altura != null) {
            DetailRow(label = "Altitud", value = "${primaryDetail.altura.toInt()} m")
        }

        if (!primaryDetail?.source.isNullOrBlank()) {
            DetailRow(label = "Fuente", value = primaryDetail!!.source!!)
        }

        DetailRow(
            label = "Coordenadas",
            value = "${formatFixedEs(current.lat, 5)}, ${formatFixedEs(current.lng, 5)}",
        )

        val allBands = towerDetails.flatMap { it.bands }.filter { !it.banda.isNullOrBlank() }
        if (allBands.isNotEmpty()) {
            ScDivider(verticalMargin = ScSpacing.lg)
            BasicText(
                text = "Espectro y frecuencias (${allBands.size})",
                style = theme.typography.groupTitle,
            )
            Spacer(Modifier.height(ScSpacing.sm))
            Column(verticalArrangement = Arrangement.spacedBy(ScSpacing.xs)) {
                for (b in allBands.take(10)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(ScRadius.shapeSmall)
                            .background(theme.well)
                            .padding(horizontal = ScSpacing.md, vertical = ScSpacing.sm),
                    ) {
                        BasicText(
                            text = b.operadora ?: "—",
                            style = theme.typography.labelSmall.copy(color = theme.textStrong),
                            modifier = Modifier.width(88.dp),
                        )
                        BasicText(
                            text = "${b.banda} MHz",
                            style = theme.typography.bodySmall.copy(
                                color = theme.text,
                                fontFeatureSettings = "tnum",
                            ),
                            modifier = Modifier.weight(1f),
                        )
                        if (!b.technology.isNullOrBlank()) {
                            BasicText(
                                text = b.technology,
                                style = theme.typography.labelSmall.copy(color = theme.accentText),
                            )
                        }
                    }
                }
            }
        }

        if (measurements.isNotEmpty()) {
            ScDivider(verticalMargin = ScSpacing.lg)
            BasicText(
                text = "Exposición EM oficial (Minetur)",
                style = theme.typography.groupTitle,
            )
            Spacer(Modifier.height(ScSpacing.sm))
            val maxVm = measurements.mapNotNull { it.valorMedido }.maxOrNull()
            if (maxVm != null) {
                DetailRow(
                    label = "Máximo",
                    value = "${formatFixedEs(maxVm, 4)} V/m (${measurements.size} medidas)",
                )
            }
            for (m in measurements.take(4)) {
                val vm = m.valorMedido?.let { "${formatFixedEs(it, 4)} V/m" } ?: "—"
                val dist = m.distancia?.let { "${it.toInt()} m" } ?: "—"
                val az = m.acimut?.let { "${it.toInt()}°" } ?: "—"
                DetailRow(label = "Punto ($dist)", value = "$vm · acimut $az")
            }
        }

        Spacer(Modifier.height(ScSpacing.md))
        BasicText(
            text = "Datos de SignalCrow — signalcrow.com",
            style = theme.typography.labelSmall.copy(color = theme.textMuted),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OperatorBandsRow(
    operatorName: String,
    bands: List<String>,
) {
    val theme = LocalScTheme.current
    Column(
        verticalArrangement = Arrangement.spacedBy(ScSpacing.xs),
        modifier = Modifier.fillMaxWidth(),
    ) {
        RfOperatorDotLabel(operatorName = operatorName)
        if (bands.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(ScSpacing.xs),
                verticalArrangement = Arrangement.spacedBy(ScSpacing.xs),
                modifier = Modifier.fillMaxWidth(),
            ) {
                for (band in bands) {
                    RfBandChip(band = band)
                }
            }
        } else {
            BasicText(
                text = "Sin bandas registradas",
                style = theme.typography.bodySmall.copy(color = theme.textMuted),
            )
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    mono: Boolean = false,
) {
    val theme = LocalScTheme.current
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = ScSpacing.sm),
    ) {
        BasicText(
            text = label,
            style = theme.typography.bodySmall.copy(color = theme.textMuted),
            modifier = Modifier.width(104.dp),
        )
        BasicText(
            text = value,
            style = if (mono) {
                theme.typography.monoMedium.copy(color = theme.textStrong)
            } else {
                theme.typography.bodySmall.copy(
                    color = theme.textStrong,
                    fontFeatureSettings = "tnum",
                )
            },
            modifier = Modifier.weight(1f),
        )
    }
}
