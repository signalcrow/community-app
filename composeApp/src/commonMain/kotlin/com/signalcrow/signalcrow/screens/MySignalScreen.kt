package com.signalcrow.signalcrow.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.signalcrow.signalcrow.designsystem.LocalScTheme
import com.signalcrow.signalcrow.designsystem.ScDurations
import com.signalcrow.signalcrow.designsystem.ScIcon
import com.signalcrow.signalcrow.designsystem.ScIconType
import com.signalcrow.signalcrow.designsystem.ScLayout
import com.signalcrow.signalcrow.designsystem.ScRadius
import com.signalcrow.signalcrow.designsystem.ScSpacing
import com.signalcrow.signalcrow.designsystem.components.LocalScToast
import com.signalcrow.signalcrow.designsystem.components.ScAlertBanner
import com.signalcrow.signalcrow.designsystem.components.ScBadge
import com.signalcrow.signalcrow.designsystem.components.ScButton
import com.signalcrow.signalcrow.designsystem.components.ScButtonSize
import com.signalcrow.signalcrow.designsystem.components.ScButtonVariant
import com.signalcrow.signalcrow.designsystem.components.ScCard
import com.signalcrow.signalcrow.designsystem.components.ScDivider
import com.signalcrow.signalcrow.designsystem.components.ScEmptyState
import com.signalcrow.signalcrow.designsystem.components.ScFeedbackTone
import com.signalcrow.signalcrow.designsystem.components.ScIconButton
import com.signalcrow.signalcrow.designsystem.components.ScIconButtonVariant
import com.signalcrow.signalcrow.designsystem.components.ScSectionGroup
import com.signalcrow.signalcrow.designsystem.components.ScSpinner
import com.signalcrow.signalcrow.designsystem.components.ScTopBar
import com.signalcrow.signalcrow.model.CellularSignalSnapshot
import com.signalcrow.signalcrow.model.CellularTechnology
import com.signalcrow.signalcrow.model.NeighborCellInfo
import com.signalcrow.signalcrow.model.RfBandCalculator
import com.signalcrow.signalcrow.model.ServingCellInfo
import com.signalcrow.signalcrow.model.SignalPermissionStatus
import com.signalcrow.signalcrow.model.SignalSample
import com.signalcrow.signalcrow.service.CellularSignalService
import com.signalcrow.signalcrow.service.webNativeScroll
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.round

private const val MAX_HISTORY_SAMPLES = 40
private const val POLL_INTERVAL_MS = 2000L

internal data class BandSpectrumSlotState(
    val slot: RfSpectrumSlot,
    val isPrimaryConnected: Boolean = false,
    val isSecondaryNrConnected: Boolean = false,
    val primaryCode: String? = null,
    val secondaryCode: String? = null,
    val primaryDbm: Int? = null,
    val secondaryDbm: Int? = null,
    val activeFrequencyMhz: Double? = null,
    val activeBandwidthLabel: String? = null,
    val activeArfcn: Int? = null,
    val activeArfcnLabel: String? = null,
    val activePci: Int? = null,
    val neighbors: List<NeighborCellInfo> = emptyList(),
) {
    val isConnected: Boolean
        get() = isPrimaryConnected || isSecondaryNrConnected

    val hasNeighbors: Boolean
        get() = neighbors.isNotEmpty()

    val isDetected: Boolean
        get() = isConnected || hasNeighbors

    val bestNeighborDbm: Int?
        get() = neighbors.mapNotNull { it.dbm }.maxOrNull()

    val displayBandCode: String
        get() = primaryCode
            ?: secondaryCode
            ?: neighbors.firstOrNull { !it.band.isNullOrBlank() }?.band?.trim()?.uppercase()
            ?: slot.displayCode

    val representativeDbm: Int?
        get() = primaryDbm ?: secondaryDbm ?: bestNeighborDbm
}

internal fun buildSpectrumSlotStates(
    serving: ServingCellInfo?,
    neighbors: List<NeighborCellInfo>,
): List<BandSpectrumSlotState> {
    val primarySlot = serving?.let { findSpectrumSlotForBand(it.band, it.frequencyMhz) }
    val secondarySlot = serving?.secondaryNrBand?.let { findSpectrumSlotForBand(it) }

    val neighborsBySlotId = mutableMapOf<String, MutableList<NeighborCellInfo>>()
    for (cell in neighbors) {
        val matched = findSpectrumSlotForBand(cell.band, cell.frequencyMhz) ?: continue
        neighborsBySlotId.getOrPut(matched.id) { mutableListOf() }.add(cell)
    }

    val result = StandardSpectrumSlots.map { slot ->
        val isPrimary = primarySlot?.id == slot.id
        val isSecondary = secondarySlot?.id == slot.id
        val slotNeighbors = neighborsBySlotId[slot.id].orEmpty()
            .sortedByDescending { it.dbm ?: Int.MIN_VALUE }

        BandSpectrumSlotState(
            slot = slot,
            isPrimaryConnected = isPrimary,
            isSecondaryNrConnected = isSecondary,
            primaryCode = if (isPrimary) normalizeBandCode(serving?.band) else null,
            secondaryCode = if (isSecondary) normalizeBandCode(serving?.secondaryNrBand) else null,
            primaryDbm = if (isPrimary) serving?.primaryDbm else null,
            secondaryDbm = if (isSecondary) serving?.secondaryNrDbm else null,
            activeFrequencyMhz = if (isPrimary) serving?.frequencyMhz else null,
            activeBandwidthLabel = if (isPrimary) serving?.bandwidthMhzLabel else null,
            activeArfcn = if (isPrimary) serving?.arfcn else null,
            activeArfcnLabel = if (isPrimary) serving?.arfcnLabel else null,
            activePci = if (isPrimary) serving?.pci else null,
            neighbors = slotNeighbors,
        )
    }.toMutableList()

    val rawPrimary = normalizeBandCode(serving?.band)
    if (serving != null && rawPrimary != null && primarySlot == null) {
        val freq = serving.frequencyMhz?.toInt() ?: 0
        val extraSlot = RfSpectrumSlot(
            id = "extra_$rawPrimary",
            displayCode = rawPrimary,
            matchCodes = setOf(rawPrimary),
            nominalMhz = freq,
            axisLabel = if (freq >= 1000) "${formatOneDecimalEs(freq / 1000.0)}G" else rawPrimary,
            frequencyRangeLabel = serving.frequencyMhz?.let { "${formatOneDecimalEs(it)} MHz" } ?: "Banda especial",
            duplex = "RF",
            tier = if (freq >= 3000) RfSpectrumTier.ULTRA_5G else RfSpectrumTier.MID,
            description = "Banda activa detectada por el módem del dispositivo.",
            colorLevel = tierForBand(rawPrimary).level,
        )
        result.add(
            BandSpectrumSlotState(
                slot = extraSlot,
                isPrimaryConnected = true,
                primaryCode = rawPrimary,
                primaryDbm = serving.primaryDbm,
                activeFrequencyMhz = serving.frequencyMhz,
                activeBandwidthLabel = serving.bandwidthMhzLabel,
                activeArfcn = serving.arfcn,
                activeArfcnLabel = serving.arfcnLabel,
                activePci = serving.pci,
            ),
        )
    }

    return result
}

@Composable
internal fun MySignalScreen(
    signalService: CellularSignalService,
    modifier: Modifier = Modifier,
) {
    val theme = LocalScTheme.current
    val toast = LocalScToast.current
    val scope = rememberCoroutineScope()

    var snapshot by remember { mutableStateOf(CellularSignalSnapshot(isRefreshing = true)) }
    var isLive by remember { mutableStateOf(true) }
    var isRefreshingManual by remember { mutableStateOf(false) }
    val history = remember { mutableStateListOf<SignalSample>() }

    suspend fun refreshOnce() {
        val result = try {
            signalService.readSnapshot()
        } catch (_: Throwable) {
            snapshot.copy(isRefreshing = false)
        }
        snapshot = result.copy(isRefreshing = false)
        val serving = result.servingCell
        val dbm = serving?.primaryDbm
        if (dbm != null && serving.technology != CellularTechnology.UNKNOWN) {
            history.add(
                SignalSample(
                    timestampMs = result.updatedAtMs,
                    dbm = dbm,
                    technology = serving.technology,
                ),
            )
            if (history.size > MAX_HISTORY_SAMPLES) {
                history.removeAt(0)
            }
        }
    }

    LaunchedEffect(isLive) {
        if (!isLive) return@LaunchedEffect
        while (true) {
            refreshOnce()
            delay(POLL_INTERVAL_MS)
        }
    }

    val subtitle = when {
        snapshot.permissionStatus == SignalPermissionStatus.DENIED -> "Permisos necesarios para leer la señal"
        snapshot.permissionStatus == SignalPermissionStatus.RESTRICTED_BY_OS -> "Información básica de red"
        isLive -> "En vivo · cada 2 s"
        else -> "En pausa"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(theme.page),
    ) {
        ScTopBar(
            title = "Mi señal",
            subtitle = subtitle,
            leadingIcon = ScIconType.Signal,
            trailing = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(ScSpacing.sm),
                ) {
                    if (snapshot.permissionStatus == SignalPermissionStatus.GRANTED) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .semantics {
                                    contentDescription = if (isLive) "Pausar monitor en vivo" else "Reanudar monitor en vivo"
                                }
                                .defaultMinSize(minHeight = ScLayout.touchTarget)
                                .clip(ScRadius.shapeFull)
                                .background(theme.well)
                                .clickable(role = Role.Switch) { isLive = !isLive }
                                .padding(horizontal = ScSpacing.md, vertical = ScSpacing.sm),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (isLive) theme.switchOn else theme.textMuted),
                            )
                            Spacer(Modifier.width(ScSpacing.sm))
                            BasicText(
                                text = if (isLive) "En vivo" else "Pausado",
                                style = theme.typography.control.copy(
                                    color = if (isLive) theme.textStrong else theme.textSecondary,
                                ),
                            )
                        }
                    }

                    if (isRefreshingManual) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(ScLayout.touchTarget),
                        ) {
                            ScSpinner(size = 18.dp, color = theme.accentText, strokeWidth = 2.dp)
                        }
                    } else {
                        ScIconButton(
                            icon = ScIconType.Refresh,
                            variant = ScIconButtonVariant.Surface,
                            semanticLabel = "Actualizar señal",
                            onClick = {
                                scope.launch {
                                    isRefreshingManual = true
                                    refreshOnce()
                                    isRefreshingManual = false
                                }
                            },
                        )
                    }
                }
            },
        )

        val bodyScrollState = rememberScrollState()
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .webNativeScroll(bodyScrollState, isVertical = true)
                .verticalScroll(bodyScrollState)
                .padding(horizontal = ScSpacing.lg, vertical = ScSpacing.lg),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(ScSpacing.xxl),
                modifier = Modifier
                    .widthIn(max = ScLayout.contentMaxWidth)
                    .fillMaxWidth(),
            ) {
                if (snapshot.permissionStatus == SignalPermissionStatus.DENIED) {
                    PermissionRequestCard(
                        onRequestPermission = {
                            signalService.requestPermission { granted ->
                                if (granted) {
                                    toast.show(
                                        message = "Permisos concedidos. Leyendo señal móvil…",
                                        tone = ScFeedbackTone.Success,
                                    )
                                    scope.launch { refreshOnce() }
                                } else {
                                    toast.show(
                                        message = "Concede ubicación y estado del teléfono en ajustes.",
                                        tone = ScFeedbackTone.Warning,
                                    )
                                }
                            }
                        },
                    )
                }

                val limitation = snapshot.platformLimitationMessage
                if (!limitation.isNullOrBlank()) {
                    ScAlertBanner(
                        title = "Información del sistema",
                        message = limitation,
                        tone = ScFeedbackTone.Info,
                    )
                }

                val serving = snapshot.servingCell
                if (serving != null) {
                    ServingCellHeroCard(serving = serving)

                    if (snapshot.permissionStatus != SignalPermissionStatus.DENIED) {
                        BandSpectrumCard(
                            serving = serving,
                            neighbors = snapshot.neighborCells,
                        )
                    }
                } else if (snapshot.permissionStatus != SignalPermissionStatus.DENIED && snapshot.isRefreshing) {
                    ScCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(ScSpacing.md),
                            modifier = Modifier.padding(vertical = ScSpacing.md),
                        ) {
                            ScSpinner(size = 20.dp, color = theme.accentText)
                            BasicText(
                                text = "Leyendo señal móvil…",
                                style = theme.typography.body.copy(color = theme.textSecondary),
                            )
                        }
                    }
                } else if (snapshot.permissionStatus != SignalPermissionStatus.DENIED && !snapshot.isRefreshing) {
                    ScCard {
                        ScEmptyState(
                            icon = ScIconType.Antenna,
                            title = "Sin señal móvil detectada",
                            description = "Comprueba que la tarjeta SIM está activa y el modo avión desactivado.",
                        )
                    }
                }

                if (history.isNotEmpty()) {
                    SignalHistoryCard(samples = history.toList())
                }

                if (serving != null && hasTechnicalDetails(serving)) {
                    CellTechnicalDetailsCard(serving = serving)
                }

                if (snapshot.permissionStatus == SignalPermissionStatus.GRANTED) {
                    NeighborCellsCard(
                        neighbors = snapshot.neighborCells,
                        servingDbm = serving?.primaryDbm,
                    )
                }

                Spacer(Modifier.height(ScSpacing.sm))
            }
        }
    }
}

@Composable
private fun PermissionRequestCard(
    onRequestPermission: () -> Unit,
) {
    val theme = LocalScTheme.current
    ScCard {
        BasicText(
            text = "Permisos de radio y ubicación",
            style = theme.typography.screenTitle,
        )
        Spacer(Modifier.height(ScSpacing.sm))
        BasicText(
            text = "Para mostrar RSRP, RSRQ, SNR, banda activa, PCI, EARFCN y celdas vecinas en tiempo real, SignalCrow necesita permisos de ubicación precisa y estado del teléfono.",
            style = theme.typography.body.copy(color = theme.textSecondary),
        )
        Spacer(Modifier.height(ScSpacing.lg))
        ScButton(
            label = "Conceder permisos",
            variant = ScButtonVariant.Primary,
            size = ScButtonSize.Lg,
            leadingIcon = ScIconType.CheckSeal,
            expand = true,
            onClick = onRequestPermission,
        )
    }
}

/**
 * Connected Antenna & Live Signal Card (DESIGN.md Sections 1 & 8):
 * - Data first: main figure + unit beside it, operator dot, two-half cell chip.
 * - Live signal bars (20dp tall over `track`) for RSRP, RSRQ, and SNR.
 */
@Composable
private fun ServingCellHeroCard(
    serving: ServingCellInfo,
) {
    val theme = LocalScTheme.current
    val slot = findSpectrumSlotForBand(serving.band, serving.frequencyMhz)
    val rsrpLevel = serving.primaryDbm?.let { liveRsrpLevel(it) }

    ScCard {
        // 1. Operator dot + two-half cell chip
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            RfOperatorDotLabel(
                operatorName = serving.operatorName,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(ScSpacing.sm))
            RfCellChip(
                technology = serving.technology,
                band = serving.band,
                nominalMhz = slot?.nominalMhz,
            )
        }

        val metaParts = buildList {
            add(serving.technology.fullLabel)
            serving.plmn?.let { add("PLMN $it") }
            if (serving.isRoaming) add("Roaming")
        }.joinToString(" · ")
        Spacer(Modifier.height(ScSpacing.xs))
        BasicText(
            text = metaParts,
            style = theme.typography.bodySmall.copy(color = theme.textMuted),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(Modifier.height(ScSpacing.lg))

        // 2. Primary figure + unit beside it (Section 3: "**87,4** Mbps")
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                BasicText(
                    text = serving.primaryDbm?.toString() ?: "—",
                    style = theme.typography.figure.copy(fontSize = 36.sp, lineHeight = 40.sp),
                )
                if (serving.primaryDbm != null) {
                    Spacer(Modifier.width(ScSpacing.xs))
                    BasicText(
                        text = "dBm ${serving.primaryMetricLabel}",
                        style = theme.typography.bodySmall.copy(color = theme.textMuted),
                        modifier = Modifier.padding(bottom = 5.dp),
                    )
                }
            }
            if (rsrpLevel != null) {
                ScBadge(label = rsrpLevel.label)
            }
        }

        Spacer(Modifier.height(ScSpacing.lg))

        // 3. Live signal bars (Section 8: 20dp tall over `track`, missing = empty + "—")
        Column(verticalArrangement = Arrangement.spacedBy(ScSpacing.sm)) {
            RfLiveSignalBar(
                label = serving.primaryMetricLabel,
                valueText = serving.primaryDbm?.let { "$it dBm" },
                level = serving.primaryDbm?.let { liveRsrpLevel(it) },
                fraction = serving.primaryDbm?.let { normalizeLiveRsrp(it) },
            )
            RfLiveSignalBar(
                label = "RSRQ",
                valueText = serving.rsrqDb?.let { "$it dB" },
                level = serving.rsrqDb?.let { liveRsrqLevel(it) },
                fraction = serving.rsrqDb?.let { normalizeLiveRsrq(it) },
            )
            RfLiveSignalBar(
                label = "SNR",
                valueText = serving.sinrDb?.let { "$it dB" },
                level = serving.sinrDb?.let { liveSnrLevel(it) },
                fraction = serving.sinrDb?.let { normalizeLiveSnr(it) },
            )
        }

        // 4. Connected antenna identity well
        Spacer(Modifier.height(ScSpacing.lg))
        val primaryAntennaId = when {
            serving.enodebId != null && serving.sectorId != null ->
                "eNB ${serving.enodebId} · Sector ${serving.sectorId}"
            serving.pci != null -> "${serving.pciLabel} ${serving.pci}"
            serving.cellId != null -> "Cell ${serving.cellId}"
            else -> "Celda registrada"
        }
        val secondaryAntennaMeta = buildList {
            if (serving.enodebId != null && serving.pci != null) add("${serving.pciLabel} ${serving.pci}")
            serving.tac?.let { add("${serving.tacLabel} $it") }
            serving.bandwidthMhzLabel?.let { add(it) }
            serving.timingAdvance?.let { add("~${it * 78} m") }
        }.joinToString(" · ")

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(ScRadius.shapeSmall)
                .background(theme.well)
                .padding(horizontal = ScSpacing.md, vertical = ScSpacing.md),
        ) {
            ScIcon(icon = ScIconType.Antenna, color = theme.textSecondary, size = 18.dp)
            Spacer(Modifier.width(ScSpacing.md))
            Column(modifier = Modifier.weight(1f)) {
                BasicText(
                    text = primaryAntennaId,
                    style = theme.typography.monoMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (secondaryAntennaMeta.isNotEmpty()) {
                    Spacer(Modifier.height(2.dp))
                    BasicText(
                        text = secondaryAntennaMeta,
                        style = theme.typography.bodySmall.copy(
                            color = theme.textSecondary,
                            fontFeatureSettings = "tnum",
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // 5. Secondary 5G NR NSA carrier (if present)
        val hasSecondaryNr = !serving.secondaryNrBand.isNullOrBlank() || serving.secondaryNrDbm != null
        if (hasSecondaryNr) {
            Spacer(Modifier.height(ScSpacing.sm))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ScSpacing.sm),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ScRadius.shapeSmall)
                    .background(theme.well)
                    .padding(horizontal = ScSpacing.md, vertical = ScSpacing.sm),
            ) {
                RfCellChip(
                    technology = CellularTechnology.NR_NSA,
                    band = serving.secondaryNrBand,
                )
                BasicText(
                    text = "Portadora 5G NSA",
                    style = theme.typography.bodySmall.copy(color = theme.textSecondary),
                    modifier = Modifier.weight(1f),
                )
                BasicText(
                    text = serving.secondaryNrDbm?.let { "$it dBm" } ?: "—",
                    style = theme.typography.control.copy(
                        color = theme.textStrong,
                        fontFeatureSettings = "tnum",
                    ),
                )
            }
        }
    }
}

@Composable
private fun BandSpectrumCard(
    serving: ServingCellInfo,
    neighbors: List<NeighborCellInfo>,
) {
    val theme = LocalScTheme.current
    val slotStates = remember(serving, neighbors) {
        buildSpectrumSlotStates(serving, neighbors)
    }
    var selectedSlotId by remember { mutableStateOf<String?>(null) }

    val activeCount = slotStates.count { it.isConnected }
    val neighborOnlyCount = slotStates.count { !it.isConnected && it.hasNeighbors }
    val summaryLabel = buildList {
        if (activeCount > 0) add("$activeCount activa${if (activeCount > 1) "s" else ""}")
        if (neighborOnlyCount > 0) add("$neighborOnlyCount vecina${if (neighborOnlyCount > 1) "s" else ""}")
    }.joinToString(" · ").ifEmpty { "Referencia RF" }

    ScSectionGroup(
        title = "Espectro y bandas",
        subtitle = "Pulsa cualquier banda para ver detalles.",
    ) {
        ScCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                BasicText(
                    text = "700 MHz – 3,5 GHz",
                    style = theme.typography.bodySmall.copy(color = theme.textMuted),
                )
                ScBadge(label = summaryLabel)
            }

            Spacer(Modifier.height(ScSpacing.md))

            SpectrumBarChart(
                slots = slotStates,
                selectedSlotId = selectedSlotId,
                onSelectSlot = { id ->
                    selectedSlotId = if (selectedSlotId == id) null else id
                },
            )

            Spacer(Modifier.height(ScSpacing.md))

            Column(verticalArrangement = Arrangement.spacedBy(ScSpacing.sm)) {
                val rows = slotStates.chunked(2)
                for (rowSlots in rows) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(ScSpacing.sm),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        for (state in rowSlots) {
                            BandSpectrumTile(
                                state = state,
                                isSelected = selectedSlotId == state.slot.id,
                                onClick = {
                                    selectedSlotId = if (selectedSlotId == state.slot.id) null else state.slot.id
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (rowSlots.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            val inspected = slotStates.firstOrNull { it.slot.id == selectedSlotId }
            AnimatedVisibility(
                visible = inspected != null,
                enter = fadeIn(tween(ScDurations.NORMAL)) + expandVertically(tween(ScDurations.NORMAL)),
                exit = fadeOut(tween(ScDurations.FAST)) + shrinkVertically(tween(ScDurations.FAST)),
            ) {
                if (inspected != null) {
                    Column {
                        Spacer(Modifier.height(ScSpacing.md))
                        BandInspectorDrawer(
                            state = inspected,
                            onClose = { selectedSlotId = null },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpectrumBarChart(
    slots: List<BandSpectrumSlotState>,
    selectedSlotId: String?,
    onSelectSlot: (String) -> Unit,
) {
    val theme = LocalScTheme.current
    val trackColor = theme.track
    val inactiveColor = theme.iconFaint
    val accentColor = theme.accentText

    val animatedStrengths = slots.map { state ->
        val target = when {
            state.isPrimaryConnected -> RfBandCalculator.normalizedStrength(
                CellularTechnology.LTE,
                state.primaryDbm,
            ).coerceAtLeast(0.45f)
            state.isSecondaryNrConnected -> RfBandCalculator.normalizedStrength(
                CellularTechnology.NR_SA,
                state.secondaryDbm,
            ).coerceAtLeast(0.42f)
            state.hasNeighbors -> RfBandCalculator.normalizedStrength(
                CellularTechnology.LTE,
                state.bestNeighborDbm,
            ).coerceAtLeast(0.22f)
            else -> 0f
        }
        animateFloatAsState(
            targetValue = target,
            animationSpec = tween(durationMillis = ScDurations.MODAL, easing = FastOutSlowInEasing),
            label = "spectrumBar_${state.slot.id}",
        ).value
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(ScRadius.shapeSmall)
            .background(theme.well)
            .padding(ScSpacing.sm),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
        ) {
            if (slots.isEmpty()) return@Canvas
            val w = size.width
            val h = size.height
            val colW = w / slots.size
            val barW = (colW * 0.42f).coerceIn(8.dp.toPx(), 20.dp.toPx())
            val bottomPad = 4.dp.toPx()
            val topPad = 6.dp.toPx()
            val usableH = (h - topPad - bottomPad).coerceAtLeast(12f)

            slots.forEachIndexed { index, state ->
                val centerX = colW * index + colW / 2f
                val leftX = centerX - barW / 2f

                // Track rail
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(leftX, topPad),
                    size = Size(barW, usableH),
                    cornerRadius = CornerRadius(4.dp.toPx()),
                )

                val strength = animatedStrengths.getOrElse(index) { 0f }
                if (strength > 0.01f) {
                    val bh = (usableH * strength).coerceAtLeast(8.dp.toPx())
                    val topY = h - bottomPad - bh
                    val barColor = if (state.isConnected) {
                        fixedBandColor(state.displayBandCode)
                    } else {
                        inactiveColor
                    }
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(leftX, topY),
                        size = Size(barW, bh),
                        cornerRadius = CornerRadius(4.dp.toPx()),
                    )
                }

                if (selectedSlotId == state.slot.id) {
                    drawCircle(
                        color = accentColor,
                        radius = 3.dp.toPx(),
                        center = Offset(centerX, 3.dp.toPx()),
                    )
                }
            }
        }

        Spacer(Modifier.height(ScSpacing.xs))

        Row(modifier = Modifier.fillMaxWidth()) {
            for (state in slots) {
                val isHighlighted = state.isConnected || selectedSlotId == state.slot.id
                BasicText(
                    text = state.slot.axisLabel,
                    style = theme.typography.chartTick.copy(
                        fontWeight = if (isHighlighted) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (isHighlighted) theme.textStrong else theme.textSecondary,
                        textAlign = TextAlign.Center,
                    ),
                    maxLines = 1,
                    modifier = Modifier
                        .weight(1f)
                        .clip(ScRadius.shapeChip)
                        .clickable { onSelectSlot(state.slot.id) }
                        .padding(vertical = 2.dp),
                )
            }
        }
    }
}

@Composable
private fun BandSpectrumTile(
    state: BandSpectrumSlotState,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalScTheme.current
    Column(
        modifier = modifier
            .clip(ScRadius.shapeSmall)
            .background(theme.well)
            .then(
                if (isSelected) {
                    Modifier.border(1.5.dp, theme.accent, ScRadius.shapeSmall)
                } else {
                    Modifier
                },
            )
            .clickable(onClick = onClick)
            .padding(ScSpacing.md),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (state.isDetected) {
                RfBandChip(band = state.displayBandCode)
            } else {
                Box(
                    modifier = Modifier
                        .clip(ScRadius.shapeChip)
                        .background(theme.track)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    BasicText(
                        text = state.slot.displayCode,
                        style = theme.typography.pill.copy(color = theme.textSecondary),
                    )
                }
            }

            val statusText = when {
                state.isPrimaryConnected -> "Activa"
                state.isSecondaryNrConnected -> "5G NSA"
                state.hasNeighbors -> "${state.neighbors.size} vec."
                else -> state.slot.duplex
            }
            BasicText(
                text = statusText,
                style = theme.typography.labelSmall.copy(
                    color = if (state.isConnected) theme.accentText else theme.textSecondary,
                ),
                maxLines = 1,
            )
        }

        Spacer(Modifier.height(ScSpacing.sm))

        val freqText = when {
            state.activeFrequencyMhz != null -> "${formatOneDecimalEs(state.activeFrequencyMhz)} MHz"
            state.slot.nominalMhz > 0 -> "${state.slot.nominalMhz} MHz"
            else -> state.slot.frequencyRangeLabel
        }
        BasicText(
            text = freqText,
            style = theme.typography.control.copy(
                color = if (state.isDetected) theme.textStrong else theme.textSecondary,
                fontFeatureSettings = "tnum",
            ),
            maxLines = 1,
        )

        Spacer(Modifier.height(2.dp))

        val repDbm = state.representativeDbm
        BasicText(
            text = repDbm?.let { "$it dBm" } ?: state.slot.tier.badgeLabel,
            style = theme.typography.labelSmall.copy(
                color = theme.textSecondary,
                fontFeatureSettings = "tnum",
            ),
            maxLines = 1,
        )
    }
}

@Composable
private fun BandInspectorDrawer(
    state: BandSpectrumSlotState,
    onClose: () -> Unit,
) {
    val theme = LocalScTheme.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(ScRadius.shapeSmall)
            .background(theme.well)
            .padding(ScSpacing.md),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            RfBandChip(band = state.displayBandCode)
            Spacer(Modifier.width(ScSpacing.sm))
            Column(modifier = Modifier.weight(1f)) {
                BasicText(
                    text = "Banda ${formatBandDisplay(state.displayBandCode)} · ${state.slot.frequencyRangeLabel}",
                    style = theme.typography.control.copy(color = theme.textStrong),
                )
                BasicText(
                    text = "${state.slot.duplex} · Gama ${state.slot.tier.shortLabel.lowercase()}",
                    style = theme.typography.labelSmall.copy(color = theme.textSecondary),
                )
            }
            ScIconButton(
                icon = ScIconType.Close,
                variant = ScIconButtonVariant.Ghost,
                size = 36.dp,
                iconSize = 18.dp,
                semanticLabel = "Cerrar detalle de banda",
                onClick = onClose,
            )
        }

        Spacer(Modifier.height(ScSpacing.sm))
        BasicText(
            text = state.slot.description,
            style = theme.typography.bodySmall.copy(color = theme.textSecondary),
        )

        if (state.isConnected || state.hasNeighbors) {
            ScDivider(verticalMargin = ScSpacing.md)
            if (state.isPrimaryConnected) {
                val liveSummary = buildList {
                    state.primaryDbm?.let { add("$it dBm") }
                    state.activeFrequencyMhz?.let { add("${formatOneDecimalEs(it)} MHz") }
                    state.activeBandwidthLabel?.let { add(it) }
                    state.activeArfcn?.let { add("${state.activeArfcnLabel ?: "ARFCN"} $it") }
                    state.activePci?.let { add("PCI $it") }
                }.joinToString(" · ")
                BasicText(
                    text = "Conectada: $liveSummary",
                    style = theme.typography.mono.copy(color = theme.textStrong),
                )
            }
            if (state.hasNeighbors) {
                val preview = state.neighbors.take(3).joinToString(", ") { cell ->
                    val pci = cell.pci?.let { "PCI $it" } ?: cell.technology.shortLabel
                    val dbm = cell.dbm?.let { " ($it dBm)" } ?: ""
                    "$pci$dbm"
                }
                BasicText(
                    text = "Vecinas (${state.neighbors.size}): $preview",
                    style = theme.typography.bodySmall.copy(
                        color = theme.textSecondary,
                        fontFeatureSettings = "tnum",
                    ),
                    modifier = Modifier.padding(top = if (state.isConnected) ScSpacing.xs else 0.dp),
                )
            }
        }
    }
}

/**
 * Signal history line chart (DESIGN.md Section 8 "Gráficos"):
 * - Line chart for time-series data, no decorative gradient fill, subtle grid, 12sp chart ticks.
 */
@Composable
private fun SignalHistoryCard(
    samples: List<SignalSample>,
) {
    val theme = LocalScTheme.current
    val dbmValues = samples.map { it.dbm }
    val minVal = dbmValues.minOrNull()
    val maxVal = dbmValues.maxOrNull()
    val avgVal = if (dbmValues.isNotEmpty()) round(dbmValues.average()).toInt() else null

    val lineColor = theme.accentText
    val gridColor = theme.border
    val surfaceColor = theme.surface

    ScSectionGroup(title = "Historial en vivo (${samples.size})") {
        ScCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .height(112.dp)
                        .padding(end = ScSpacing.sm, top = 2.dp, bottom = 2.dp),
                ) {
                    BasicText(text = "−70", style = theme.typography.chartTick)
                    BasicText(text = "−90", style = theme.typography.chartTick)
                    BasicText(text = "−110", style = theme.typography.chartTick)
                }

                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .height(112.dp),
                ) {
                    val w = size.width
                    val h = size.height
                    val chartMin = -130f
                    val chartMax = -70f

                    fun yFor(dbm: Int): Float {
                        val norm = ((dbm - chartMin) / (chartMax - chartMin)).coerceIn(0f, 1f)
                        return h - (norm * (h - 16f)) - 8f
                    }

                    for (refDbm in listOf(-70, -90, -110)) {
                        val y = yFor(refDbm)
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 1.dp.toPx(),
                        )
                    }

                    if (samples.size == 1) {
                        val center = Offset(w * 0.5f, yFor(samples.first().dbm))
                        drawCircle(color = surfaceColor, radius = 5.dp.toPx(), center = center)
                        drawCircle(color = lineColor, radius = 3.5.dp.toPx(), center = center)
                        return@Canvas
                    }

                    val stepX = w / (samples.size - 1).coerceAtLeast(1)
                    val linePath = Path()
                    samples.forEachIndexed { index, sample ->
                        val pt = Offset(index * stepX, yFor(sample.dbm))
                        if (index == 0) linePath.moveTo(pt.x, pt.y) else linePath.lineTo(pt.x, pt.y)
                    }
                    drawPath(
                        path = linePath,
                        color = lineColor,
                        style = Stroke(
                            width = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                    )
                    val lastPt = Offset(w, yFor(samples.last().dbm))
                    drawCircle(color = surfaceColor, radius = 5.dp.toPx(), center = lastPt)
                    drawCircle(color = lineColor, radius = 3.5.dp.toPx(), center = lastPt)
                }
            }

            Spacer(Modifier.height(ScSpacing.md))

            Row(
                horizontalArrangement = Arrangement.spacedBy(ScSpacing.sm),
                modifier = Modifier.fillMaxWidth(),
            ) {
                HistoryStatWell("Mín.", minVal?.let { "$it dBm" } ?: "—", Modifier.weight(1f))
                HistoryStatWell("Media", avgVal?.let { "$it dBm" } ?: "—", Modifier.weight(1f))
                HistoryStatWell("Máx.", maxVal?.let { "$it dBm" } ?: "—", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun HistoryStatWell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val theme = LocalScTheme.current
    Column(
        modifier = modifier
            .clip(ScRadius.shapeSmall)
            .background(theme.well)
            .padding(horizontal = ScSpacing.md, vertical = ScSpacing.sm),
    ) {
        BasicText(text = label, style = theme.typography.labelSmall.copy(color = theme.textSecondary))
        Spacer(Modifier.height(2.dp))
        BasicText(
            text = value,
            style = theme.typography.control.copy(
                color = theme.textStrong,
                fontFeatureSettings = "tnum",
            ),
        )
    }
}

@Composable
private fun CellTechnicalDetailsCard(
    serving: ServingCellInfo,
) {
    val theme = LocalScTheme.current
    val specs = buildList<Triple<String, String, Boolean>> {
        if (serving.enodebId != null && serving.sectorId != null) {
            add(Triple("eNodeB / Sector", "${serving.enodebId} · S${serving.sectorId}", true))
        }
        serving.pci?.let { add(Triple(serving.pciLabel, it.toString(), true)) }
        serving.arfcn?.let { add(Triple(serving.arfcnLabel, it.toString(), true)) }
        serving.tac?.let { add(Triple(serving.tacLabel, it.toString(), true)) }
        val bandText = buildString {
            serving.band?.let { append(formatBandDisplay(it)) }
            serving.frequencyMhz?.let {
                if (isNotEmpty()) append(" · ")
                append("${formatOneDecimalEs(it)} MHz")
            }
        }
        if (bandText.isNotEmpty()) add(Triple("Banda y frecuencia", bandText, false))
        serving.bandwidthMhzLabel?.let { add(Triple("Ancho de banda", it, false)) }
        serving.cellId?.let { add(Triple("Cell ID", it.toString(), true)) }
        serving.cqi?.let { add(Triple("CQI", "$it / 15", false)) }
        serving.plmn?.let { add(Triple("PLMN", it, true)) }
        serving.timingAdvance?.let { ta ->
            val estMeters = ta * 78
            val distText = if (estMeters >= 1000) "~${formatOneDecimalEs(estMeters / 1000.0)} km" else "~$estMeters m"
            add(Triple("Distancia (TA $ta)", distText, false))
        }
        if (!serving.simOperatorName.isNullOrBlank() && serving.simOperatorName != serving.operatorName) {
            add(Triple("Operador SIM", serving.simOperatorName, false))
        }
    }

    if (specs.isEmpty()) return

    ScSectionGroup(title = "Identidad de la celda") {
        ScCard {
            Column(verticalArrangement = Arrangement.spacedBy(ScSpacing.sm)) {
                for (pair in specs.chunked(2)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(ScSpacing.sm),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        for ((label, value, isMono) in pair) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(ScRadius.shapeSmall)
                                    .background(theme.well)
                                    .padding(horizontal = ScSpacing.md, vertical = ScSpacing.sm),
                            ) {
                                BasicText(
                                    text = label,
                                    style = theme.typography.labelSmall.copy(color = theme.textSecondary),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(2.dp))
                                BasicText(
                                    text = value,
                                    style = if (isMono) {
                                        theme.typography.monoMedium
                                    } else {
                                        theme.typography.control.copy(
                                            color = theme.textStrong,
                                            fontFeatureSettings = "tnum",
                                        )
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NeighborCellsCard(
    neighbors: List<NeighborCellInfo>,
    servingDbm: Int?,
) {
    val theme = LocalScTheme.current
    val availableBands = remember(neighbors) {
        sortBands(neighbors.mapNotNull { normalizeBandCode(it.band) }.distinct())
    }
    var selectedBandFilter by remember(availableBands) { mutableStateOf<String?>(null) }

    val filteredNeighbors = remember(neighbors, selectedBandFilter) {
        if (selectedBandFilter == null) {
            neighbors
        } else {
            neighbors.filter { normalizeBandCode(it.band) == selectedBandFilter }
        }
    }

    ScSectionGroup(title = "Celdas vecinas (${neighbors.size})") {
        ScCard {
            if (availableBands.size >= 2) {
                val chipsScrollState = rememberScrollState()
                Row(
                    horizontalArrangement = Arrangement.spacedBy(ScSpacing.sm),
                    modifier = Modifier
                        .fillMaxWidth()
                        .webNativeScroll(chipsScrollState, isVertical = false)
                        .horizontalScroll(chipsScrollState),
                ) {
                    NeighborFilterChip(
                        label = "Todas (${neighbors.size})",
                        selected = selectedBandFilter == null,
                        onClick = { selectedBandFilter = null },
                    )
                    for (band in availableBands) {
                        val count = neighbors.count { normalizeBandCode(it.band) == band }
                        NeighborFilterChip(
                            label = "${formatBandDisplay(band)} · $count",
                            selected = selectedBandFilter == band,
                            onClick = {
                                selectedBandFilter = if (selectedBandFilter == band) null else band
                            },
                        )
                    }
                }
                Spacer(Modifier.height(ScSpacing.md))
            }

            if (filteredNeighbors.isEmpty()) {
                BasicText(
                    text = "No se detectan celdas vecinas en este momento.",
                    style = theme.typography.bodySmall.copy(color = theme.textSecondary),
                )
                return@ScCard
            }

            Column(verticalArrangement = Arrangement.spacedBy(ScSpacing.sm)) {
                for (cell in filteredNeighbors) {
                    val deltaDb = if (servingDbm != null && cell.dbm != null) cell.dbm - servingDbm else null

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(ScRadius.shapeSmall)
                            .background(theme.well)
                            .padding(horizontal = ScSpacing.md, vertical = ScSpacing.md),
                    ) {
                        val bandLabel = normalizeBandCode(cell.band)
                        if (bandLabel != null) {
                            RfBandChip(band = bandLabel)
                        } else {
                            RfCellChip(technology = cell.technology, band = null)
                        }

                        Spacer(Modifier.width(ScSpacing.md))

                        Column(modifier = Modifier.weight(1f)) {
                            val primaryInfo = buildList {
                                add(cell.technology.shortLabel)
                                cell.pci?.let { add("PCI $it") }
                                cell.frequencyMhz?.let { add("${formatOneDecimalEs(it)} MHz") }
                            }.joinToString(" · ")
                            BasicText(
                                text = primaryInfo,
                                style = theme.typography.control.copy(
                                    color = theme.textStrong,
                                    fontFeatureSettings = "tnum",
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            val secondaryInfo = buildList {
                                cell.arfcn?.let { add("ARFCN $it") }
                                cell.rsrqDb?.let { add("RSRQ $it dB") }
                            }.joinToString(" · ")
                            if (secondaryInfo.isNotEmpty()) {
                                BasicText(
                                    text = secondaryInfo,
                                    style = theme.typography.labelSmall.copy(
                                        color = theme.textSecondary,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Spacer(Modifier.width(ScSpacing.sm))

                        Column(horizontalAlignment = Alignment.End) {
                            BasicText(
                                text = cell.dbm?.let { "$it dBm" } ?: "—",
                                style = theme.typography.control.copy(
                                    color = theme.textStrong,
                                    fontFeatureSettings = "tnum",
                                ),
                            )
                            if (deltaDb != null) {
                                val deltaText = if (deltaDb >= 0) "+$deltaDb dB" else "$deltaDb dB"
                                BasicText(
                                    text = deltaText,
                                    style = theme.typography.labelSmall.copy(
                                        color = if (deltaDb > 0) theme.success else theme.textSecondary,
                                        fontFeatureSettings = "tnum",
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NeighborFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val theme = LocalScTheme.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .defaultMinSize(minHeight = 36.dp)
            .clip(ScRadius.shapeFull)
            .background(if (selected) theme.accent else theme.well)
            .clickable(onClick = onClick)
            .padding(horizontal = ScSpacing.md, vertical = 6.dp),
    ) {
        BasicText(
            text = label,
            style = theme.typography.pill.copy(
                color = if (selected) theme.onAccent else theme.text,
            ),
        )
    }
}

private fun hasTechnicalDetails(serving: ServingCellInfo): Boolean =
    serving.band != null ||
        serving.frequencyMhz != null ||
        serving.arfcn != null ||
        serving.pci != null ||
        serving.cellId != null ||
        serving.tac != null ||
        serving.plmn != null ||
        serving.timingAdvance != null

private fun formatOneDecimalEs(value: Double): String {
    val rounded = round(value * 10.0) / 10.0
    return if (rounded == rounded.toInt().toDouble()) {
        rounded.toInt().toString()
    } else {
        rounded.toString().replace('.', ',')
    }
}
