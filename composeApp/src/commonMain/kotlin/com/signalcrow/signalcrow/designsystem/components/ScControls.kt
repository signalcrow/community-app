package com.signalcrow.signalcrow.designsystem.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.signalcrow.signalcrow.designsystem.LocalScTheme
import com.signalcrow.signalcrow.designsystem.ScColors
import com.signalcrow.signalcrow.designsystem.ScDurations
import com.signalcrow.signalcrow.designsystem.ScIcon
import com.signalcrow.signalcrow.designsystem.ScIconType
import com.signalcrow.signalcrow.designsystem.ScLayout
import com.signalcrow.signalcrow.designsystem.ScRadius
import com.signalcrow.signalcrow.designsystem.ScSpacing

/**
 * Titled group wrapper (DESIGN.md Section 4 & 7):
 * Short `groupTitle` (15sp semibold) above a card or content block.
 */
@Composable
internal fun ScSectionGroup(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val theme = LocalScTheme.current
    Column(modifier = modifier.fillMaxWidth()) {
        BasicText(
            text = title,
            style = theme.typography.groupTitle,
            modifier = Modifier.padding(horizontal = ScSpacing.xs),
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(ScSpacing.xs))
            BasicText(
                text = subtitle,
                style = theme.typography.bodySmall.copy(color = theme.textSecondary),
                modifier = Modifier.padding(horizontal = ScSpacing.xs),
            )
        }
        Spacer(Modifier.height(ScSpacing.sm))
        content()
    }
}

/**
 * Menu row (DESIGN.md Section 7 "Fila de menú"):
 * - 18dp icon inside a 36dp `well` box with 8dp radius
 * - `rowLabel` (16sp semibold) name
 * - Optional description only when needed
 * - Optional current value in `textMuted` (wraps rather than clipping)
 * - Optional chevron arrow (`iconFaint`) when interactive
 * - Padding 20dp horizontal, 16dp vertical
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ScMenuRow(
    icon: ScIconType,
    label: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    value: String? = null,
    showChevron: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val theme = LocalScTheme.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = ScLayout.touchTarget)
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(horizontal = ScSpacing.xl, vertical = ScSpacing.lg),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(36.dp)
                .clip(ScRadius.shapeSmall)
                .background(theme.well),
        ) {
            ScIcon(
                icon = icon,
                color = theme.textSecondary,
                size = 18.dp,
            )
        }
        Spacer(Modifier.width(ScSpacing.md))
        Column(modifier = Modifier.weight(1f)) {
            FlowRow(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                BasicText(
                    text = label,
                    style = theme.typography.rowLabel,
                )
                if (!value.isNullOrBlank()) {
                    BasicText(
                        text = value,
                        style = theme.typography.bodySmall.copy(color = theme.textMuted),
                    )
                }
            }
            if (!description.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                BasicText(
                    text = description,
                    style = theme.typography.bodySmall.copy(color = theme.textSecondary),
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(ScSpacing.md))
            trailing()
        } else if (showChevron && onClick != null) {
            Spacer(Modifier.width(ScSpacing.sm))
            ScIcon(
                icon = ScIconType.ChevronRight,
                color = theme.iconFaint,
                size = 18.dp,
            )
        }
    }
}

/**
 * Segmented tabs (DESIGN.md Section 7 "Pestañas"):
 * - 2 to 4 options in a `track` rail (`page` in dark themes) with 12dp radius.
 * - Active option on `surface` with `accentText`; inactive in `textSecondary`.
 */
@Composable
internal fun <T> ScSegmentedTabs(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalScTheme.current
    val haptic = LocalHapticFeedback.current

    Row(
        horizontalArrangement = Arrangement.spacedBy(ScSpacing.xs),
        modifier = modifier
            .fillMaxWidth()
            .clip(ScRadius.shapeCard)
            .background(theme.tabRailBackground)
            .padding(ScSpacing.xs),
    ) {
        for ((value, label) in options) {
            val isSelected = value == selected
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 36.dp)
                    .semantics { this.selected = isSelected }
                    .then(
                        if (isSelected && !theme.isDark) {
                            Modifier.shadow(
                                elevation = 1.dp,
                                shape = ScRadius.shapeSmall,
                                ambientColor = theme.cardShadowColor,
                                spotColor = theme.cardShadowColor,
                            )
                        } else {
                            Modifier
                        }
                    )
                    .clip(ScRadius.shapeSmall)
                    .background(if (isSelected) theme.surface else Color.Transparent)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Tab,
                    ) {
                        if (!isSelected) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(value)
                        }
                    }
                    .padding(horizontal = ScSpacing.sm, vertical = ScSpacing.sm),
            ) {
                BasicText(
                    text = label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = theme.typography.control.copy(
                        color = if (isSelected) theme.accentText else theme.textSecondary,
                    ),
                )
            }
        }
    }
}

/**
 * Switch (DESIGN.md Section 7 "Interruptor"):
 * - 36dp × 20dp track with `switchOn` when active, `track` when off, 44dp touch target.
 */
@Composable
internal fun ScSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val theme = LocalScTheme.current
    val haptic = LocalHapticFeedback.current
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 18.dp else 2.dp,
        animationSpec = tween(ScDurations.FAST),
        label = "scSwitchThumb",
    )
    val trackColor = when {
        !enabled -> theme.disabledBg
        checked -> theme.switchOn
        else -> theme.track
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .defaultMinSize(minWidth = ScLayout.touchTarget, minHeight = ScLayout.touchTarget)
            .semantics {
                toggleableState = if (checked) ToggleableState.On else ToggleableState.Off
            }
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Switch,
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCheckedChange(!checked)
            },
    ) {
        Box(
            modifier = Modifier
                .size(width = 36.dp, height = 20.dp)
                .clip(ScRadius.shapeFull)
                .background(trackColor),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = thumbOffset)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(ScColors.white),
            )
        }
    }
}

/**
 * Text field (DESIGN.md Section 7 "Campo de texto"):
 * - Visible label above (never placeholder-only, sentence case).
 * - Radius 8dp, border `borderInput`, background `surface` in light / `well` in dark.
 * - Focus: `accent` border + subtle accent ring.
 * - 16sp text (`body`) so mobile browsers don't auto-zoom.
 */
@Composable
internal fun ScTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: ScIconType? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    isError: Boolean = false,
    enabled: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
) {
    val theme = LocalScTheme.current
    var isFocused by remember { mutableStateOf(false) }

    val borderColor = when {
        isError -> theme.error
        isFocused -> theme.accent
        else -> theme.borderInput
    }
    val borderWidth = if (isFocused || isError) 2.dp else 1.dp

    Column(modifier = modifier.fillMaxWidth()) {
        BasicText(
            text = label,
            style = theme.typography.control.copy(color = theme.text),
        )
        Spacer(Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = ScLayout.touchTarget)
                .clip(ScRadius.shapeSmall)
                .background(theme.inputBackground)
                .border(
                    width = borderWidth,
                    color = borderColor,
                    shape = ScRadius.shapeSmall,
                )
                .padding(
                    start = ScSpacing.md,
                    end = if (trailing != null) ScSpacing.xs else ScSpacing.md,
                    top = ScSpacing.sm,
                    bottom = ScSpacing.sm,
                ),
        ) {
            if (leadingIcon != null) {
                ScIcon(
                    icon = leadingIcon,
                    color = when {
                        isError -> theme.error
                        isFocused -> theme.accentText
                        else -> theme.textMuted
                    },
                    size = 18.dp,
                )
                Spacer(Modifier.width(ScSpacing.sm))
            }
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    BasicText(
                        text = placeholder,
                        style = theme.typography.body.copy(color = theme.textMuted),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    enabled = enabled,
                    singleLine = true,
                    visualTransformation = visualTransformation,
                    keyboardOptions = keyboardOptions,
                    keyboardActions = keyboardActions,
                    textStyle = theme.typography.body.copy(color = theme.textStrong),
                    cursorBrush = SolidColor(theme.accentText),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isFocused = it.isFocused },
                )
            }
            if (trailing != null) {
                Spacer(Modifier.width(ScSpacing.xs))
                trailing()
            }
        }
    }
}
