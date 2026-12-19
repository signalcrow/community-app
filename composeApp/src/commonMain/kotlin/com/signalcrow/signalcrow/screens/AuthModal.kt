package com.signalcrow.signalcrow.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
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
import com.signalcrow.signalcrow.designsystem.components.ScAlertBanner
import com.signalcrow.signalcrow.designsystem.components.ScBadge
import com.signalcrow.signalcrow.designsystem.components.ScButton
import com.signalcrow.signalcrow.designsystem.components.ScButtonSize
import com.signalcrow.signalcrow.designsystem.components.ScButtonVariant
import com.signalcrow.signalcrow.designsystem.components.ScDivider
import com.signalcrow.signalcrow.designsystem.components.ScFeedbackTone
import com.signalcrow.signalcrow.designsystem.components.ScIconButton
import com.signalcrow.signalcrow.designsystem.components.ScIconButtonVariant
import com.signalcrow.signalcrow.designsystem.components.ScTextField
import com.signalcrow.signalcrow.service.UserSession
import com.signalcrow.signalcrow.service.currentTimeMillis
import com.signalcrow.signalcrow.service.webNativeScroll
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val ModalEaseOutCubic = CubicBezierEasing(0.33f, 1f, 0.68f, 1f)

/**
 * Account / sign-in trigger button for map bar and screen headers.
 */
@Composable
internal fun AccountAvatarButton(
    session: UserSession?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = ScLayout.touchTarget,
    circular: Boolean = true,
) {
    if (session == null) {
        ScIconButton(
            icon = ScIconType.User,
            variant = ScIconButtonVariant.Surface,
            size = size,
            circular = circular,
            semanticLabel = "Iniciar sesión",
            onClick = onClick,
            modifier = modifier,
        )
        return
    }

    val theme = LocalScTheme.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = tween(ScDurations.FAST),
        label = "accountBtnScale",
    )
    val shape = if (circular) CircleShape else ScRadius.shapeCard

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .semantics { contentDescription = "Cuenta de ${session.displayName}" }
            .defaultMinSize(minWidth = ScLayout.touchTarget, minHeight = ScLayout.touchTarget)
            .scale(scale)
            .size(size)
            .clip(shape)
            .background(if (isPressed) theme.accentPressed else theme.accent)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            ),
    ) {
        BasicText(
            text = session.initial,
            style = theme.typography.rowLabel.copy(
                color = theme.onAccent,
                fontWeight = FontWeight.Bold,
            ),
        )
    }
}

@Composable
internal fun AuthModal(
    session: UserSession?,
    onSignedIn: (UserSession) -> Unit,
    onSignedOut: () -> Unit,
    onDismiss: () -> Unit,
) {
    val theme = LocalScTheme.current
    val scope = rememberCoroutineScope()

    val enterProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        enterProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(ScDurations.MODAL, easing = ModalEaseOutCubic),
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(theme.barrierColor.copy(alpha = theme.barrierColor.alpha * enterProgress.value))
                .imePadding()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                )
                .padding(horizontal = ScSpacing.lg, vertical = ScSpacing.lg),
        ) {
            val cardScale = 0.96f + 0.04f * enterProgress.value
            val modalScrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .widthIn(max = 384.dp)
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
                    .webNativeScroll(modalScrollState, isVertical = true)
                    .verticalScroll(modalScrollState)
                    .padding(ScSpacing.xxl),
            ) {
                if (session == null) {
                    LoginContent(
                        onSignInSuccess = onSignedIn,
                        onContinueAsGuest = onDismiss,
                        onClose = onDismiss,
                        scope = scope,
                    )
                } else {
                    ProfileContent(
                        session = session,
                        onSignOut = onSignedOut,
                        onClose = onDismiss,
                    )
                }
            }
        }
    }
}

@Composable
private fun LoginContent(
    onSignInSuccess: (UserSession) -> Unit,
    onContinueAsGuest: () -> Unit,
    onClose: () -> Unit,
    scope: kotlinx.coroutines.CoroutineScope,
) {
    val theme = LocalScTheme.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    fun submit() {
        if (isSubmitting) return
        val trimmedEmail = email.trim()
        val emailRegex = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
        when {
            trimmedEmail.isEmpty() -> {
                errorMessage = "Introduce tu correo electrónico."
                return
            }
            !emailRegex.matches(trimmedEmail) -> {
                errorMessage = "El formato del correo electrónico no es válido."
                return
            }
            password.length < 6 -> {
                errorMessage = "La contraseña debe tener al menos 6 caracteres."
                return
            }
        }

        errorMessage = null
        isSubmitting = true
        scope.launch {
            delay(320)
            val rawName = trimmedEmail.substringBefore('@')
            val displayName = rawName
                .replace('.', ' ')
                .replace('_', ' ')
                .replace('-', ' ')
                .split(' ')
                .filter { it.isNotBlank() }
                .joinToString(" ") { part ->
                    part.replaceFirstChar { ch -> ch.uppercaseChar() }
                }
                .ifBlank { rawName }

            isSubmitting = false
            onSignInSuccess(
                UserSession(
                    email = trimmedEmail,
                    displayName = displayName,
                    signedInAtMillis = currentTimeMillis(),
                ),
            )
        }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        BasicText(
            text = "Iniciar sesión",
            style = theme.typography.screenTitle,
            modifier = Modifier.weight(1f),
        )
        ScIconButton(
            icon = ScIconType.Close,
            variant = ScIconButtonVariant.Ghost,
            semanticLabel = "Cerrar",
            onClick = onClose,
        )
    }

    Spacer(Modifier.height(ScSpacing.xs))
    BasicText(
        text = "Accede con tu cuenta de SignalCrow para sincronizar tus preferencias.",
        style = theme.typography.bodySmall,
    )

    Spacer(Modifier.height(ScSpacing.xl))

    ScTextField(
        value = email,
        onValueChange = {
            email = it
            if (errorMessage != null) errorMessage = null
        },
        label = "Correo electrónico",
        placeholder = "tu@correo.com",
        leadingIcon = ScIconType.Mail,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
        ),
        isError = errorMessage != null && email.trim().let { it.isEmpty() || !it.contains("@") },
        enabled = !isSubmitting,
    )

    Spacer(Modifier.height(ScSpacing.lg))

    ScTextField(
        value = password,
        onValueChange = {
            password = it
            if (errorMessage != null) errorMessage = null
        },
        label = "Contraseña",
        placeholder = "Mínimo 6 caracteres",
        leadingIcon = ScIconType.Lock,
        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(onDone = { submit() }),
        isError = errorMessage != null && password.length < 6,
        enabled = !isSubmitting,
        trailing = {
            ScIconButton(
                icon = if (showPassword) ScIconType.EyeOff else ScIconType.Eye,
                variant = ScIconButtonVariant.Ghost,
                size = 36.dp,
                iconSize = 18.dp,
                semanticLabel = if (showPassword) "Ocultar contraseña" else "Mostrar contraseña",
                onClick = { showPassword = !showPassword },
            )
        },
    )

    if (errorMessage != null) {
        Spacer(Modifier.height(ScSpacing.md))
        ScAlertBanner(
            message = errorMessage ?: "",
            tone = ScFeedbackTone.Error,
            insideCard = true,
        )
    }

    Spacer(Modifier.height(ScSpacing.xl))

    ScButton(
        label = "Iniciar sesión",
        variant = ScButtonVariant.Primary,
        size = ScButtonSize.Lg,
        expand = true,
        isLoading = isSubmitting,
        onClick = { submit() },
    )

    Spacer(Modifier.height(ScSpacing.sm))

    ScButton(
        label = "Ahora no",
        variant = ScButtonVariant.Gray,
        size = ScButtonSize.Md,
        expand = true,
        onClick = if (isSubmitting) null else onContinueAsGuest,
    )
}

@Composable
private fun ProfileContent(
    session: UserSession,
    onSignOut: () -> Unit,
    onClose: () -> Unit,
) {
    val theme = LocalScTheme.current

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(theme.accent),
        ) {
            BasicText(
                text = session.initial,
                style = theme.typography.screenTitle.copy(color = theme.onAccent),
            )
        }
        Spacer(Modifier.width(ScSpacing.md))
        Column(modifier = Modifier.weight(1f)) {
            BasicText(text = session.displayName, style = theme.typography.rowLabel)
            BasicText(
                text = session.email,
                style = theme.typography.bodySmall.copy(color = theme.textMuted),
            )
        }
        ScIconButton(
            icon = ScIconType.Close,
            variant = ScIconButtonVariant.Ghost,
            semanticLabel = "Cerrar",
            onClick = onClose,
        )
    }

    Spacer(Modifier.height(ScSpacing.md))
    ScBadge(
        label = "Sesión activa",
        tone = ScFeedbackTone.Success,
        leadingDot = true,
    )

    ScDivider(verticalMargin = ScSpacing.lg)

    Column(
        verticalArrangement = Arrangement.spacedBy(ScSpacing.sm),
        modifier = Modifier.fillMaxWidth(),
    ) {
        ScButton(
            label = "Cerrar sesión",
            leadingIcon = ScIconType.LogOut,
            variant = ScButtonVariant.Destructive,
            size = ScButtonSize.Lg,
            expand = true,
            onClick = onSignOut,
        )
        ScButton(
            label = "Volver al mapa",
            variant = ScButtonVariant.Gray,
            size = ScButtonSize.Md,
            expand = true,
            onClick = onClose,
        )
    }
}
