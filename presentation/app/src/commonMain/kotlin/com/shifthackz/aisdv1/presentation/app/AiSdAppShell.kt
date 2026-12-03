package com.shifthackz.aisdv1.presentation.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import com.shifthackz.aisdv1.core.extensions.clearFocusOnTap
import com.shifthackz.aisdv1.core.mvi.MviComponent
import com.shifthackz.aisdv1.core.navigation.AppRoute
import com.shifthackz.aisdv1.core.navigation.RootAppRouter
import com.shifthackz.aisdv1.core.navigation.isHomeRoute
import com.shifthackz.aisdv1.presentation.appupdate.AppUpdateHost
import com.shifthackz.aisdv1.presentation.appupdate.AppUpdateLaunchState
import com.shifthackz.aisdv1.presentation.components.extensions.generationBrightnessInteraction
import com.shifthackz.aisdv1.presentation.components.theme.global.AiSdAppTheme
import com.shifthackz.aisdv1.presentation.components.widget.navigation.LocalBackTransitionState
import com.shifthackz.aisdv1.presentation.components.widget.navigation.PlatformBackHandler
import com.shifthackz.aisdv1.presentation.components.widget.navigation.rememberBackTransitionState

/**
 * Connects the shell's MVI state and Back intent to its platform effects and visual content.
 *
 * @param viewModel Host-owned shell state observer.
 * @param appUpdateState Process-lived update discovery and dismissal state.
 * @param router Navigation owner providing capture timing before a screen is covered.
 * @param modifier Layout and input modifiers forwarded to the shell surface.
 * @param homeContent Renders retained home tabs with the selected route, visited routes and chrome visibility.
 * @param overlayContent Renders the current standalone destination above the retained home tabs.
 * @author Dmitriy Moroz
 */
@Composable
internal fun AiSdAppShell(
    viewModel: AiSdAppViewModel,
    appUpdateState: AppUpdateLaunchState,
    router: RootAppRouter,
    modifier: Modifier = Modifier,
    homeContent: @Composable (AppRoute, List<AppRoute>, Boolean) -> Unit,
    overlayContent: @Composable (AppRoute) -> Unit,
) {
    MviComponent(viewModel = viewModel) { state, processIntent ->
        GenerationScreenProtection(
            isGenerating = state.isForegroundGenerating,
            shouldDimScreen = state.shouldDimScreen,
        ) {
            AiSdAppTheme {
                if (state.shouldShowHomeChrome && !state.isForegroundGenerating) {
                    AppUpdateHost(appUpdateState)
                }
                AiSdAppShellContent(
                    state = state,
                    router = router,
                    modifier = modifier,
                    homeContent = homeContent,
                    overlayContent = overlayContent,
                    onBack = { processIntent(AiSdAppIntent.NavigateBack) },
                )
            }
        }
    }
}

/**
 * Renders the themed application surface and route slots from an explicit shell snapshot.
 * Dependency resolution, state observation and platform effects belong to the host and shell.
 * Each retained route owns its safe areas, keeping its viewport stable during screen transitions.
 *
 * @param state Shell snapshot determining retained tabs and the foreground destination.
 * @param router Navigation owner providing capture timing before a screen is covered.
 * @param modifier Layout and input modifiers applied to the outer surface.
 * @param homeContent Renders retained home tabs with selected route, visited routes and chrome visibility.
 * @param overlayContent Renders a standalone destination above the home scaffold.
 * @param onBack Commits the router's existing drawer-first Back operation.
 * @author Dmitriy Moroz
 */
@Composable
private fun AiSdAppShellContent(
    state: AiSdAppState,
    router: RootAppRouter,
    modifier: Modifier = Modifier,
    homeContent: @Composable (AppRoute, List<AppRoute>, Boolean) -> Unit,
    overlayContent: @Composable (AppRoute) -> Unit,
    onBack: () -> Unit,
) {
    val backTransition = rememberBackTransitionState()
    val glassScheme = MaterialTheme.colorScheme.copy(
        background = Color.Transparent,
        onBackground = Color(0xFFFDF8FF),
        surface = Color(0xFF1F1633).copy(alpha = 0.56f),
        onSurface = Color(0xFFFDF8FF),
        surfaceVariant = Color(0xFF2D2148).copy(alpha = 0.52f),
        onSurfaceVariant = Color(0xFFE7DBF9),
        surfaceContainer = Color(0xFF221938).copy(alpha = 0.54f),
        surfaceContainerLow = Color(0xFF1B142E).copy(alpha = 0.48f),
        surfaceContainerHigh = Color(0xFF31244D).copy(alpha = 0.62f),
        surfaceContainerHighest = Color(0xFF3A2B5B).copy(alpha = 0.68f),
        outline = Color.White.copy(alpha = 0.30f),
        outlineVariant = Color.White.copy(alpha = 0.18f),
    )
    androidx.compose.foundation.layout.Box(
        modifier = modifier.fillMaxSize().generationBrightnessInteraction().clearFocusOnTap(),
    ) {
        androidx.compose.foundation.Image(
            painter = com.shifthackz.aisdv1.presentation.components.widget.image.studioBackgroundPainter(),
            contentDescription = null,
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        listOf(
                            Color(0xFF160E24).copy(alpha = 0.24f),
                            Color(0xFF0E091A).copy(alpha = 0.40f),
                            Color(0xFF0A0714).copy(alpha = 0.54f),
                        ),
                    ),
                ),
        )
        MaterialTheme(
            colorScheme = glassScheme,
            typography = MaterialTheme.typography,
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color.Transparent,
            ) {
        CompositionLocalProvider(LocalBackTransitionState provides backTransition) {
            key(state.backStack.lastOrNull()?.id) {
                val hasLocalBackOwner =
                    state.route is AppRoute.Setup || state.route is AppRoute.Backup || state.route == AppRoute.BackupWelcome
                PlatformBackHandler(
                    isEnabled = state.canNavigateBack && !hasLocalBackOwner,
                    canStartGesture = !state.isDrawerOpen && !state.route.isHomeRoute() && state.backStack.size > 1,
                    onBack = onBack,
                )
            }
            NavigationStackHost(
                state,
                backTransition,
                router,
                homeContent = homeContent,
                overlayContent = overlayContent
            )
        }
            }
        }
    }
}