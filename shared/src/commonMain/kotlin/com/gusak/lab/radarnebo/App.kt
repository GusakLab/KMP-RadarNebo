package com.gusak.lab.radarnebo

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gusak.lab.radarnebo.data.MapMode
import com.gusak.lab.radarnebo.data.ThemeMode
import com.gusak.lab.radarnebo.domain.usecase.shortCoordinate
import com.gusak.lab.radarnebo.geo.GeoPoint
import com.gusak.lab.radarnebo.ui.AppEvents
import com.gusak.lab.radarnebo.ui.AppRoute
import com.gusak.lab.radarnebo.ui.AppViewModel
import com.gusak.lab.radarnebo.ui.FavoritesScreen
import com.gusak.lab.radarnebo.ui.GlassBackdrop
import com.gusak.lab.radarnebo.ui.GlassDialog
import com.gusak.lab.radarnebo.ui.GlassNavBarDefaults
import com.gusak.lab.radarnebo.ui.GlassNavItem
import com.gusak.lab.radarnebo.ui.GlassNavigationBar
import com.gusak.lab.radarnebo.ui.MapFocus
import com.gusak.lab.radarnebo.ui.MapScreen
import com.gusak.lab.radarnebo.ui.RadarTheme
import com.gusak.lab.radarnebo.ui.SettingsScreen
import com.gusak.lab.radarnebo.ui.UiState
import com.gusak.lab.radarnebo.ui.glassBackdropSource
import com.gusak.lab.radarnebo.ui.map.LocalMapTiles
import com.gusak.lab.radarnebo.ui.map.MapTiles
import com.gusak.lab.radarnebo.ui.preview.AppPreviewHost
import com.gusak.lab.radarnebo.ui.rememberGlassBackdrop
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.getKoin
import org.koin.compose.viewmodel.koinViewModel
import radarnebo.shared.generated.resources.Res
import radarnebo.shared.generated.resources.favorites_default_name
import radarnebo.shared.generated.resources.favorites_subtitle
import radarnebo.shared.generated.resources.favorites_title
import radarnebo.shared.generated.resources.nav_favorites
import radarnebo.shared.generated.resources.nav_map
import radarnebo.shared.generated.resources.nav_settings
import radarnebo.shared.generated.resources.settings_title

private enum class Tab(val label: StringResource, val glyph: String) {
    Map(Res.string.nav_map, "◎"),
    Favorites(Res.string.nav_favorites, "★"),
    Settings(Res.string.nav_settings, "⚙"),
}

/**
 * The app's root. Its [AppViewModel] comes from Koin, so the platform entry point must start Koin
 * first (`initKoin`), or wrap this in `KoinIsolatedContext` as previews and tests do.
 *
 * @param onThemeApplied called with the chosen mode and whether the resolved theme is dark, so the
 * platform host can match system chrome (status bar icons, window appearance).
 * @param onOpenRequests opens the request inspector (a window on desktop, an activity on Android). Null marks a
 * release build: it hides the inspector's buttons and raw request errors.
 * @param events host navigation, used by Linux notification clicks. Null on every other platform.
 * @param onAddWidget asks the launcher to pin the home screen widget. Null where there is no widget: it hides the
 * widget's settings.
 */
@Composable
fun App(
    onThemeApplied: (mode: ThemeMode, dark: Boolean) -> Unit = { _, _ -> },
    onOpenRequests: (() -> Unit)? = null,
    events: AppEvents? = null,
    onAddWidget: (() -> Unit)? = null,
) {
    val vm = koinViewModel<AppViewModel>()
    // Provided by the platform modules only, so tests and previews never download map tiles.
    val mapTiles = getKoin().getOrNull<MapTiles>()
    val state by vm.state.collectAsStateWithLifecycle()
    LifecycleStartEffect(vm) {
        vm.resume()
        onStopOrDispose { vm.pause() }
    }
    var tab by rememberSaveable { mutableStateOf(Tab.Map) }
    var focus by remember { mutableStateOf<MapFocus?>(null) }
    val routeEvents = events
    if (routeEvents != null) {
        ApplyAppRoute(routeEvents, state, onTab = { tab = it }, onFocus = { focus = it })
    }

    RadarTheme(state.settings.themeMode, state.settings.colorPalette, onThemeApplied) {
        CompositionLocalProvider(LocalMapTiles provides mapTiles) {
            AppContent(vm, state, tab, onTabChange = { tab = it }, onOpenRequests, onAddWidget, focus = focus)
        }
    }
}

/** Switches to the screen a notification click asked for, then tells the host the switch is done. */
@Composable
private fun ApplyAppRoute(
    events: AppEvents,
    state: UiState,
    onTab: (Tab) -> Unit,
    onFocus: (MapFocus) -> Unit,
) {
    LaunchedEffect(state) { events.onState(state) }
    val request = events.request
    LaunchedEffect(request?.token) {
        val current = request ?: return@LaunchedEffect
        when (val route = current.route) {
            AppRoute.Favorites -> onTab(Tab.Favorites)
            AppRoute.Map -> onTab(Tab.Map)
            is AppRoute.Threat -> {
                onTab(Tab.Map)
                onFocus(MapFocus(current.token, route.threatId))
            }
        }
        events.onApplied()
    }
}

/** The map edge to edge, the Favorites and Settings dialogs over it, and the floating navigation bar. */
@Composable
private fun AppContent(
    vm: AppViewModel,
    state: UiState,
    tab: Tab,
    onTabChange: (Tab) -> Unit,
    onOpenRequests: (() -> Unit)?,
    onAddWidget: (() -> Unit)?,
    focus: MapFocus?,
) {
    val backdrop = rememberGlassBackdrop()
    // Screens run edge to edge underneath the floating bar and pad their scrollable content instead.
    val systemBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomInset = GlassNavBarDefaults.ContentInset + systemBottom
    // The cinematic map is a clean full-screen shot: the bar slides away and the map takes its space.
    val navBarVisible = !(tab == Tab.Map && state.settings.mapMode == MapMode.Cinematic)
    val mapBottomInset by animateDpAsState(if (navBarVisible) bottomInset else systemBottom)
    val addFavorite = rememberAddFavorite(vm)

    Box(Modifier.fillMaxSize()) {
        // Surface (not a plain background) so screens inherit the theme's content colour.
        Surface(
            Modifier.fillMaxSize().glassBackdropSource(backdrop),
            color = MaterialTheme.colorScheme.background,
        ) {
            // The map stays underneath: Favorites and Settings open as glass dialogs over it.
            MapScreen(
                state,
                onModeChange = vm::setMapMode,
                onAddFavorite = addFavorite,
                onRadiusChange = { km -> vm.updateSettings { it.copy(proximityRadiusKm = km) } },
                onTargetFilterChange = { filter -> vm.updateSettings { it.copy(targetFilter = filter) } },
                onOpenRequests = onOpenRequests,
                onReconnect = vm::reconnect,
                bottomInset = mapBottomInset,
                focus = focus,
            )
        }
        AppDialogs(
            vm,
            state,
            tab,
            addFavorite,
            onClose = { onTabChange(Tab.Map) },
            backdrop,
            bottomInset,
            onOpenRequests,
            onAddWidget,
        )
        AppNavigationBar(navBarVisible, state, tab, onTabChange, backdrop)
    }
}

/** Adds a favorite; a place added without a name is named after its coordinates, in the device's language. */
@Composable
private fun rememberAddFavorite(vm: AppViewModel): (String, GeoPoint) -> Unit {
    val scope = rememberCoroutineScope()
    return remember(vm, scope) {
        { name, point ->
            scope.launch {
                val named = name.ifBlank {
                    getString(
                        Res.string.favorites_default_name,
                        shortCoordinate(point.lat),
                        shortCoordinate(point.lon),
                    )
                }
                vm.addFavorite(named, point)
            }
        }
    }
}

/** The floating glass bar of tabs; the Favorites tab counts the threats near favorites. */
@Composable
private fun BoxScope.AppNavigationBar(
    visible: Boolean,
    state: UiState,
    tab: Tab,
    onTabChange: (Tab) -> Unit,
    backdrop: GlassBackdrop,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically { it },
        exit = fadeOut() + slideOutVertically { it },
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .navigationBarsPadding()
            .padding(bottom = GlassNavBarDefaults.Margin),
    ) {
        GlassNavigationBar(
            items = Tab.entries.map { item ->
                val badge = if (item == Tab.Favorites) state.proximity.size else 0
                GlassNavItem(stringResource(item.label), item.glyph, badge)
            },
            selectedIndex = tab.ordinal,
            onSelect = { onTabChange(Tab.entries[it]) },
            backdrop = backdrop,
            dimmed = tab != Tab.Map,
        )
    }
}

@Composable
private fun AppDialogs(
    vm: AppViewModel,
    state: UiState,
    tab: Tab,
    onAddFavorite: (String, GeoPoint) -> Unit,
    onClose: () -> Unit,
    backdrop: GlassBackdrop,
    bottomInset: Dp,
    onOpenRequests: (() -> Unit)?,
    onAddWidget: (() -> Unit)?,
) {
    val topAndSides = Modifier.windowInsetsPadding(
        WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
    )
    GlassDialog(
        visible = tab == Tab.Favorites,
        title = stringResource(Res.string.favorites_title),
        subtitle = stringResource(Res.string.favorites_subtitle, state.settings.proximityRadiusKm),
        onDismiss = onClose,
        backdrop = backdrop,
        modifier = topAndSides,
        bottomInset = bottomInset,
    ) {
        FavoritesScreen(state, onAdd = onAddFavorite, onRemove = vm::removeFavorite)
    }
    GlassDialog(
        visible = tab == Tab.Settings,
        title = stringResource(Res.string.settings_title),
        onDismiss = onClose,
        backdrop = backdrop,
        modifier = topAndSides,
        bottomInset = bottomInset,
    ) {
        SettingsScreen(
            state.settings,
            onChange = vm::updateSettings,
            onOpenRequests = onOpenRequests,
            onAddWidget = onAddWidget,
        )
    }
}

@Preview(name = "App · phone", widthDp = 420, heightDp = 880)
@Composable
private fun AppPreview() = AppPreviewHost(ThemeMode.Dark)

@Preview(name = "App · phone · cinematic", widthDp = 420, heightDp = 880)
@Composable
private fun AppCinematicPreview() = AppPreviewHost(ThemeMode.Dark, mapMode = MapMode.Cinematic, map = true)
