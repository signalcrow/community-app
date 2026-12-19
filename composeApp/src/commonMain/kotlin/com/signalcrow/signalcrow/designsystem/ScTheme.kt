package com.signalcrow.signalcrow.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

internal enum class ScBrightness { Light, Dark }

internal enum class ScAppearanceMode(val id: String, val label: String) {
    System("system", "Sistema"),
    Light("light", "Siempre claro"),
    Dark("dark", "Siempre oscuro");

    companion object {
        fun byId(id: String?): ScAppearanceMode =
            entries.firstOrNull { it.id == id } ?: System
    }
}

internal enum class ScThemePreset(
    val id: String,
    val displayName: String,
    val brightness: ScBrightness,
    val description: String,
) {
    Light("light", "Claro", ScBrightness.Light, "Tarjetas blancas sobre gris"),
    Soft("soft", "Claro suave", ScBrightness.Light, "Grises suaves con menos brillo"),
    Amoled("amoled", "AMOLED", ScBrightness.Dark, "Negro puro"),
    Slate("slate", "Oscuro", ScBrightness.Dark, "Gris azulado"),
    SignalCrow("signalcrow", "SignalCrow", ScBrightness.Dark, "Azul marino"),
    Forest("forest", "Bosque", ScBrightness.Dark, "Verde profundo con acento verde"),
    Violet("violet", "Violeta", ScBrightness.Dark, "Violeta con acento violeta");

    val isDark: Boolean
        get() = brightness == ScBrightness.Dark

    companion object {
        val lightPresets: List<ScThemePreset> = listOf(Light, Soft)
        val darkPresets: List<ScThemePreset> = listOf(Amoled, Slate, SignalCrow, Forest, Violet)

        fun byId(id: String?, fallback: ScThemePreset): ScThemePreset =
            entries.firstOrNull { it.id == id } ?: fallback
    }
}

@Immutable
internal data class ScThemePreferences(
    val appearanceMode: ScAppearanceMode = ScAppearanceMode.System,
    val lightPreset: ScThemePreset = ScThemePreset.Light,
    val darkPreset: ScThemePreset = ScThemePreset.Amoled,
) {
    fun resolvePreset(systemIsDark: Boolean): ScThemePreset = when (appearanceMode) {
        ScAppearanceMode.System -> if (systemIsDark) darkPreset else lightPreset
        ScAppearanceMode.Light -> lightPreset
        ScAppearanceMode.Dark -> darkPreset
    }
}

@Immutable
internal data class ScThemeController(
    val preferences: ScThemePreferences,
    val activePreset: ScThemePreset,
    val onUpdate: (ScThemePreferences) -> Unit,
)

@Immutable
internal data class ScThemeData(
    val preset: ScThemePreset,
    val brightness: ScBrightness,
    // Surfaces & borders (DESIGN.md YAML tokens)
    val page: Color,
    val surface: Color,
    val header: Color,
    val well: Color,
    val track: Color,
    val border: Color,
    val borderInput: Color,
    // Text & icons
    val textStrong: Color,
    val text: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val iconFaint: Color,
    // Accent
    val accent: Color,
    val accentPressed: Color,
    val accentText: Color,
    val onAccent: Color,
    // Controls & semantic states
    val switchOn: Color,
    val info: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
) {
    val isDark: Boolean
        get() = brightness == ScBrightness.Dark

    val grayButtonBg: Color
        get() = if (isDark) ScColors.grayButtonDark else ScColors.grayButtonLight

    val grayButtonPressedBg: Color
        get() = if (isDark) ScColors.grayButtonDarkPressed else ScColors.grayButtonLightPressed

    val disabledBg: Color
        get() = track

    val disabledText: Color
        get() = textMuted

    val inputBackground: Color
        get() = if (isDark) well else surface

    val tabRailBackground: Color
        get() = if (isDark) page else track

    val barrierColor: Color
        get() = Color(0x80000000) // 50% black (Section 7)

    val cardShadowColor: Color
        get() = Color(0x0D000000) // 5% black (Section 5)

    val typography: ScTypography = ScTypography(
        textStrong = textStrong,
        text = text,
        textSecondary = textSecondary,
        textMuted = textMuted,
    )

    companion object {
        fun fromPreset(preset: ScThemePreset): ScThemeData = when (preset) {
            ScThemePreset.Light -> light()
            ScThemePreset.Soft -> soft()
            ScThemePreset.Amoled -> amoled()
            ScThemePreset.Slate -> slate()
            ScThemePreset.SignalCrow -> signalcrow()
            ScThemePreset.Forest -> forest()
            ScThemePreset.Violet -> violet()
        }

        fun light(): ScThemeData = ScThemeData(
            preset = ScThemePreset.Light,
            brightness = ScBrightness.Light,
            page = Color(0xFFEAEEF4),
            surface = Color(0xFFFFFFFF),
            header = Color(0xFFF8FAFC),
            well = Color(0xFFF1F5F9),
            track = Color(0xFFE2E8F0),
            border = Color(0xFFE2E8F0),
            borderInput = Color(0xFFCBD5E1),
            textStrong = Color(0xFF1E293B),
            text = Color(0xFF334155),
            textSecondary = Color(0xFF475569),
            textMuted = Color(0xFF64748B),
            iconFaint = Color(0xFF94A3B8),
            accent = Color(0xFF3700FF),
            accentPressed = Color(0xFF2600B3),
            accentText = Color(0xFF3700FF),
            onAccent = Color(0xFFFFFFFF),
            switchOn = Color(0xFF059669),
            info = Color(0xFF2600B3),
            success = Color(0xFF047857),
            warning = Color(0xFFB45309),
            error = Color(0xFFB91C1C),
        )

        fun soft(): ScThemeData = ScThemeData(
            preset = ScThemePreset.Soft,
            brightness = ScBrightness.Light,
            page = Color(0xFFDCE1E8),
            surface = Color(0xFFECEFF3),
            header = Color(0xFFECEFF3),
            well = Color(0xFFE1E5EA),
            track = Color(0xFFD3D8E0),
            border = Color(0xFFD3D8E0),
            borderInput = Color(0xFFBCC4CF),
            textStrong = Color(0xFF1E293B),
            text = Color(0xFF334155),
            textSecondary = Color(0xFF475569),
            textMuted = Color(0xFF566377),
            iconFaint = Color(0xFF94A3B8),
            accent = Color(0xFF3700FF),
            accentPressed = Color(0xFF2600B3),
            accentText = Color(0xFF3700FF),
            onAccent = Color(0xFFFFFFFF),
            switchOn = Color(0xFF059669),
            info = Color(0xFF2600B3),
            success = Color(0xFF065F46),
            warning = Color(0xFF92400E),
            error = Color(0xFFB91C1C),
        )

        fun amoled(): ScThemeData = ScThemeData(
            preset = ScThemePreset.Amoled,
            brightness = ScBrightness.Dark,
            page = Color(0xFF000000),
            surface = Color(0xFF141414),
            header = Color(0xFF141414),
            well = Color(0xFF000000),
            track = Color(0xFF2E2E2E),
            border = Color(0xFF2E2E2E),
            borderInput = Color(0xFF4D4D4D),
            textStrong = Color(0xFFFFFFFF),
            text = Color(0xFFDEDEDE),
            textSecondary = Color(0xFFC4C4C4),
            textMuted = Color(0xFF9A9A9A),
            iconFaint = Color(0xFF6E6E6E),
            accent = Color(0xFF3700FF),
            accentPressed = Color(0xFF2600B3),
            accentText = Color(0xFF6086FF),
            onAccent = Color(0xFFFFFFFF),
            switchOn = Color(0xFF10B981),
            info = Color(0xFF94B3FF),
            success = Color(0xFF34D399),
            warning = Color(0xFFFBBF24),
            error = Color(0xFFF87171),
        )

        fun slate(): ScThemeData = ScThemeData(
            preset = ScThemePreset.Slate,
            brightness = ScBrightness.Dark,
            page = Color(0xFF0F172A),
            surface = Color(0xFF1E293B),
            header = Color(0xFF1E293B),
            well = Color(0xFF141C2F),
            track = Color(0xFF334155),
            border = Color(0xFF334155),
            borderInput = Color(0xFF475569),
            textStrong = Color(0xFFFFFFFF),
            text = Color(0xFFE2E8F0),
            textSecondary = Color(0xFFCBD5E1),
            textMuted = Color(0xFF94A3B8),
            iconFaint = Color(0xFF64748B),
            accent = Color(0xFF3700FF),
            accentPressed = Color(0xFF2600B3),
            accentText = Color(0xFF7A9DFF),
            onAccent = Color(0xFFFFFFFF),
            switchOn = Color(0xFF10B981),
            info = Color(0xFF94B3FF),
            success = Color(0xFF34D399),
            warning = Color(0xFFFBBF24),
            error = Color(0xFFF87171),
        )

        fun signalcrow(): ScThemeData = ScThemeData(
            preset = ScThemePreset.SignalCrow,
            brightness = ScBrightness.Dark,
            page = Color(0xFF121F42),
            surface = Color(0xFF1C2E58),
            header = Color(0xFF1C2E58),
            well = Color(0xFF152449),
            track = Color(0xFF2C4170),
            border = Color(0xFF2C4170),
            borderInput = Color(0xFF415889),
            textStrong = Color(0xFFFFFFFF),
            text = Color(0xFFD4E0F8),
            textSecondary = Color(0xFFB0C4EC),
            textMuted = Color(0xFF8099CF),
            iconFaint = Color(0xFF5A72A6),
            accent = Color(0xFF3700FF),
            accentPressed = Color(0xFF2600B3),
            accentText = Color(0xFF7A9DFF),
            onAccent = Color(0xFFFFFFFF),
            switchOn = Color(0xFF10B981),
            info = Color(0xFF94B3FF),
            success = Color(0xFF34D399),
            warning = Color(0xFFFBBF24),
            error = Color(0xFFF87171),
        )

        fun forest(): ScThemeData = ScThemeData(
            preset = ScThemePreset.Forest,
            brightness = ScBrightness.Dark,
            page = Color(0xFF12271F),
            surface = Color(0xFF1C382C),
            header = Color(0xFF1C382C),
            well = Color(0xFF152C23),
            track = Color(0xFF2A4D3C),
            border = Color(0xFF2A4D3C),
            borderInput = Color(0xFF3B6650),
            textStrong = Color(0xFFFFFFFF),
            text = Color(0xFFC9E6D6),
            textSecondary = Color(0xFF9FCEB5),
            textMuted = Color(0xFF6FA88A),
            iconFaint = Color(0xFF4F8268),
            accent = Color(0xFF0A7341),
            accentPressed = Color(0xFF085E35),
            accentText = Color(0xFF34CF7E),
            onAccent = Color(0xFFFFFFFF),
            switchOn = Color(0xFF10B981),
            info = Color(0xFF6EE3A3),
            success = Color(0xFF34D399),
            warning = Color(0xFFFBBF24),
            error = Color(0xFFF87171),
        )

        fun violet(): ScThemeData = ScThemeData(
            preset = ScThemePreset.Violet,
            brightness = ScBrightness.Dark,
            page = Color(0xFF20183E),
            surface = Color(0xFF2F2456),
            header = Color(0xFF2F2456),
            well = Color(0xFF251C45),
            track = Color(0xFF433470),
            border = Color(0xFF433470),
            borderInput = Color(0xFF5A488C),
            textStrong = Color(0xFFFFFFFF),
            text = Color(0xFFDDD5F8),
            textSecondary = Color(0xFFC0B1EE),
            textMuted = Color(0xFF9F8BD8),
            iconFaint = Color(0xFF7561AD),
            accent = Color(0xFF7432E8),
            accentPressed = Color(0xFF5F22C4),
            accentText = Color(0xFFA17EFF),
            onAccent = Color(0xFFFFFFFF),
            switchOn = Color(0xFF10B981),
            info = Color(0xFFC1ADFF),
            success = Color(0xFF34D399),
            warning = Color(0xFFFBBF24),
            error = Color(0xFFF87171),
        )
    }
}

internal val LocalScTheme = staticCompositionLocalOf { ScThemeData.light() }

internal val LocalScThemeController = staticCompositionLocalOf {
    ScThemeController(
        preferences = ScThemePreferences(),
        activePreset = ScThemePreset.Light,
        onUpdate = {},
    )
}

@Composable
internal fun ScTheme(
    data: ScThemeData,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalScTheme provides data) {
        content()
    }
}
