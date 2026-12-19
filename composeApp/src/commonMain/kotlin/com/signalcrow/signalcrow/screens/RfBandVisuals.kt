package com.signalcrow.signalcrow.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.signalcrow.signalcrow.designsystem.LocalScTheme
import com.signalcrow.signalcrow.designsystem.ScColors
import com.signalcrow.signalcrow.designsystem.ScRadius
import com.signalcrow.signalcrow.designsystem.ScSpacing
import com.signalcrow.signalcrow.designsystem.ScThemeData
import com.signalcrow.signalcrow.model.CellularTechnology

internal data class BandTier(val order: Int, val level: Int)
internal data class BandStyle(val background: Color, val foreground: Color)

internal enum class RfSpectrumTier(
    val shortLabel: String,
    val badgeLabel: String,
    val coverageRating: Int, // 1..4
    val speedRating: Int,    // 1..4
) {
    LOW(
        shortLabel = "Baja",
        badgeLabel = "Cobertura",
        coverageRating = 4,
        speedRating = 1,
    ),
    MID_LOW(
        shortLabel = "Media-baja",
        badgeLabel = "Descarga",
        coverageRating = 3,
        speedRating = 2,
    ),
    MID(
        shortLabel = "Media",
        badgeLabel = "Equilibrio",
        coverageRating = 3,
        speedRating = 3,
    ),
    HIGH(
        shortLabel = "Alta",
        badgeLabel = "Capacidad",
        coverageRating = 2,
        speedRating = 4,
    ),
    ULTRA_5G(
        shortLabel = "5G C-Band",
        badgeLabel = "Ultra 5G",
        coverageRating = 1,
        speedRating = 4,
    ),
}

internal data class RfSpectrumSlot(
    val id: String,
    val displayCode: String,
    val matchCodes: Set<String>,
    val nominalMhz: Int,
    val axisLabel: String,
    val frequencyRangeLabel: String,
    val duplex: String,
    val tier: RfSpectrumTier,
    val description: String,
    val colorLevel: Int,
) {
    fun matches(rawBand: String?): Boolean {
        val normalized = normalizeBandCode(rawBand) ?: return false
        return normalized in matchCodes
    }
}

internal val StandardSpectrumSlots: List<RfSpectrumSlot> = listOf(
    RfSpectrumSlot(
        id = "700",
        displayCode = "B28/n28",
        matchCodes = setOf("B28", "N28"),
        nominalMhz = 700,
        axisLabel = "700",
        frequencyRangeLabel = "758–803 MHz",
        duplex = "FDD",
        tier = RfSpectrumTier.LOW,
        description = "Banda baja de gran alcance y penetración en interiores y zonas rurales (4G/5G).",
        colorLevel = 0,
    ),
    RfSpectrumSlot(
        id = "800",
        displayCode = "B20",
        matchCodes = setOf("B20", "N20"),
        nominalMhz = 800,
        axisLabel = "800",
        frequencyRangeLabel = "791–821 MHz",
        duplex = "FDD",
        tier = RfSpectrumTier.LOW,
        description = "Banda principal de cobertura 4G LTE en interiores y carreteras.",
        colorLevel = 1,
    ),
    RfSpectrumSlot(
        id = "900",
        displayCode = "B8",
        matchCodes = setOf("B8", "N8", "GSM 900", "E-GSM 900"),
        nominalMhz = 900,
        axisLabel = "900",
        frequencyRangeLabel = "925–960 MHz",
        duplex = "FDD",
        tier = RfSpectrumTier.LOW,
        description = "Banda clásica de largo alcance usada en 2G, 3G y refarming 4G/5G.",
        colorLevel = 2,
    ),
    RfSpectrumSlot(
        id = "1500",
        displayCode = "B32",
        matchCodes = setOf("B32"),
        nominalMhz = 1500,
        axisLabel = "1,5G",
        frequencyRangeLabel = "1452–1496 MHz",
        duplex = "SDL",
        tier = RfSpectrumTier.MID_LOW,
        description = "Banda suplementaria solo de descarga (SDL) para acelerar agregación de portadoras.",
        colorLevel = 3,
    ),
    RfSpectrumSlot(
        id = "1800",
        displayCode = "B3",
        matchCodes = setOf("B3", "N3", "DCS 1800"),
        nominalMhz = 1800,
        axisLabel = "1,8G",
        frequencyRangeLabel = "1805–1880 MHz",
        duplex = "FDD",
        tier = RfSpectrumTier.MID,
        description = "Pilar urbano de capacidad 4G LTE y ancla habitual para conexiones 5G NSA.",
        colorLevel = 4,
    ),
    RfSpectrumSlot(
        id = "2100",
        displayCode = "B1",
        matchCodes = setOf("B1", "N1"),
        nominalMhz = 2100,
        axisLabel = "2,1G",
        frequencyRangeLabel = "2110–2170 MHz",
        duplex = "FDD",
        tier = RfSpectrumTier.MID,
        description = "Banda media equilibrada entre cobertura urbana y buena velocidad 4G/5G DSS.",
        colorLevel = 5,
    ),
    RfSpectrumSlot(
        id = "2600",
        displayCode = "B7",
        matchCodes = setOf("B7", "N7", "B38", "N38", "B41", "N41"),
        nominalMhz = 2600,
        axisLabel = "2,6G",
        frequencyRangeLabel = "2570–2690 MHz",
        duplex = "FDD/TDD",
        tier = RfSpectrumTier.HIGH,
        description = "Alta capacidad en entornos urbanos densos y exteriores con gran demanda de datos.",
        colorLevel = 6,
    ),
    RfSpectrumSlot(
        id = "3500",
        displayCode = "n78",
        matchCodes = setOf("N78", "B42", "N77"),
        nominalMhz = 3500,
        axisLabel = "3,5G",
        frequencyRangeLabel = "3300–3800 MHz",
        duplex = "TDD",
        tier = RfSpectrumTier.ULTRA_5G,
        description = "Banda reina del 5G (C-Band) con ancho de banda masivo y baja latencia.",
        colorLevel = 7,
    ),
)

internal fun normalizeBandCode(rawBand: String?): String? {
    val trimmed = rawBand?.trim()?.uppercase() ?: return null
    return trimmed.takeIf { it.isNotEmpty() }
}

/**
 * Formats band codes per DESIGN.md Section 8:
 * B20 in 4G (uppercase B), n78 in 5G (lowercase n).
 */
internal fun formatBandDisplay(rawBand: String): String {
    val trimmed = rawBand.trim()
    if (trimmed.isEmpty()) return trimmed
    return if (trimmed.length >= 2 && (trimmed[0] == 'N' || trimmed[0] == 'n') && trimmed[1].isDigit()) {
        "n" + trimmed.substring(1)
    } else if (trimmed.length >= 2 && (trimmed[0] == 'B' || trimmed[0] == 'b') && trimmed[1].isDigit()) {
        "B" + trimmed.substring(1)
    } else {
        trimmed
    }
}

internal fun findSpectrumSlotForBand(rawBand: String?, frequencyMhz: Double? = null): RfSpectrumSlot? {
    val normalized = normalizeBandCode(rawBand)
    if (normalized != null) {
        StandardSpectrumSlots.firstOrNull { normalized in it.matchCodes }?.let { return it }
    }
    if (frequencyMhz != null) {
        return when {
            frequencyMhz in 700.0..790.0 -> StandardSpectrumSlots[0]
            frequencyMhz in 790.0..860.0 -> StandardSpectrumSlots[1]
            frequencyMhz in 860.0..1000.0 -> StandardSpectrumSlots[2]
            frequencyMhz in 1400.0..1600.0 -> StandardSpectrumSlots[3]
            frequencyMhz in 1700.0..1950.0 -> StandardSpectrumSlots[4]
            frequencyMhz in 1950.0..2300.0 -> StandardSpectrumSlots[5]
            frequencyMhz in 2300.0..2800.0 -> StandardSpectrumSlots[6]
            frequencyMhz in 3000.0..5000.0 -> StandardSpectrumSlots[7]
            else -> null
        }
    }
    return null
}

private val predefinedBandTiers: Map<String, BandTier> = mapOf(
    "B28" to BandTier(10, 0),
    "N28" to BandTier(15, 0),
    "B20" to BandTier(20, 1),
    "N20" to BandTier(22, 1),
    "B8" to BandTier(30, 2),
    "N8" to BandTier(35, 2),
    "GSM 900" to BandTier(36, 2),
    "E-GSM 900" to BandTier(37, 2),
    "B32" to BandTier(40, 3),
    "B3" to BandTier(50, 4),
    "N3" to BandTier(55, 4),
    "DCS 1800" to BandTier(56, 4),
    "B1" to BandTier(60, 5),
    "N1" to BandTier(65, 5),
    "B7" to BandTier(70, 6),
    "B38" to BandTier(72, 6),
    "N38" to BandTier(73, 6),
    "N7" to BandTier(75, 6),
    "B41" to BandTier(76, 6),
    "N41" to BandTier(77, 6),
    "B42" to BandTier(79, 7),
    "N78" to BandTier(80, 7),
    "N77" to BandTier(82, 7),
    "N258" to BandTier(90, 8),
    "N257" to BandTier(92, 8),
)

private val defaultBandTier = BandTier(50, 4)

internal fun tierForBand(band: String): BandTier =
    predefinedBandTiers[band.trim().uppercase()] ?: defaultBandTier

internal fun sortBands(bands: List<String>): List<String> =
    bands.sortedBy { tierForBand(it).order }

/**
 * Fixed per-band colors defined in DESIGN.md Section 8.
 * Shared frequencies share the same color (B28/n28, B1/n1).
 */
internal fun fixedBandColor(band: String): Color = when (band.trim().uppercase()) {
    "B28", "N28" -> ScColors.bandB28
    "B20", "N20" -> ScColors.bandB20
    "B8", "N8" -> ScColors.bandB8
    "B3", "N3" -> ScColors.bandB3
    "B1", "N1" -> ScColors.bandB1
    "B7", "N7", "B38", "N38", "B41", "N41" -> ScColors.bandB7
    "N78", "N77", "B42" -> ScColors.bandN78
    "N258", "N257" -> ScColors.bandN258
    "3G-2100", "UMTS 2100" -> ScColors.band3g2100
    "3G-900", "UMTS 900" -> ScColors.band3g900
    "2G-900", "GSM 900", "E-GSM 900" -> ScColors.band2g900
    "2G-1800", "DCS 1800" -> ScColors.band2g1800
    else -> ScColors.bandUnknown
}

internal fun styleForBand(band: String): BandStyle {
    val bg = fixedBandColor(band)
    return BandStyle(background = bg, foreground = ScColors.white)
}

/**
 * Operator dot color per DESIGN.md Section 8.
 * Always rendered as a dot next to the operator name, never as colored text.
 */
internal fun operatorColor(operatorName: String?): Color {
    val op = (operatorName ?: "").lowercase()
    return when {
        op.contains("movistar") || op.contains("telefónica") || op.contains("telefonica") || op.contains("o2") -> ScColors.opMovistar
        op.contains("vodafone") || op.contains("lowi") -> ScColors.opVodafone
        op.contains("orange") || op.contains("jazztel") || op.contains("simyo") -> ScColors.opOrange
        op.contains("yoigo") || op.contains("masmovil") || op.contains("másmóvil") || op.contains("xfera") || op.contains("pepephone") -> ScColors.opMasMovil
        op.contains("digi") -> ScColors.opDigi
        op.contains("comunidad") -> ScColors.opComunidad
        else -> ScColors.opOtros
    }
}

/**
 * Generation badge colors per DESIGN.md Section 8 (with WCAG AA contrast).
 */
internal fun generationBadgeColors(
    theme: ScThemeData,
    technology: CellularTechnology,
): Pair<Color, Color> = if (theme.isDark) {
    when (technology) {
        CellularTechnology.NR_SA, CellularTechnology.NR_NSA -> ScColors.gen5gDark to theme.page
        CellularTechnology.LTE -> ScColors.gen4gDark to theme.page
        CellularTechnology.WCDMA -> ScColors.gen3gDark to theme.page
        CellularTechnology.GSM -> theme.textMuted to theme.page
        CellularTechnology.UNKNOWN -> theme.well to theme.textMuted
    }
} else {
    when (technology) {
        CellularTechnology.NR_SA, CellularTechnology.NR_NSA -> ScColors.gen5gLight to ScColors.white
        CellularTechnology.LTE -> ScColors.gen4gLight to ScColors.genLightDarkText
        CellularTechnology.WCDMA -> ScColors.gen3gLight to ScColors.genLightDarkText
        CellularTechnology.GSM -> ScColors.gen2gLight to ScColors.white
        CellularTechnology.UNKNOWN -> theme.well to theme.textMuted
    }
}

internal fun generationShortCode(technology: CellularTechnology): String = when (technology) {
    CellularTechnology.NR_SA, CellularTechnology.NR_NSA -> "5G"
    CellularTechnology.LTE -> "4G"
    CellularTechnology.WCDMA -> "3G"
    CellularTechnology.GSM -> "2G"
    CellularTechnology.UNKNOWN -> "—"
}

/**
 * Live signal scale colors & labels (DESIGN.md Section 8 "Conexión en vivo").
 */
internal enum class LiveSignalLevel(val label: String, val color: Color) {
    Excellent("Excelente", ScColors.signalLiveExcellent),
    Good("Buena", ScColors.signalLiveGood),
    Fair("Regular", ScColors.signalLiveFair),
    Weak("Débil", ScColors.signalLiveWeak),
    Poor("Pobre", ScColors.signalLivePoor),
    Broken("Sin señal", ScColors.signalLiveBroken),
}

internal fun liveRsrpLevel(dbm: Int): LiveSignalLevel = when {
    dbm >= -80 -> LiveSignalLevel.Excellent
    dbm >= -90 -> LiveSignalLevel.Good
    dbm >= -100 -> LiveSignalLevel.Fair
    dbm >= -110 -> LiveSignalLevel.Weak
    dbm >= -125 -> LiveSignalLevel.Poor
    else -> LiveSignalLevel.Broken
}

internal fun liveRsrqLevel(db: Int): LiveSignalLevel = when {
    db >= -10 -> LiveSignalLevel.Excellent
    db >= -13 -> LiveSignalLevel.Good
    db >= -15 -> LiveSignalLevel.Fair
    db >= -20 -> LiveSignalLevel.Weak
    db >= -25 -> LiveSignalLevel.Poor
    else -> LiveSignalLevel.Broken
}

internal fun liveSnrLevel(db: Int): LiveSignalLevel = when {
    db >= 20 -> LiveSignalLevel.Excellent
    db >= 10 -> LiveSignalLevel.Good
    db >= 3 -> LiveSignalLevel.Fair
    db >= 0 -> LiveSignalLevel.Weak
    db >= -5 -> LiveSignalLevel.Poor
    else -> LiveSignalLevel.Broken
}

internal fun normalizeLiveRsrp(dbm: Int): Float =
    ((dbm - (-130f)) / (-70f - (-130f))).coerceIn(0f, 1f)

internal fun normalizeLiveRsrq(db: Int): Float =
    ((db - (-20f)) / (-3f - (-20f))).coerceIn(0f, 1f)

internal fun normalizeLiveSnr(db: Int): Float =
    ((db - (-10f)) / (30f - (-10f))).coerceIn(0f, 1f)

/**
 * Fixed-color band chip (DESIGN.md Section 8, chip radius 6dp, minimum 12sp).
 */
@Composable
internal fun RfBandChip(
    band: String,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 8.dp,
    verticalPadding: Dp = 4.dp,
    cornerRadius: Dp = ScRadius.chip,
    fontSize: TextUnit = 12.sp,
) {
    val theme = LocalScTheme.current
    val style = styleForBand(band)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(style.background)
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
    ) {
        BasicText(
            text = formatBandDisplay(band),
            style = theme.typography.pill.copy(
                color = style.foreground,
                fontSize = fontSize,
            ),
        )
    }
}

/**
 * Two-half cell chip (DESIGN.md Section 8):
 * Left half: generation ("4G" / "5G") with its fixed color.
 * Right half: band + nominal MHz ("B20 800") on `well`.
 */
@Composable
internal fun RfCellChip(
    technology: CellularTechnology,
    band: String?,
    nominalMhz: Int? = null,
    modifier: Modifier = Modifier,
) {
    val theme = LocalScTheme.current
    val (genBg, genFg) = generationBadgeColors(theme, technology)
    val rightText = buildString {
        if (!band.isNullOrBlank()) append(formatBandDisplay(band))
        if (nominalMhz != null && nominalMhz > 0) {
            if (isNotEmpty()) append(' ')
            append(nominalMhz)
        }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(ScRadius.shapeChip)
            .background(theme.well),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .background(genBg)
                .padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            BasicText(
                text = generationShortCode(technology),
                style = theme.typography.pill.copy(color = genFg),
            )
        }
        if (rightText.isNotEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                BasicText(
                    text = rightText,
                    style = theme.typography.pill.copy(
                        color = theme.text,
                        fontFeatureSettings = "tnum",
                    ),
                )
            }
        }
    }
}

/**
 * Operator dot + name (DESIGN.md Section 8 "Operadores"):
 * Operator color in a dot next to the name — never colored text.
 */
@Composable
internal fun RfOperatorDotLabel(
    operatorName: String?,
    modifier: Modifier = Modifier,
    dotSize: Dp = 10.dp,
) {
    val theme = LocalScTheme.current
    val color = operatorColor(operatorName)
    val display = operatorName?.takeIf { it.isNotBlank() } ?: "Operador desconocido"

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .size(dotSize)
                .clip(CircleShape)
                .background(color)
                .border(
                    width = 1.dp,
                    color = if (theme.isDark) theme.surface else ScColors.white,
                    shape = CircleShape,
                ),
        )
        Spacer(Modifier.width(ScSpacing.sm))
        BasicText(
            text = display,
            style = theme.typography.rowLabel,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Live radio metric bar (DESIGN.md Section 8 "Conexión en vivo"):
 * - 20dp tall over `track`, with the value written inside.
 * - Text `#020617` on filled bar; when value is missing, empty bar and "—", never 0.
 * - Screen reader announces "RSRP, −95 dBm".
 */
@Composable
internal fun RfLiveSignalBar(
    label: String,
    valueText: String?,
    level: LiveSignalLevel?,
    fraction: Float?,
    modifier: Modifier = Modifier,
) {
    val theme = LocalScTheme.current
    val accessibleValue = valueText ?: "sin dato"
    val clamped = fraction?.coerceIn(0f, 1f) ?: 0f

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ScSpacing.sm),
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = "$label, $accessibleValue"
            },
    ) {
        BasicText(
            text = label,
            style = theme.typography.labelSmall.copy(color = theme.textSecondary),
            modifier = Modifier.width(44.dp),
        )
        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = Modifier
                .weight(1f)
                .height(20.dp)
                .clip(ScRadius.shapeChip)
                .background(theme.track),
        ) {
            if (level != null && clamped > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(clamped.coerceAtLeast(0.14f))
                        .fillMaxHeight()
                        .clip(ScRadius.shapeChip)
                        .background(level.color),
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ScSpacing.sm),
            ) {
                BasicText(
                    text = valueText ?: "—",
                    style = theme.typography.pill.copy(
                        color = if (level != null && clamped > 0.25f) ScColors.signalLiveOnBar else theme.textStrong,
                        fontFeatureSettings = "tnum",
                    ),
                )
                if (level != null) {
                    BasicText(
                        text = level.label,
                        style = theme.typography.pill.copy(
                            color = if (clamped > 0.78f) ScColors.signalLiveOnBar else theme.textSecondary,
                            fontWeight = FontWeight.Medium,
                        ),
                    )
                }
            }
        }
    }
}
