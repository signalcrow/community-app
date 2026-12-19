package com.signalcrow.signalcrow.designsystem.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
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
import com.signalcrow.signalcrow.designsystem.ScDurations
import com.signalcrow.signalcrow.designsystem.ScIcon
import com.signalcrow.signalcrow.designsystem.ScIconType
import com.signalcrow.signalcrow.designsystem.ScLayout
import com.signalcrow.signalcrow.designsystem.ScRadius
import com.signalcrow.signalcrow.designsystem.ScThemeData

/**
 * Button variants defined in DESIGN.md Section 7:
 * - Primary: accent fill, white text (at most one per view)
 * - Secondary: surface fill, text color, subtle shadow
 * - Gray: translucent gray fill (#64748b 15% light / white 10% dark) — Cancel, Back, Later
 * - Destructive: #dc2626 fill, white text — Delete
 */
internal enum class ScButtonVariant {
    Primary,
    Secondary,
    Gray,
    Destructive,
}

/**
 * Heights per DESIGN.md Section 7:
 * - Sm: 32dp visual height inside cards (touch target expanded to 44dp)
 * - Md: 40dp normal height (touch target expanded to 44dp)
 * - Lg: 48dp full-width action
 */
internal enum class ScButtonSize { Sm, Md, Lg }

internal enum class ScIconButtonVariant {
    Ghost,
    Surface,
    Gray,
    Primary,
    Destructive,
}

private data class ButtonMetrics(
    val visualHeight: Dp,
    val horizontalPadding: Dp,
    val fontSize: TextUnit,
    val iconSize: Dp,
    val iconGap: Dp,
) {
    companion object {
        fun forSize(size: ScButtonSize): ButtonMetrics = when (size) {
            ScButtonSize.Sm -> ButtonMetrics(32.dp, 12.dp, 14.sp, 18.dp, 6.dp)
            ScButtonSize.Md -> ButtonMetrics(40.dp, 16.dp, 14.sp, 18.dp, 8.dp)
            ScButtonSize.Lg -> ButtonMetrics(48.dp, 20.dp, 16.sp, 18.dp, 8.dp)
        }
    }
}

private data class ButtonPalette(
    val background: Color,
    val foreground: Color,
    val hasShadow: Boolean = false,
) {
    companion object {
        fun resolve(
            theme: ScThemeData,
            variant: ScButtonVariant,
            isPressed: Boolean,
            isEnabled: Boolean,
        ): ButtonPalette {
            if (!isEnabled) {
                // Disabled: gray fill and gray text (never pale accent, per Section 7)
                return ButtonPalette(
                    background = theme.disabledBg,
                    foreground = theme.disabledText,
                    hasShadow = false,
                )
            }
            return when (variant) {
                ScButtonVariant.Primary -> ButtonPalette(
                    background = if (isPressed) theme.accentPressed else theme.accent,
                    foreground = theme.onAccent,
                )
                ScButtonVariant.Secondary -> ButtonPalette(
                    background = if (isPressed) theme.well else theme.surface,
                    foreground = theme.text,
                    hasShadow = !theme.isDark,
                )
                ScButtonVariant.Gray -> ButtonPalette(
                    background = if (isPressed) theme.grayButtonPressedBg else theme.grayButtonBg,
                    foreground = theme.text,
                )
                ScButtonVariant.Destructive -> ButtonPalette(
                    background = if (isPressed) ScColors.destructivePressed else ScColors.destructive,
                    foreground = ScColors.white,
                )
            }
        }
    }
}

@Composable
internal fun ScButton(
    label: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    variant: ScButtonVariant = ScButtonVariant.Primary,
    size: ScButtonSize = ScButtonSize.Md,
    leadingIcon: ScIconType? = null,
    trailingIcon: ScIconType? = null,
    isLoading: Boolean = false,
    expand: Boolean = false,
    enableHaptics: Boolean = true,
) {
    val theme = LocalScTheme.current
    val haptic = LocalHapticFeedback.current
    val metrics = remember(size) { ButtonMetrics.forSize(size) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isEnabled = onClick != null
    val isInteractive = isEnabled && !isLoading

    val palette = ButtonPalette.resolve(
        theme = theme,
        variant = variant,
        isPressed = isPressed && isInteractive,
        isEnabled = isEnabled || isLoading,
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed && isInteractive) 0.98f else 1f,
        animationSpec = tween(ScDurations.FAST),
        label = "scButtonScale",
    )

    val shape = ScRadius.shapeCard

    // Outer box guarantees 44dp minimum touch target even for 32dp/40dp visual buttons.
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .then(if (expand) Modifier.fillMaxWidth() else Modifier)
            .defaultMinSize(minWidth = ScLayout.touchTarget, minHeight = ScLayout.touchTarget)
            .clickable(
                enabled = isInteractive,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = {
                    if (enableHaptics) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onClick?.invoke()
                },
            ),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .then(if (expand) Modifier.fillMaxWidth() else Modifier)
                .scale(scale)
                .height(metrics.visualHeight)
                .then(
                    if (palette.hasShadow) {
                        Modifier.shadow(
                            elevation = 1.dp,
                            shape = shape,
                            ambientColor = theme.cardShadowColor,
                            spotColor = theme.cardShadowColor,
                        )
                    } else {
                        Modifier
                    }
                )
                .clip(shape)
                .background(palette.background)
                .padding(horizontal = metrics.horizontalPadding),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.alpha(if (isLoading) 0f else 1f),
            ) {
                if (leadingIcon != null) {
                    ScIcon(icon = leadingIcon, color = palette.foreground, size = metrics.iconSize)
                    Spacer(Modifier.width(metrics.iconGap))
                }
                BasicText(
                    text = label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = theme.typography.control.copy(
                        fontSize = metrics.fontSize,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.foreground,
                    ),
                )
                if (trailingIcon != null) {
                    Spacer(Modifier.width(metrics.iconGap))
                    ScIcon(icon = trailingIcon, color = palette.foreground, size = metrics.iconSize)
                }
            }

            if (isLoading) {
                ScSpinner(
                    size = metrics.iconSize,
                    color = palette.foreground,
                    strokeWidth = 2.dp,
                )
            }
        }
    }
}

@Composable
internal fun ScIconButton(
    icon: ScIconType,
    onClick: (() -> Unit)?,
    semanticLabel: String,
    modifier: Modifier = Modifier,
    variant: ScIconButtonVariant = ScIconButtonVariant.Surface,
    size: Dp = ScLayout.touchTarget,
    iconSize: Dp = 20.dp,
    circular: Boolean = false,
    iconTint: Color? = null,
    enableHaptics: Boolean = true,
) {
    val theme = LocalScTheme.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isEnabled = onClick != null

    val (bg, defaultFg, hasShadow) = if (!isEnabled) {
        Triple(theme.disabledBg, theme.disabledText, false)
    } else {
        when (variant) {
            ScIconButtonVariant.Ghost -> Triple(
                if (isPressed) theme.grayButtonBg else Color.Transparent,
                theme.textSecondary,
                false,
            )
            ScIconButtonVariant.Surface -> Triple(
                if (isPressed) theme.well else theme.surface,
                theme.text,
                !theme.isDark,
            )
            ScIconButtonVariant.Gray -> Triple(
                if (isPressed) theme.grayButtonPressedBg else theme.grayButtonBg,
                theme.text,
                false,
            )
            ScIconButtonVariant.Primary -> Triple(
                if (isPressed) theme.accentPressed else theme.accent,
                theme.onAccent,
                false,
            )
            ScIconButtonVariant.Destructive -> Triple(
                if (isPressed) ScColors.destructivePressed else ScColors.destructive,
                ScColors.white,
                false,
            )
        }
    }

    val fg = iconTint ?: defaultFg
    val scale by animateFloatAsState(
        targetValue = if (isPressed && isEnabled) 0.98f else 1f,
        animationSpec = tween(ScDurations.FAST),
        label = "scIconBtnScale",
    )

    val shape = if (circular) CircleShape else ScRadius.shapeCard

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .semantics { contentDescription = semanticLabel }
            .defaultMinSize(minWidth = ScLayout.touchTarget, minHeight = ScLayout.touchTarget)
            .clickable(
                enabled = isEnabled,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = {
                    if (enableHaptics) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onClick?.invoke()
                },
            ),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .scale(scale)
                .size(size)
                .then(
                    if (hasShadow) {
                        Modifier.shadow(
                            elevation = 2.dp,
                            shape = shape,
                            ambientColor = theme.cardShadowColor,
                            spotColor = theme.cardShadowColor,
                        )
                    } else {
                        Modifier
                    }
                )
                .clip(shape)
                .background(bg),
        ) {
            ScIcon(icon = icon, color = fg, size = iconSize)
        }
    }
}

@Composable
internal fun ScSpinner(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
    strokeWidth: Dp = 2.dp,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "scSpinner")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "scSpinnerAngle",
    )

    Canvas(modifier = modifier.size(size)) {
        val sw = strokeWidth.toPx()
        val inset = sw / 2f
        val arcSize = Size(this.size.width - sw, this.size.height - sw)
        drawArc(
            color = color.copy(alpha = 0.22f),
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = sw),
        )
        drawArc(
            color = color,
            startAngle = angle - 90f,
            sweepAngle = 240f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = sw, cap = StrokeCap.Round),
        )
    }
}
