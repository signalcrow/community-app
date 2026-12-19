package com.signalcrow.signalcrow.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.signalcrow.signalcrow.designsystem.LocalScTheme
import com.signalcrow.signalcrow.designsystem.ScDurations
import com.signalcrow.signalcrow.designsystem.ScIcon
import com.signalcrow.signalcrow.designsystem.ScIconType
import com.signalcrow.signalcrow.designsystem.ScRadius
import com.signalcrow.signalcrow.designsystem.ScSpacing
import com.signalcrow.signalcrow.designsystem.ScThemeData

internal enum class ScDialogTone { Error, Warning, Info, Success, Destructive }

internal data class ScDialogConfig(
    val title: String,
    val message: String,
    val tone: ScDialogTone = ScDialogTone.Info,
    val icon: ScIconType? = null,
    val errorCode: String? = null,
    val technicalDetails: String? = null,
    val primaryLabel: String = "Entendido",
    val onPrimary: (() -> Unit)? = null,
    val secondaryLabel: String? = null,
    val onSecondary: (() -> Unit)? = null,
    val barrierDismissible: Boolean = true,
    val stackActions: Boolean = false,
)

private fun resolveDialogIconAndColor(theme: ScThemeData, tone: ScDialogTone): Pair<ScIconType, Color> =
    when (tone) {
        ScDialogTone.Error -> ScIconType.ErrorOctagon to theme.error
        ScDialogTone.Destructive -> ScIconType.Trash to theme.error
        ScDialogTone.Warning -> ScIconType.WarningTriangle to theme.warning
        ScDialogTone.Success -> ScIconType.CheckCircleFill to theme.success
        ScDialogTone.Info -> ScIconType.InfoCircleFill to theme.info
    }

private val DialogEaseOutCubic = CubicBezierEasing(0.33f, 1f, 0.68f, 1f)

/**
 * Dialog (DESIGN.md Section 7 "Diálogo"):
 * - Radius 16dp, padding 24dp, 50% black scrim, elevated shadow, no border.
 * - Title says what will happen (`screenTitle`); buttons name the action.
 * - Cancel button uses `Gray` variant (always looks like a button).
 */
@Composable
internal fun ScDialogModal(
    config: ScDialogConfig,
    onDismiss: () -> Unit,
) {
    val theme = LocalScTheme.current
    val enterProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        enterProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(ScDurations.MODAL, easing = DialogEaseOutCubic),
        )
    }

    Dialog(
        onDismissRequest = { if (config.barrierDismissible) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = config.barrierDismissible,
            dismissOnClickOutside = config.barrierDismissible,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(theme.barrierColor.copy(alpha = theme.barrierColor.alpha * enterProgress.value))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { if (config.barrierDismissible) onDismiss() },
                )
                .padding(horizontal = ScSpacing.lg),
        ) {
            val cardScale = 0.96f + 0.04f * enterProgress.value
            ScDialogCard(
                config = config,
                onDismiss = onDismiss,
                modifier = Modifier
                    .scale(cardScale)
                    .alpha(enterProgress.value)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
            )
        }
    }
}

@Composable
internal fun ScDialogCard(
    config: ScDialogConfig,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalScTheme.current
    val (defaultIcon, toneColor) = resolveDialogIconAndColor(theme, config.tone)
    val primaryVariant = when (config.tone) {
        ScDialogTone.Error, ScDialogTone.Destructive -> ScButtonVariant.Destructive
        else -> ScButtonVariant.Primary
    }

    Column(
        modifier = modifier
            .widthIn(max = 384.dp)
            .fillMaxWidth()
            .shadow(
                elevation = 12.dp,
                shape = ScRadius.shapeDialog,
                ambientColor = Color(0x33000000),
                spotColor = Color(0x33000000),
            )
            .clip(ScRadius.shapeDialog)
            .background(theme.surface)
            .padding(ScSpacing.xxl),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            ScIcon(
                icon = config.icon ?: defaultIcon,
                color = toneColor,
                size = 24.dp,
            )
            Spacer(Modifier.width(ScSpacing.md))
            BasicText(
                text = config.title,
                style = theme.typography.screenTitle,
                modifier = Modifier.weight(1f),
            )
        }

        if (config.errorCode != null) {
            Spacer(Modifier.height(ScSpacing.sm))
            ScBadge(label = config.errorCode)
        }

        Spacer(Modifier.height(ScSpacing.md))
        BasicText(
            text = config.message,
            style = theme.typography.body.copy(color = theme.textSecondary),
        )

        if (config.technicalDetails != null) {
            Spacer(Modifier.height(ScSpacing.md))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ScRadius.shapeSmall)
                    .background(theme.well)
                    .padding(ScSpacing.md),
            ) {
                BasicText(
                    text = config.technicalDetails,
                    style = theme.typography.mono.copy(color = theme.textSecondary),
                )
            }
        }

        Spacer(Modifier.height(ScSpacing.xl))

        if (config.secondaryLabel != null) {
            if (config.stackActions) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(ScSpacing.sm),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    ScButton(
                        label = config.primaryLabel,
                        variant = primaryVariant,
                        size = ScButtonSize.Lg,
                        expand = true,
                        onClick = {
                            if (config.onPrimary != null) config.onPrimary.invoke() else onDismiss()
                        },
                    )
                    ScButton(
                        label = config.secondaryLabel,
                        variant = ScButtonVariant.Gray,
                        size = ScButtonSize.Md,
                        expand = true,
                        onClick = {
                            if (config.onSecondary != null) config.onSecondary.invoke() else onDismiss()
                        },
                    )
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(ScSpacing.sm),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    ScButton(
                        label = config.secondaryLabel,
                        variant = ScButtonVariant.Gray,
                        size = ScButtonSize.Md,
                        expand = true,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (config.onSecondary != null) config.onSecondary.invoke() else onDismiss()
                        },
                    )
                    ScButton(
                        label = config.primaryLabel,
                        variant = primaryVariant,
                        size = ScButtonSize.Md,
                        expand = true,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (config.onPrimary != null) config.onPrimary.invoke() else onDismiss()
                        },
                    )
                }
            }
        } else {
            ScButton(
                label = config.primaryLabel,
                variant = primaryVariant,
                size = ScButtonSize.Lg,
                expand = true,
                onClick = {
                    if (config.onPrimary != null) config.onPrimary.invoke() else onDismiss()
                },
            )
        }
    }
}
