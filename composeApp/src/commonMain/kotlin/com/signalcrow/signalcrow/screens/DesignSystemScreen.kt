package com.signalcrow.signalcrow.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.signalcrow.signalcrow.designsystem.LocalScTheme
import com.signalcrow.signalcrow.designsystem.LocalScThemeController
import com.signalcrow.signalcrow.designsystem.ScAppearanceMode
import com.signalcrow.signalcrow.designsystem.ScIconType
import com.signalcrow.signalcrow.designsystem.ScLayout
import com.signalcrow.signalcrow.designsystem.ScRadius
import com.signalcrow.signalcrow.designsystem.ScSpacing
import com.signalcrow.signalcrow.designsystem.ScThemeData
import com.signalcrow.signalcrow.designsystem.ScThemePreset
import com.signalcrow.signalcrow.designsystem.components.LocalScToast
import com.signalcrow.signalcrow.designsystem.components.ScAlertBanner
import com.signalcrow.signalcrow.designsystem.components.ScBadge
import com.signalcrow.signalcrow.designsystem.components.ScButton
import com.signalcrow.signalcrow.designsystem.components.ScButtonSize
import com.signalcrow.signalcrow.designsystem.components.ScButtonVariant
import com.signalcrow.signalcrow.designsystem.components.ScCard
import com.signalcrow.signalcrow.designsystem.components.ScDialogConfig
import com.signalcrow.signalcrow.designsystem.components.ScDialogModal
import com.signalcrow.signalcrow.designsystem.components.ScDialogTone
import com.signalcrow.signalcrow.designsystem.components.ScDivider
import com.signalcrow.signalcrow.designsystem.components.ScEmptyState
import com.signalcrow.signalcrow.designsystem.components.ScFeedbackTone
import com.signalcrow.signalcrow.designsystem.components.ScIconButton
import com.signalcrow.signalcrow.designsystem.components.ScIconButtonVariant
import com.signalcrow.signalcrow.designsystem.components.ScMenuRow
import com.signalcrow.signalcrow.designsystem.components.ScSectionGroup
import com.signalcrow.signalcrow.designsystem.components.ScSegmentedTabs
import com.signalcrow.signalcrow.designsystem.components.ScSwitch
import com.signalcrow.signalcrow.designsystem.components.ScTextField
import com.signalcrow.signalcrow.designsystem.components.ScTopBar
import com.signalcrow.signalcrow.model.CellularTechnology
import com.signalcrow.signalcrow.service.webNativeScroll
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Interactive SignalCrow CE Design System & Theme configurator (DESIGN.md).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DesignSystemScreen(
    modifier: Modifier = Modifier,
) {
    val theme = LocalScTheme.current
    val themeController = LocalScThemeController.current
    val toast = LocalScToast.current
    val scope = rememberCoroutineScope()

    var simulatingLoad by remember { mutableStateOf(false) }
    var showDismissibleBanner by remember { mutableStateOf(true) }
    var activeDialog by remember { mutableStateOf<ScDialogConfig?>(null) }
    var demoSwitch by remember { mutableStateOf(true) }
    var demoText by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(theme.page),
    ) {
        ScTopBar(
            title = "Sistema de diseño",
            subtitle = "SignalCrow CE · ${theme.preset.displayName}",
            leadingIcon = ScIconType.Paintbrush,
        )

        val scrollState = rememberScrollState()
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .webNativeScroll(scrollState, isVertical = true)
                .verticalScroll(scrollState)
                .padding(horizontal = ScSpacing.lg, vertical = ScSpacing.lg),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(ScSpacing.xxl),
                modifier = Modifier
                    .widthIn(max = ScLayout.contentMaxWidth)
                    .fillMaxWidth(),
            ) {
                // 1. Theme selector (all 7 DESIGN.md themes + appearance mode)
                ScSectionGroup(
                    title = "Apariencia",
                    subtitle = "Elige un tema claro, un tema oscuro y cuándo se aplica cada uno.",
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(ScSpacing.md)) {
                        ScCard {
                            ScSegmentedTabs(
                                options = ScAppearanceMode.entries.map { it to it.label },
                                selected = themeController.preferences.appearanceMode,
                                onSelect = { mode ->
                                    themeController.onUpdate(
                                        themeController.preferences.copy(appearanceMode = mode),
                                    )
                                },
                            )
                        }

                        ScCard(padding = PaddingValues(vertical = ScSpacing.xs)) {
                            BasicText(
                                text = "Tema claro",
                                style = theme.typography.labelSmall.copy(color = theme.textMuted),
                                modifier = Modifier.padding(horizontal = ScSpacing.xl, vertical = ScSpacing.sm),
                            )
                            ScThemePreset.lightPresets.forEachIndexed { idx, preset ->
                                if (idx > 0) ScDivider(verticalMargin = 0.dp)
                                ThemePresetRow(
                                    preset = preset,
                                    isSelected = themeController.preferences.lightPreset == preset,
                                    onClick = {
                                        themeController.onUpdate(
                                            themeController.preferences.copy(
                                                lightPreset = preset,
                                                appearanceMode = ScAppearanceMode.Light,
                                            ),
                                        )
                                    },
                                )
                            }
                        }

                        ScCard(padding = PaddingValues(vertical = ScSpacing.xs)) {
                            BasicText(
                                text = "Tema oscuro",
                                style = theme.typography.labelSmall.copy(color = theme.textMuted),
                                modifier = Modifier.padding(horizontal = ScSpacing.xl, vertical = ScSpacing.sm),
                            )
                            ScThemePreset.darkPresets.forEachIndexed { idx, preset ->
                                if (idx > 0) ScDivider(verticalMargin = 0.dp)
                                ThemePresetRow(
                                    preset = preset,
                                    isSelected = themeController.preferences.darkPreset == preset,
                                    onClick = {
                                        themeController.onUpdate(
                                            themeController.preferences.copy(
                                                darkPreset = preset,
                                                appearanceMode = ScAppearanceMode.Dark,
                                            ),
                                        )
                                    },
                                )
                            }
                        }
                    }
                }

                // 2. Surface layers
                ScSectionGroup(
                    title = "Capas y colores",
                    subtitle = "Tres superficies neutras (`page`, `surface`, `well`) y acento reservado a la acción principal.",
                ) {
                    ScCard {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(ScSpacing.sm),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            ColorSwatchTile("page", theme.page, Modifier.weight(1f))
                            ColorSwatchTile("surface", theme.surface, Modifier.weight(1f))
                            ColorSwatchTile("well", theme.well, Modifier.weight(1f))
                            ColorSwatchTile("accent", theme.accent, Modifier.weight(1f))
                        }
                    }
                }

                // 3. Buttons
                ScSectionGroup(
                    title = "Botones",
                    subtitle = "Un botón principal por vista; Cancelar y Volver usan la variante gris.",
                ) {
                    ScCard {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(ScSpacing.sm),
                            verticalArrangement = Arrangement.spacedBy(ScSpacing.sm),
                        ) {
                            ScButton(
                                label = "Principal",
                                variant = ScButtonVariant.Primary,
                                leadingIcon = ScIconType.Antenna,
                                onClick = {
                                    toast.show("Acción principal ejecutada.", tone = ScFeedbackTone.Info)
                                },
                            )
                            ScButton(
                                label = "Secundario",
                                variant = ScButtonVariant.Secondary,
                                leadingIcon = ScIconType.Sliders,
                                onClick = {},
                            )
                            ScButton(
                                label = "Cancelar",
                                variant = ScButtonVariant.Gray,
                                onClick = {},
                            )
                            ScButton(
                                label = "Borrar",
                                variant = ScButtonVariant.Destructive,
                                leadingIcon = ScIconType.Trash,
                                onClick = {},
                            )
                        }

                        Spacer(Modifier.height(ScSpacing.md))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(ScSpacing.sm),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            ScButton(
                                label = if (simulatingLoad) "Sincronizando…" else "Probar carga",
                                variant = ScButtonVariant.Secondary,
                                isLoading = simulatingLoad,
                                expand = true,
                                onClick = {
                                    if (!simulatingLoad) {
                                        scope.launch {
                                            simulatingLoad = true
                                            delay(1200)
                                            simulatingLoad = false
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                            )
                            ScButton(
                                label = "Deshabilitado",
                                variant = ScButtonVariant.Primary,
                                expand = true,
                                onClick = null,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        Spacer(Modifier.height(ScSpacing.md))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(ScSpacing.sm),
                            verticalArrangement = Arrangement.spacedBy(ScSpacing.sm),
                        ) {
                            ScIconButton(ScIconType.Scope, onClick = {}, semanticLabel = "Centrar ubicación", variant = ScIconButtonVariant.Primary)
                            ScIconButton(ScIconType.Layers, onClick = {}, semanticLabel = "Capas", variant = ScIconButtonVariant.Surface)
                            ScIconButton(ScIconType.Sliders, onClick = {}, semanticLabel = "Filtros", variant = ScIconButtonVariant.Gray)
                            ScIconButton(ScIconType.Share, onClick = {}, semanticLabel = "Compartir", variant = ScIconButtonVariant.Ghost)
                            ScIconButton(ScIconType.Trash, onClick = {}, semanticLabel = "Borrar", variant = ScIconButtonVariant.Destructive)
                        }
                    }
                }

                // 4. Menu rows, switch, text field
                ScSectionGroup(
                    title = "Controles y filas",
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(ScSpacing.md)) {
                        ScCard(padding = PaddingValues(0.dp)) {
                            ScMenuRow(
                                icon = ScIconType.Signal,
                                label = "Monitor en vivo",
                                description = "Actualiza las lecturas cada 2 segundos",
                                trailing = {
                                    ScSwitch(checked = demoSwitch, onCheckedChange = { demoSwitch = it })
                                },
                            )
                            ScDivider(verticalMargin = 0.dp)
                            ScMenuRow(
                                icon = ScIconType.Layers,
                                label = "Mapa base",
                                value = "OpenFreeMap",
                                showChevron = true,
                                onClick = {
                                    toast.show("Pulsa el botón de capas en el mapa para cambiar el estilo.")
                                },
                            )
                        }

                        ScCard {
                            ScTextField(
                                value = demoText,
                                onValueChange = { demoText = it },
                                label = "Código de estación",
                                placeholder = "Ejemplo: 28079-B4",
                                leadingIcon = ScIconType.Search,
                            )
                        }
                    }
                }

                // 5. Notices & Dialogs
                ScSectionGroup(
                    title = "Avisos y diálogos",
                    subtitle = "El color de estado tiñe icono y texto, nunca el fondo.",
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(ScSpacing.md)) {
                        if (showDismissibleBanner) {
                            ScAlertBanner(
                                tone = ScFeedbackTone.Error,
                                title = "No se pudieron cargar las lecturas",
                                message = "Comprueba la conexión y vuelve a intentarlo.",
                                actionLabel = "Reintentar",
                                onAction = {
                                    toast.show("Conexión restablecida.", tone = ScFeedbackTone.Success)
                                },
                                onDismiss = { showDismissibleBanner = false },
                            )
                        } else {
                            ScButton(
                                label = "Mostrar aviso de error",
                                variant = ScButtonVariant.Gray,
                                size = ScButtonSize.Sm,
                                onClick = { showDismissibleBanner = true },
                            )
                        }

                        ScAlertBanner(
                            tone = ScFeedbackTone.Warning,
                            message = "Sin lecturas registradas en esta zona.",
                        )

                        ScCard {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(ScSpacing.sm),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                ScButton(
                                    label = "Confirmar borrado",
                                    variant = ScButtonVariant.Gray,
                                    expand = true,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        activeDialog = ScDialogConfig(
                                            tone = ScDialogTone.Destructive,
                                            title = "¿Borrar lecturas locales?",
                                            message = "Se borrarán 12.400 lecturas de este dispositivo. Las que ya subiste siguen en tu cuenta.",
                                            primaryLabel = "Borrar lecturas",
                                            secondaryLabel = "Cancelar",
                                            onPrimary = {
                                                activeDialog = null
                                                toast.show("Lecturas locales borradas.", tone = ScFeedbackTone.Success)
                                            },
                                        )
                                    },
                                )
                                ScButton(
                                    label = "Error técnico",
                                    variant = ScButtonVariant.Gray,
                                    expand = true,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        activeDialog = ScDialogConfig(
                                            tone = ScDialogTone.Error,
                                            errorCode = "ERR_API_503",
                                            title = "No se pudo conectar",
                                            message = "El servidor no responde en este momento. Comprueba la conexión y vuelve a intentarlo.",
                                            technicalDetails = "GET /fastapi/map-country · HTTP 503",
                                            primaryLabel = "Reintentar",
                                            secondaryLabel = "Cancelar",
                                        )
                                    },
                                )
                            }
                        }
                    }
                }

                // 6. Radio data visuals (Section 8)
                ScSectionGroup(
                    title = "Datos de radio",
                    subtitle = "Barras en vivo de 20 dp, chips de dos mitades y bandas con color fijo.",
                ) {
                    ScCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            RfOperatorDotLabel(operatorName = "Movistar")
                            RfCellChip(
                                technology = CellularTechnology.LTE,
                                band = "B20",
                                nominalMhz = 800,
                            )
                        }

                        Spacer(Modifier.height(ScSpacing.md))

                        Column(verticalArrangement = Arrangement.spacedBy(ScSpacing.sm)) {
                            RfLiveSignalBar(
                                label = "RSRP",
                                valueText = "−84 dBm",
                                level = liveRsrpLevel(-84),
                                fraction = normalizeLiveRsrp(-84),
                            )
                            RfLiveSignalBar(
                                label = "RSRQ",
                                valueText = "−11 dB",
                                level = liveRsrqLevel(-11),
                                fraction = normalizeLiveRsrq(-11),
                            )
                            RfLiveSignalBar(
                                label = "SNR",
                                valueText = null,
                                level = null,
                                fraction = null,
                            )
                        }

                        Spacer(Modifier.height(ScSpacing.md))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(ScSpacing.xs),
                            verticalArrangement = Arrangement.spacedBy(ScSpacing.xs),
                        ) {
                            for (band in listOf("B28", "B20", "B8", "B3", "B1", "B7", "n78", "n258")) {
                                RfBandChip(band = band)
                            }
                        }

                        Spacer(Modifier.height(ScSpacing.md))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(ScSpacing.lg),
                            verticalArrangement = Arrangement.spacedBy(ScSpacing.xs),
                        ) {
                            for (op in listOf("Movistar", "Vodafone", "Orange", "MásMóvil", "Digi")) {
                                RfOperatorDotLabel(operatorName = op)
                            }
                        }
                    }
                }

                // 7. Empty state
                ScSectionGroup(title = "Estado vacío") {
                    ScCard {
                        ScEmptyState(
                            icon = ScIconType.Antenna,
                            title = "Sin lecturas en esta zona",
                            description = "Muévete por el mapa o activa el monitor de señal para registrar nuevas mediciones.",
                            actionLabel = "Volver al mapa",
                            onAction = {
                                toast.show("Usa la pestaña Mapa para explorar antenas.")
                            },
                        )
                    }
                }

                Spacer(Modifier.height(ScSpacing.lg))
            }
        }
    }

    activeDialog?.let { config ->
        ScDialogModal(
            config = config,
            onDismiss = { activeDialog = null },
        )
    }
}

@Composable
private fun ThemePresetRow(
    preset: ScThemePreset,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val theme = LocalScTheme.current
    val preview = remember(preset) { ScThemeData.fromPreset(preset) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = ScLayout.touchTarget)
            .semantics { selected = isSelected }
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = ScSpacing.xl, vertical = ScSpacing.md),
    ) {
        // Mini 3-dot theme preview (page, surface, accent)
        Row(
            horizontalArrangement = Arrangement.spacedBy(ScSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(ScRadius.shapeSmall)
                .background(preview.page)
                .border(1.dp, theme.border, ScRadius.shapeSmall)
                .padding(horizontal = 6.dp, vertical = 6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(preview.surface),
            )
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(preview.accent),
            )
        }
        Spacer(Modifier.width(ScSpacing.md))
        Column(modifier = Modifier.weight(1f)) {
            BasicText(
                text = preset.displayName,
                style = theme.typography.rowLabel.copy(
                    color = if (isSelected) theme.accentText else theme.textStrong,
                ),
            )
            BasicText(
                text = preset.description,
                style = theme.typography.bodySmall.copy(color = theme.textMuted),
            )
        }
        Spacer(Modifier.width(ScSpacing.md))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .then(
                    if (isSelected) {
                        Modifier.background(theme.accent)
                    } else {
                        Modifier.border(2.dp, theme.borderInput, CircleShape)
                    }
                ),
        ) {
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(theme.onAccent),
                )
            }
        }
    }
}

@Composable
private fun ColorSwatchTile(
    name: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val theme = LocalScTheme.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .clip(ScRadius.shapeSmall)
                .background(color)
                .border(1.dp, theme.border, ScRadius.shapeSmall),
        )
        Spacer(Modifier.height(ScSpacing.xs))
        BasicText(
            text = name,
            style = theme.typography.labelSmall.copy(color = theme.textMuted),
        )
    }
}
