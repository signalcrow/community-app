package com.signalcrow.signalcrow.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.signalcrow.signalcrow.designsystem.LocalScTheme
import com.signalcrow.signalcrow.designsystem.ScDurations
import com.signalcrow.signalcrow.designsystem.ScIcon
import com.signalcrow.signalcrow.designsystem.ScIconType
import com.signalcrow.signalcrow.designsystem.ScLayout
import com.signalcrow.signalcrow.designsystem.ScRadius
import com.signalcrow.signalcrow.designsystem.ScSpacing

internal data class ScNavItem(
    val icon: ScIconType,
    val label: String,
    val hasBadge: Boolean = false,
)

/**
 * Bottom navigation bar (DESIGN.md Section 4 & 7 "Barra inferior"):
 * - Height 68dp (+ system nav bar insets), `surface` background, top `border`.
 * - Icon 22dp, label 12sp (`labelSmall`).
 * - Active tab uses `accentText`, 2.5 stroke (`strokeWidthFactor = 1.25f`), and a small dot underneath.
 * - Red dot indicates unread notification.
 */
@Composable
internal fun ScBottomBar(
    items: List<ScNavItem>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalScTheme.current
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(theme.surface),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(theme.border),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(ScLayout.bottomBarHeight)
                .padding(horizontal = ScSpacing.xs),
        ) {
            items.forEachIndexed { index, item ->
                ScNavTile(
                    item = item,
                    isSelected = index == selectedIndex,
                    onClick = {
                        if (index != selectedIndex) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelected(index)
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/**
 * Side navigation rail (DESIGN.md Section 4):
 * - Width 72dp, replaces bottom bar from 640dp viewport width.
 */
@Composable
internal fun ScSideRail(
    items: List<ScNavItem>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalScTheme.current
    val haptic = LocalHapticFeedback.current

    Row(
        modifier = modifier
            .fillMaxHeight()
            .width(ScLayout.sideRailWidth)
            .background(theme.surface),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(ScSpacing.sm),
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(vertical = ScSpacing.lg, horizontal = ScSpacing.xs),
        ) {
            items.forEachIndexed { index, item ->
                ScNavTile(
                    item = item,
                    isSelected = index == selectedIndex,
                    onClick = {
                        if (index != selectedIndex) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelected(index)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(1.dp)
                .background(theme.border),
        )
    }
}

@Composable
private fun ScNavTile(
    item: ScNavItem,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalScTheme.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = tween(ScDurations.FAST),
        label = "navTileScale",
    )
    val fgColor = if (isSelected) theme.accentText else theme.textMuted

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .semantics { selected = isSelected }
            .defaultMinSize(minWidth = ScLayout.touchTarget, minHeight = ScLayout.touchTarget)
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(vertical = ScSpacing.xs),
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            ScIcon(
                icon = item.icon,
                color = fgColor,
                size = 22.dp,
                strokeWidthFactor = if (isSelected) 1.25f else 1f,
            )
            if (item.hasBadge) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(theme.error),
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        BasicText(
            text = item.label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = theme.typography.labelSmall.copy(color = fgColor),
        )
        Spacer(Modifier.height(3.dp))
        Box(
            modifier = Modifier
                .size(4.dp)
                .alpha(if (isSelected) 1f else 0f)
                .clip(CircleShape)
                .background(theme.accentText),
        )
    }
}

/**
 * Screen header (DESIGN.md Section 7 "Cabecera de pantalla"):
 * - Background `header`.
 * - Left to right: optional back button, optional 20dp icon in a 40dp `well` circle,
 *   title (`screenTitle`, 18sp bold) + optional subtitle (`bodySmall`, `textMuted`), and trailing actions.
 * - Reserves minimum height (48dp + vertical padding) from the start so it never jumps.
 */
@Composable
internal fun ScTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leadingIcon: ScIconType? = null,
    onBack: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val theme = LocalScTheme.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(theme.header)
            .statusBarsPadding(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ScSpacing.lg, vertical = ScSpacing.md)
                .defaultMinSize(minHeight = ScLayout.headerMinHeight),
        ) {
            if (onBack != null) {
                ScIconButton(
                    icon = ScIconType.ChevronLeft,
                    variant = ScIconButtonVariant.Ghost,
                    semanticLabel = "Volver",
                    onClick = onBack,
                )
                Spacer(Modifier.width(ScSpacing.xs))
            }
            if (leading != null) {
                leading()
                Spacer(Modifier.width(ScSpacing.md))
            } else if (leadingIcon != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(theme.well),
                ) {
                    ScIcon(
                        icon = leadingIcon,
                        color = theme.textSecondary,
                        size = 20.dp,
                    )
                }
                Spacer(Modifier.width(ScSpacing.md))
            }
            Column(modifier = Modifier.weight(1f)) {
                BasicText(
                    text = title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = theme.typography.screenTitle,
                )
                if (subtitle != null) {
                    BasicText(
                        text = subtitle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = theme.typography.bodySmall.copy(color = theme.textMuted),
                    )
                }
            }
            if (trailing != null) {
                Spacer(Modifier.width(ScSpacing.sm))
                trailing()
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(theme.border),
        )
    }
}

@Composable
internal fun ScDivider(
    modifier: Modifier = Modifier,
    verticalMargin: Dp = ScSpacing.md,
) {
    val theme = LocalScTheme.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = verticalMargin)
            .height(1.dp)
            .background(theme.border),
    )
}

internal data class ScOptionMenuItem<T>(
    val value: T,
    val label: String,
    val subtitle: String? = null,
    val dotColor: Color? = null,
)

private val MenuEaseOutCubic = CubicBezierEasing(0.33f, 1f, 0.68f, 1f)

/**
 * Option picker dialog (DESIGN.md Section 7):
 * - Sentence-case title (`screenTitle`), radio circle filled with `accent` when selected.
 */
@Composable
internal fun <T> ScOptionMenuDialog(
    title: String,
    items: List<ScOptionMenuItem<T>>,
    selectedValue: T,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    val theme = LocalScTheme.current
    val haptic = LocalHapticFeedback.current
    val enterProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        enterProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(ScDurations.MODAL, easing = MenuEaseOutCubic),
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(theme.barrierColor.copy(alpha = theme.barrierColor.alpha * enterProgress.value))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                )
                .padding(horizontal = ScSpacing.lg),
        ) {
            val cardScale = 0.96f + 0.04f * enterProgress.value
            Column(
                modifier = Modifier
                    .widthIn(max = 360.dp)
                    .fillMaxWidth()
                    .scale(cardScale)
                    .alpha(enterProgress.value)
                    .shadow(
                        elevation = 12.dp,
                        shape = ScRadius.shapeDialog,
                        ambientColor = Color(0x33000000),
                        spotColor = Color(0x33000000),
                    )
                    .clip(ScRadius.shapeDialog)
                    .background(theme.surface)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .padding(ScSpacing.xxl),
            ) {
                BasicText(
                    text = title,
                    style = theme.typography.screenTitle,
                )
                Spacer(Modifier.height(ScSpacing.md))
                for (item in items) {
                    val isSelected = item.value == selectedValue
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = ScLayout.touchTarget)
                            .semantics { selected = isSelected }
                            .clip(ScRadius.shapeSmall)
                            .clickable(role = Role.RadioButton) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(item.value)
                            }
                            .padding(horizontal = ScSpacing.sm, vertical = ScSpacing.sm),
                    ) {
                        if (item.dotColor != null) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(item.dotColor),
                            )
                            Spacer(Modifier.width(ScSpacing.md))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            BasicText(
                                text = item.label,
                                style = theme.typography.rowLabel.copy(
                                    color = if (isSelected) theme.accentText else theme.textStrong,
                                ),
                            )
                            if (item.subtitle != null) {
                                BasicText(
                                    text = item.subtitle,
                                    style = theme.typography.bodySmall.copy(color = theme.textMuted),
                                )
                            }
                        }
                        Spacer(Modifier.width(ScSpacing.md))
                        // Radio circle (Section 7: circle filled with accent when selected)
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
            }
        }
    }
}
