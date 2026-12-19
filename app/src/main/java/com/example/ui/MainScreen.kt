package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.DraggableToolboxBubble
import com.example.ui.components.MasterFloatingMenuDialog
import com.example.ui.screens.LauncherScreen
import com.example.ui.screens.PacksScreen
import com.example.ui.screens.ToolboxScreen
import com.example.ui.screens.WaypointsScreen
import com.example.ui.state.MainViewModel

object AppRoutes {
    const val ROUTE_LAUNCHER = "launcher"
    const val ROUTE_TOOLBOX = "toolbox"
    const val ROUTE_PACKS = "packs"
    const val ROUTE_WAYPOINTS = "waypoints"
}

private data class NavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val destinations = listOf(
    NavDestination(AppRoutes.ROUTE_LAUNCHER, "Launcher", Icons.Rounded.Home, Icons.Outlined.Home),
    NavDestination(AppRoutes.ROUTE_TOOLBOX, "Toolbox", Icons.Rounded.Widgets, Icons.Outlined.Widgets),
    NavDestination(AppRoutes.ROUTE_PACKS, "Packs", Icons.Rounded.Extension, Icons.Outlined.Extension),
    NavDestination(AppRoutes.ROUTE_WAYPOINTS, "Waypoints", Icons.Rounded.MyLocation, Icons.Outlined.MyLocation),
)

@Composable
fun CraftMasterApp(
    viewModel: MainViewModel = viewModel(),
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val waypoints by viewModel.waypoints.collectAsStateWithLifecycle()
    val presets by viewModel.presets.collectAsStateWithLifecycle()
    val packs by viewModel.importedPacks.collectAsStateWithLifecycle()
    val isOverlayRunning by viewModel.isSystemOverlayRunning.collectAsStateWithLifecycle()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppRoutes.ROUTE_LAUNCHER

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    )
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp,
                    ) {
                        destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (!selected) {
                                        navController.navigate(dest.route) {
                                            popUpTo(AppRoutes.ROUTE_LAUNCHER) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag("nav_${dest.route}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (useRail) {
                        NavigationRail(
                            modifier = Modifier
                                .fillMaxHeight()
                                .windowInsetsPadding(WindowInsets.safeDrawing),
                            containerColor = MaterialTheme.colorScheme.surface,
                        ) {
                            destinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        if (!selected) {
                                            navController.navigate(dest.route) {
                                                popUpTo(AppRoutes.ROUTE_LAUNCHER) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label,
                                        )
                                    },
                                    label = { Text(dest.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    ),
                                    modifier = Modifier.testTag("rail_${dest.route}"),
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = AppRoutes.ROUTE_LAUNCHER,
                        modifier = Modifier.weight(1f),
                    ) {
                        composable(AppRoutes.ROUTE_LAUNCHER) {
                            LauncherScreen(
                                state = uiState,
                                prefs = prefs,
                                presets = presets,
                                viewModel = viewModel,
                                onNavigateToPacks = {
                                    navController.navigate(AppRoutes.ROUTE_PACKS) {
                                        popUpTo(AppRoutes.ROUTE_LAUNCHER) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onNavigateToToolbox = { tab ->
                                    viewModel.selectToolboxTab(tab)
                                    navController.navigate(AppRoutes.ROUTE_TOOLBOX) {
                                        popUpTo(AppRoutes.ROUTE_LAUNCHER) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                            )
                        }
                        composable(AppRoutes.ROUTE_TOOLBOX) {
                            ToolboxScreen(
                                state = uiState,
                                prefs = prefs,
                                waypoints = waypoints,
                                viewModel = viewModel,
                            )
                        }
                        composable(AppRoutes.ROUTE_PACKS) {
                            PacksScreen(
                                state = uiState,
                                prefs = prefs,
                                packs = packs,
                                viewModel = viewModel,
                            )
                        }
                        composable(AppRoutes.ROUTE_WAYPOINTS) {
                            WaypointsScreen(
                                waypoints = waypoints,
                                viewModel = viewModel,
                            )
                        }
                    }
                }

                // Signature draggable Master Toolbox Bubble (hidden if system overlay is already active)
                if (prefs.floatingBubbleVisible && !uiState.isFloatingMenuOpen && !isOverlayRunning) {
                    DraggableToolboxBubble(
                        onClick = { viewModel.setFloatingMenuOpen(true) },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 16.dp, bottom = if (currentRoute == AppRoutes.ROUTE_TOOLBOX) 98.dp else 18.dp),
                    )
                }
            }
        }
    }

    MasterFloatingMenuDialog(
        visible = uiState.isFloatingMenuOpen,
        state = uiState,
        prefs = prefs,
        waypoints = waypoints,
        viewModel = viewModel,
        onDismiss = { viewModel.setFloatingMenuOpen(false) },
    )
}
