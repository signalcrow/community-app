package com.signalcrow.signalcrow.designsystem.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.signalcrow.signalcrow.designsystem.LocalScTheme
import com.signalcrow.signalcrow.designsystem.ScDurations
import com.signalcrow.signalcrow.designsystem.ScIcon
import com.signalcrow.signalcrow.designsystem.ScIconType
import com.signalcrow.signalcrow.designsystem.ScLayout
import com.signalcrow.signalcrow.designsystem.ScRadius
import com.signalcrow.signalcrow.designsystem.ScSpacing
import com.signalcrow.signalcrow.designsystem.ScThemeData
import kotlinx.coroutines.delay

internal enum class ScFeedbackTone { Info, Success, Warning, Error }

internal fun feedbackToneColor(theme: ScThemeData, tone: ScFeedbackTone): Color = when (tone) {
    ScFeedbackTone.Info -> theme.info
    ScFeedbackTone.Success -> theme.success
    ScFeedbackTone.Warning -> theme.warning
    ScFeedbackTone.Error -> theme.error
}

internal fun feedbackToneIcon(tone: ScFeedbackTone): ScIconType = when (tone) {
    ScFeedbackTone.Info -> ScIconType.InfoCircleFill
    ScFeedbackTone.Success -> ScIconType.CheckCircleFill
    ScFeedbackTone.Warning -> ScIconType.WarningTriangle
    ScFeedbackTone.Error -> ScIconType.ErrorOctagon
}

/**
 * Notice / alert component (DESIGN.md Section 7 "Aviso"):
 * - 18dp icon + 14sp message on `surface`, or on `well` when inside a card.
 * - Never uses a colored background.
 * - Without title: message uses the state color. With title: only title & icon use state color.
 * - Retry / action button lives inside the notice.
 */
@Composable
internal fun ScAlertBanner(
    message: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    tone: ScFeedbackTone = ScFeedbackTone.Info,
    insideCard: Boolean = false,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
) {
    val theme = LocalScTheme.current
    val stateColor = feedbackToneColor(theme, tone)
    val icon = feedbackToneIcon(tone)
    val containerBg = if (insideCard) theme.well else theme.surface
    val shape = ScRadius.shapeCard

    Row(
        verticalAlignment = Alignment.Top,
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                if (tone == ScFeedbackTone.Error) {
                    liveRegion = LiveRegionMode.Assertive
                }
            }
            .then(
                if (!insideCard && !theme.isDark) {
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
            .background(containerBg)
            .padding(ScSpacing.lg),
    ) {
        ScIcon(
            icon = icon,
            color = stateColor,
            size = 18.dp,
            modifier = Modifier.padding(top = 1.dp),
        )
        Spacer(Modifier.width(ScSpacing.md))
        Column(modifier = Modifier.weight(1f)) {
            if (!title.isNullOrBlank()) {
                BasicText(
                    text = title,
                    style = theme.typography.control.copy(color = stateColor),
                )
                Spacer(Modifier.height(ScSpacing.xs))
                BasicText(
                    text = message,
                    style = theme.typography.bodySmall.copy(color = theme.textSecondary),
                )
            } else {
                BasicText(
                    text = message,
                    style = theme.typography.bodySmall.copy(
                        color = stateColor,
                        fontWeight = FontWeight.Medium,
                    ),
                )
            }
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(ScSpacing.sm))
                ScButton(
                    label = actionLabel,
                    size = ScButtonSize.Sm,
                    variant = ScButtonVariant.Gray,
                    onClick = onAction,
                )
            }
        }
        if (onDismiss != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .semantics { contentDescription = "Cerrar aviso" }
                    .defaultMinSize(minWidth = ScLayout.touchTarget, minHeight = ScLayout.touchTarget)
                    .clip(ScRadius.shapeSmall)
                    .clickable(role = Role.Button, onClick = onDismiss),
            ) {
                ScIcon(icon = ScIconType.Close, color = theme.textMuted, size = 18.dp)
            }
        }
    }
}

internal data class ScToastMessage(
    val id: Long,
    val title: String?,
    val message: String,
    val tone: ScFeedbackTone,
    val durationMillis: Long,
)

internal class ScToastController {
    private var nextId = 1L
    var currentToast by mutableStateOf<ScToastMessage?>(null)
        private set

    fun show(
        message: String,
        title: String? = null,
        tone: ScFeedbackTone = ScFeedbackTone.Info,
        durationMillis: Long = 3000L,
    ) {
        currentToast = ScToastMessage(
            id = nextId++,
            title = title,
            message = message,
            tone = tone,
            durationMillis = durationMillis,
        )
    }

    fun dismiss() {
        currentToast = null
    }
}

internal val LocalScToast = staticCompositionLocalOf { ScToastController() }

@Composable
internal fun ScToastHost(
    controller: ScToastController,
    modifier: Modifier = Modifier,
) {
    val theme = LocalScTheme.current
    val toast = controller.currentToast

    LaunchedEffect(toast?.id) {
        if (toast != null) {
            delay(toast.durationMillis)
            if (controller.currentToast?.id == toast.id) {
                controller.dismiss()
            }
        }
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = ScSpacing.md, start = ScSpacing.lg, end = ScSpacing.lg),
    ) {
        AnimatedVisibility(
            visible = toast != null,
            enter = fadeIn(tween(ScDurations.NORMAL)) + slideInVertically(tween(ScDurations.NORMAL)) { -it / 2 },
            exit = fadeOut(tween(ScDurations.NORMAL)) + slideOutVertically(tween(ScDurations.NORMAL)) { -it / 2 },
        ) {
            val active = toast ?: return@AnimatedVisibility
            val stateColor = feedbackToneColor(theme, active.tone)
            val icon = feedbackToneIcon(active.tone)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .shadow(
                        elevation = 6.dp,
                        shape = ScRadius.shapeCard,
                        ambientColor = Color(0x26000000),
                        spotColor = Color(0x26000000),
                    )
                    .clip(ScRadius.shapeCard)
                    .background(theme.surface)
                    .clickable(role = Role.Button) { controller.dismiss() }
                    .padding(horizontal = ScSpacing.lg, vertical = ScSpacing.md),
            ) {
                ScIcon(icon = icon, color = stateColor, size = 18.dp)
                Spacer(Modifier.width(ScSpacing.md))
                Column(modifier = Modifier.weight(1f)) {
                    if (active.title != null) {
                        BasicText(
                            text = active.title,
                            style = theme.typography.control.copy(color = stateColor),
                        )
                        BasicText(
                            text = active.message,
                            style = theme.typography.bodySmall.copy(color = theme.textSecondary),
                        )
                    } else {
                        BasicText(
                            text = active.message,
                            style = theme.typography.bodySmall.copy(color = theme.text),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Pill (DESIGN.md Section 7 "Pastilla"):
 * 12sp semibold, full pill radius, `well` background, `text` foreground.
 * Optional semantic dot for state without coloring the pill background.
 */
@Composable
internal fun ScBadge(
    label: String,
    modifier: Modifier = Modifier,
    tone: ScFeedbackTone? = null,
    leadingDot: Boolean = false,
    leadingIcon: ScIconType? = null,
) {
    val theme = LocalScTheme.current
    val accentColor = tone?.let { feedbackToneColor(theme, it) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(ScRadius.shapeFull)
            .background(theme.well)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        if (leadingDot && accentColor != null) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(accentColor),
            )
            Spacer(Modifier.width(6.dp))
        } else if (leadingIcon != null) {
            ScIcon(
                icon = leadingIcon,
                color = accentColor ?: theme.textSecondary,
                size = 12.dp,
            )
            Spacer(Modifier.width(4.dp))
        }
        BasicText(
            text = label,
            style = theme.typography.pill.copy(
                color = accentColor ?: theme.text,
            ),
        )
    }
}

/**
 * Card (DESIGN.md Section 5 & 7 "Tarjeta"):
 * `surface` fill, 12dp radius, subtle 5% shadow in light themes, NO border.
 */
@Composable
internal fun ScCard(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(ScSpacing.lg),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val theme = LocalScTheme.current
    val shape = ScRadius.shapeCard

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (!theme.isDark) {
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
            .background(theme.surface)
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(padding),
        content = content,
    )
}

/**
 * Empty / signed-out / offline state (DESIGN.md Section 7 "Estado vacío"):
 * Centered 40dp gray icon without box, 16sp semibold title, 1–2 lines explanation, optional button.
 */
@Composable
internal fun ScEmptyState(
    icon: ScIconType,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    actionIcon: ScIconType? = null,
    onAction: (() -> Unit)? = null,
) {
    val theme = LocalScTheme.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxWidth()
            .padding(ScSpacing.xxl),
    ) {
        ScIcon(
            icon = icon,
            color = theme.iconFaint,
            size = 40.dp,
        )
        Spacer(Modifier.height(ScSpacing.md))
        BasicText(
            text = title,
            style = theme.typography.rowLabel.copy(textAlign = TextAlign.Center),
        )
        Spacer(Modifier.height(ScSpacing.xs))
        BasicText(
            text = description,
            style = theme.typography.bodySmall.copy(
                color = theme.textSecondary,
                textAlign = TextAlign.Center,
            ),
            modifier = Modifier.widthIn(max = 320.dp),
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(ScSpacing.lg))
            ScButton(
                label = actionLabel,
                leadingIcon = actionIcon,
                variant = ScButtonVariant.Primary,
                size = ScButtonSize.Md,
                onClick = onAction,
            )
        }
    }
}
