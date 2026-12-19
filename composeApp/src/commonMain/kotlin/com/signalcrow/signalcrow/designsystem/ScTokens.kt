package com.signalcrow.signalcrow.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * SignalCrow CE design tokens — directly aligned with DESIGN.md.
 *
 * Non-theme-dependent constants: destructive button fill, signal scales,
 * generation colors, band colors, and operator colors.
 */
internal object ScColors {
    val white = Color(0xFFFFFFFF)
    val black = Color(0xFF000000)

    // Destructive button fill (error text/icons use theme.error)
    val destructive = Color(0xFFDC2626)
    val destructivePressed = Color(0xFFB91C1C)

    // Gray button translucent fills (Section 7)
    val grayButtonLight = Color(0x2664748B)        // #64748b at 15%
    val grayButtonLightPressed = Color(0x3D64748B) // #64748b at 24%
    val grayButtonDark = Color(0x1AFFFFFF)         // #ffffff at 10%
    val grayButtonDarkPressed = Color(0x2BFFFFFF)  // #ffffff at 17%

    // Map signal scale (by RSRP)
    val signalMapExcellent = Color(0xFF00E676)
    val signalMapGood = Color(0xFF16A34A)
    val signalMapFair = Color(0xFFFACC15)
    val signalMapPoor = Color(0xFFEF4444)
    val signalMapNoService = Color(0xFF6B7280)
    val signalMapUnknown = Color(0xFF94A3B8)

    // Live connection signal scale (text #020617 on top)
    val signalLiveOnBar = Color(0xFF020617)
    val signalLiveExcellent = Color(0xFF34D399)
    val signalLiveGood = Color(0xFF4ADE80)
    val signalLiveFair = Color(0xFFA3E635)
    val signalLiveWeak = Color(0xFFFBBF24)
    val signalLivePoor = Color(0xFFFB923C)
    val signalLiveBroken = Color(0xFFF87171)

    // Generation colors (Section 8)
    val gen2gLight = Color(0xFF64748B)
    val gen3gLight = Color(0xFF10B981)
    val gen4gLight = Color(0xFF0EA5E9)
    val gen5gLight = Color(0xFF8B5CF6)
    val genLightDarkText = Color(0xFF0F172A) // WCAG AA on 3G/4G light chips

    val gen3gDark = Color(0xFF34D399)
    val gen4gDark = Color(0xFF38BDF8)
    val gen5gDark = Color(0xFFA78BFA)

    // Fixed band colors (Section 8)
    val bandB28 = Color(0xFF7C3AED)
    val bandN28 = Color(0xFF7C3AED)
    val bandB20 = Color(0xFF2563EB)
    val bandB8 = Color(0xFF3B82F6)
    val bandB3 = Color(0xFF16A34A)
    val bandB1 = Color(0xFF0891B2)
    val bandN1 = Color(0xFF0891B2)
    val bandB7 = Color(0xFFD97706)
    val bandN78 = Color(0xFFDC2626)
    val bandN258 = Color(0xFFE11D48)
    val band3g2100 = Color(0xFF059669)
    val band3g900 = Color(0xFF10B981)
    val band2g900 = Color(0xFF78716C)
    val band2g1800 = Color(0xFFA8A29E)
    val bandUnknown = Color(0xFF64748B)

    // Operator colors (Section 8 — dot next to name, never colored text)
    val opMovistar = Color(0xFF019DF4)
    val opVodafone = Color(0xFFEE3023)
    val opOrange = Color(0xFFFF6600)
    val opMasMovil = Color(0xFFFFCC00)
    val opDigi = Color(0xFF0030FF)
    val opOtros = Color(0xFF161616)
    val opComunidad = Color(0xFF9333EA)

    // Logo dark-mode blue (Section 13 — logo only, never accent)
    val logoBlueDark = Color(0xFF2563EB)
}

internal object ScSpacing {
    val s1 = 4.dp
    val s2 = 8.dp
    val s3 = 12.dp
    val s4 = 16.dp
    val s5 = 20.dp
    val s6 = 24.dp

    // Semantic aliases (multiples of 4)
    val xs = s1   // 4dp
    val sm = s2   // 8dp
    val md = s3   // 12dp
    val lg = s4   // 16dp
    val xl = s5   // 20dp
    val xxl = s6  // 24dp
}

internal object ScRadius {
    val chip = 6.dp
    val small = 8.dp
    val card = 12.dp
    val dialog = 16.dp
    val full = 9999.dp

    val shapeChip = RoundedCornerShape(chip)
    val shapeSmall = RoundedCornerShape(small)
    val shapeCard = RoundedCornerShape(card)
    val shapeDialog = RoundedCornerShape(dialog)
    val shapeFull = RoundedCornerShape(full)
}

internal object ScLayout {
    val touchTarget = 44.dp
    val contentMaxWidth = 672.dp
    val bottomBarHeight = 68.dp
    val sideRailWidth = 72.dp
    val sideRailBreakpoint = 640.dp
    val sidePanelWidth = 384.dp
    val headerMinHeight = 48.dp
}

internal object ScDurations {
    const val FAST = 150
    const val NORMAL = 200
    const val MODAL = 250
}

/**
 * SignalCrow CE typography scale (DESIGN.md Section 3).
 *
 * Minimum size is 12sp everywhere in UI (no 10/11/13 intermediate sizes).
 * Sentence case only — no ALL-CAPS styles.
 */
internal class ScTypography(
    val textStrong: Color,
    val text: Color,
    val textSecondary: Color,
    val textMuted: Color,
) {
    val pill = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 16.sp,
        color = text,
    )

    val labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 16.sp,
        color = textSecondary,
    )

    val chartTick = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 12.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 16.sp,
        color = textMuted,
        fontFeatureSettings = "tnum",
    )

    val bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 20.sp,
        color = textSecondary,
    )

    val control = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 18.sp,
        color = text,
    )

    val groupTitle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 20.sp,
        color = textStrong,
    )

    val body = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 16.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 24.sp,
        color = text,
    )

    val rowLabel = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 22.sp,
        color = textStrong,
    )

    val screenTitle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 24.sp,
        color = textStrong,
    )

    val figure = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 32.sp,
        color = textStrong,
        fontFeatureSettings = "tnum",
    )

    val figureSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 22.sp,
        color = textStrong,
        fontFeatureSettings = "tnum",
    )

    /** Monospace — ONLY for radio identifiers: CI, PCI, eNB, EARFCN, station codes. */
    val mono = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        lineHeight = 16.sp,
        color = textStrong,
        fontFeatureSettings = "tnum",
    )

    val monoMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 20.sp,
        color = textStrong,
        fontFeatureSettings = "tnum",
    )
}
