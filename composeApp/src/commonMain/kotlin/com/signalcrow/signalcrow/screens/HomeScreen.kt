package com.signalcrow.signalcrow.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.zIndex
import com.signalcrow.signalcrow.designsystem.LocalScTheme
import com.signalcrow.signalcrow.designsystem.ScIconType
import com.signalcrow.signalcrow.designsystem.ScLayout
import com.signalcrow.signalcrow.designsystem.components.LocalScToast
import com.signalcrow.signalcrow.designsystem.components.ScBottomBar
import com.signalcrow.signalcrow.designsystem.components.ScEmptyState
import com.signalcrow.signalcrow.designsystem.components.ScFeedbackTone
import com.signalcrow.signalcrow.designsystem.components.ScNavItem
import com.signalcrow.signalcrow.designsystem.components.ScSideRail
import com.signalcrow.signalcrow.designsystem.components.ScTopBar
import com.signalcrow.signalcrow.service.AntennaCacheService
import com.signalcrow.signalcrow.service.CachedCamera
import com.signalcrow.signalcrow.service.CellularSignalService
import com.signalcrow.signalcrow.service.OpenFreeMapStyle
import com.signalcrow.signalcrow.service.UserSession
import com.signalcrow.signalcrow.service.keepMapComposedWhenHidden

private val HomeNavItems = listOf(
    ScNavItem(ScIconType.Map, "Mapa"),
    ScNavItem(ScIconType.Signal, "Mi señal"),
    ScNavItem(ScIconType.Wrench, "Herramientas"),
    ScNavItem(ScIconType.Paperplane, "Telegram"),
    ScNavItem(ScIconType.Paintbrush, "Diseño"),
)

@Composable
internal fun HomeScreen(
    cacheService: AntennaCacheService,
    signalService: CellularSignalService,
    initialCamera: CachedCamera,
    initialStyle: OpenFreeMapStyle,
    modifier: Modifier = Modifier,
) {
    val theme = LocalScTheme.current
    val toast = LocalScToast.current
    var selectedIndex by remember { mutableIntStateOf(0) }
    var userSession by remember { mutableStateOf(cacheService.loadUserSession()) }
    var showAuthModal by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(theme.page),
    ) {
        val useSideRail = maxWidth >= ScLayout.sideRailBreakpoint

        val tabContent: @Composable (Modifier) -> Unit = { contentModifier ->
            Box(modifier = contentModifier) {
                // Keep MapScreen composed on mobile so the native map doesn't reload on tab switches.
                if (keepMapComposedWhenHidden || selectedIndex == 0) {
                    val mapCamera = remember {
                        if (keepMapComposedWhenHidden) initialCamera else cacheService.loadCamera()
                    }
                    val mapStyle = remember {
                        if (keepMapComposedWhenHidden) initialStyle else cacheService.loadStyle()
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(if (selectedIndex == 0) 1f else 0f)
                            .alpha(if (selectedIndex == 0) 1f else 0f),
                    ) {
                        MapScreen(
                            cacheService = cacheService,
                            initialCamera = mapCamera,
                            initialStyle = mapStyle,
                            userSession = userSession,
                            onAccountClick = { showAuthModal = true },
                        )
                    }
                }

                if (selectedIndex != 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(2f),
                    ) {
                        when (selectedIndex) {
                            1 -> MySignalScreen(signalService = signalService)
                            2 -> PlaceholderTab(
                                icon = ScIconType.Wrench,
                                title = "Herramientas",
                                description = "Herramientas de red y diagnóstico próximamente.",
                                userSession = userSession,
                                onAccountClick = { showAuthModal = true },
                                onReturnToMap = { selectedIndex = 0 },
                            )
                            3 -> PlaceholderTab(
                                icon = ScIconType.Paperplane,
                                title = "Telegram",
                                description = "Comunidad y canal de Telegram próximamente.",
                                userSession = userSession,
                                onAccountClick = { showAuthModal = true },
                                onReturnToMap = { selectedIndex = 0 },
                            )
                            4 -> DesignSystemScreen()
                        }
                    }
                }
            }
        }

        if (useSideRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                ScSideRail(
                    items = HomeNavItems,
                    selectedIndex = selectedIndex,
                    onSelected = { selectedIndex = it },
                )
                tabContent(Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                tabContent(Modifier.weight(1f))
                ScBottomBar(
                    items = HomeNavItems,
                    selectedIndex = selectedIndex,
                    onSelected = { selectedIndex = it },
                )
            }
        }
    }

    if (showAuthModal) {
        AuthModal(
            session = userSession,
            onSignedIn = { session ->
                cacheService.saveUserSession(session)
                userSession = session
                showAuthModal = false
                toast.show(
                    title = "Sesión iniciada",
                    message = "Hola, ${session.displayName}.",
                    tone = ScFeedbackTone.Success,
                )
            },
            onSignedOut = {
                cacheService.clearUserSession()
                userSession = null
                showAuthModal = false
                toast.show(
                    message = "Has cerrado sesión.",
                    tone = ScFeedbackTone.Info,
                )
            },
            onDismiss = { showAuthModal = false },
        )
    }
}

@Composable
private fun PlaceholderTab(
    icon: ScIconType,
    title: String,
    description: String,
    userSession: UserSession?,
    onAccountClick: () -> Unit,
    onReturnToMap: () -> Unit,
) {
    val theme = LocalScTheme.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.page),
    ) {
        ScTopBar(
            title = title,
            leadingIcon = icon,
            trailing = {
                AccountAvatarButton(
                    session = userSession,
                    onClick = onAccountClick,
                )
            },
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .weight(1f)
                .fillMaxSize(),
        ) {
            ScEmptyState(
                icon = icon,
                title = title,
                description = description,
                actionLabel = "Volver al mapa",
                actionIcon = ScIconType.Map,
                onAction = onReturnToMap,
                modifier = Modifier.widthIn(max = ScLayout.contentMaxWidth),
            )
        }
    }
}
