package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.AimCalibrationScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DeviceDatabaseScreen
import com.example.ui.screens.DpiCenterScreen
import com.example.ui.screens.GameBoosterScreen
import com.example.ui.screens.GeneratorScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SettingsInfoScreen
import com.example.ui.screens.ToolsHubScreen
import com.example.ui.screens.VersionManagerScreen
import com.example.ui.theme.LocalRzColors
import com.example.ui.theme.RzSensiTheme
import com.example.ui.viewmodel.MainViewModel

object RzRoutes {
    const val DASHBOARD = "dashboard"
    const val GENERATOR = "generator"
    const val DEVICES = "devices"
    const val CALIBRATION = "calibration"
    const val TOOLS = "tools"
    const val DPI_CENTER = "dpi_center"
    const val GAME_BOOSTER = "game_booster"
    const val VERSIONS = "versions"
    const val SETTINGS_INFO = "settings_info"
}

private data class TopLevelNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val topLevelDestinations = listOf(
    TopLevelNavItem(RzRoutes.DASHBOARD, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    TopLevelNavItem(RzRoutes.GENERATOR, "Sensi", Icons.Filled.Tune, Icons.Outlined.Tune),
    TopLevelNavItem(RzRoutes.DEVICES, "Devices", Icons.Filled.Devices, Icons.Outlined.Devices),
    TopLevelNavItem(RzRoutes.CALIBRATION, "Calibrate", Icons.Filled.CenterFocusStrong, Icons.Outlined.CenterFocusStrong),
    TopLevelNavItem(RzRoutes.TOOLS, "Tools", Icons.Filled.Build, Icons.Outlined.Build)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            RzSensiTheme(darkTheme = state.darkThemeEnabled) {
                if (!state.onboardingCompleted) {
                    OnboardingScreen(
                        detectedTelemetry = state.telemetry,
                        activeDevice = state.activeDevice,
                        onContinue = { viewModel.completeOnboarding() }
                    )
                } else {
                    RzSensiAppShell(viewModel = viewModel, state = state)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RzSensiAppShell(
    viewModel: MainViewModel,
    state: com.example.ui.viewmodel.RzUiState
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: RzRoutes.DASHBOARD

    val subScreenTitle = when (currentRoute) {
        RzRoutes.DPI_CENTER -> "DPI Intelligence Center"
        RzRoutes.GAME_BOOSTER -> "Safe Game Booster"
        RzRoutes.VERSIONS -> "Free Fire Version Profiles"
        RzRoutes.SETTINGS_INFO -> "Settings, Help & Privacy"
        else -> null
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                if (subScreenTitle != null) {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = subScreenTitle,
                                style = MaterialTheme.typography.titleLarge
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back"
                                )
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }
            },
            bottomBar = {
                if (!useNavigationRail && subScreenTitle == null) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        topLevelDestinations.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag("nav_${item.route}"),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = LocalRzColors.current.subtleText,
                                    unselectedTextColor = LocalRzColors.current.subtleText
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail && subScreenTitle == null) {
                    NavigationRail(
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                            .navigationBarsPadding(),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        topLevelDestinations.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag("rail_${item.route}"),
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = LocalRzColors.current.subtleText,
                                    unselectedTextColor = LocalRzColors.current.subtleText
                                )
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = RzRoutes.DASHBOARD
                    ) {
                        composable(RzRoutes.DASHBOARD) {
                            DashboardScreen(
                                state = state,
                                onOpenGenerator = { navigateTopLevel(RzRoutes.GENERATOR) },
                                onOpenDevices = { navigateTopLevel(RzRoutes.DEVICES) },
                                onOpenCalibration = { navigateTopLevel(RzRoutes.CALIBRATION) },
                                onOpenDpiCenter = { navController.navigate(RzRoutes.DPI_CENTER) },
                                onOpenGameBooster = { navController.navigate(RzRoutes.GAME_BOOSTER) },
                                onOpenVersionManager = { navController.navigate(RzRoutes.VERSIONS) },
                                onOpenSettings = { navController.navigate(RzRoutes.SETTINGS_INFO) },
                                onRefreshDetection = { viewModel.refreshHardwareTelemetry() },
                                onLoadSavedProfile = { viewModel.loadSavedProfile(it) }
                            )
                        }
                        composable(RzRoutes.GENERATOR) {
                            GeneratorScreen(
                                state = state,
                                onSelectPlaystyle = { viewModel.selectPlaystyle(it) },
                                onSelectGrip = { viewModel.selectGrip(it) },
                                onUpdateDpi = { viewModel.updateUserDpi(it) },
                                onUpdateCustomBias = { viewModel.updateCustomBias(it) },
                                onToggleCalibrationFeedback = { viewModel.toggleCalibrationFeedback(it) },
                                onUpdateValues = { viewModel.updateEditableValues(it) },
                                onResetValues = { viewModel.resetToGenerated() },
                                onSaveProfile = { name, notes -> viewModel.saveCurrentProfile(name, notes) },
                                onLoadProfile = { viewModel.loadSavedProfile(it) },
                                onDeleteProfile = { viewModel.deleteSavedProfile(it) },
                                onSetCompareProfiles = { a, b -> viewModel.setCompareProfiles(a, b) },
                                onOpenDevicePicker = { navigateTopLevel(RzRoutes.DEVICES) }
                            )
                        }
                        composable(RzRoutes.DEVICES) {
                            DeviceDatabaseScreen(
                                state = state,
                                onSelectDevice = { device ->
                                    viewModel.selectDevice(device, resetDpiToDeviceDefault = true)
                                },
                                onRefreshDetection = { viewModel.refreshHardwareTelemetry() },
                                onAddCustomDevice = { brand, model, code, ff, chipset, tier, w, h, inches, hz, ts, ram, storage, dp, verified ->
                                    viewModel.addCustomDevice(brand, model, code, ff, chipset, tier, w, h, inches, hz, ts, ram, storage, dp, verified)
                                },
                                onDeleteCustomDevice = { viewModel.deleteCustomDevice(it) }
                            )
                        }
                        composable(RzRoutes.CALIBRATION) {
                            AimCalibrationScreen(
                                state = state,
                                onSaveCalibration = { drill, score, acc, react, overshoot, feedback, delta ->
                                    viewModel.recordCalibrationSession(drill, score, acc, react, overshoot, feedback, delta)
                                }
                            )
                        }
                        composable(RzRoutes.TOOLS) {
                            ToolsHubScreen(
                                state = state,
                                onOpenDpiCenter = { navController.navigate(RzRoutes.DPI_CENTER) },
                                onOpenGameBooster = { navController.navigate(RzRoutes.GAME_BOOSTER) },
                                onOpenVersions = { navController.navigate(RzRoutes.VERSIONS) },
                                onOpenSettings = { navController.navigate(RzRoutes.SETTINGS_INFO) }
                            )
                        }
                        composable(RzRoutes.DPI_CENTER) {
                            DpiCenterScreen(
                                state = state,
                                onUpdateDpi = { viewModel.updateUserDpi(it) },
                                onApplyAndOpenGenerator = { navigateTopLevel(RzRoutes.GENERATOR) }
                            )
                        }
                        composable(RzRoutes.GAME_BOOSTER) {
                            GameBoosterScreen(
                                state = state,
                                onToggleChecklistBit = { viewModel.toggleBoosterChecklistBit(it) },
                                onRefreshTelemetry = { viewModel.refreshHardwareTelemetry() }
                            )
                        }
                        composable(RzRoutes.VERSIONS) {
                            VersionManagerScreen(
                                state = state,
                                onSelectVersion = { viewModel.selectGameVersion(it) },
                                onAddVersion = { code, label, maxScale, mult, verified, notes ->
                                    viewModel.addCustomGameVersion(code, label, maxScale, mult, verified, notes)
                                },
                                onDeleteVersion = { viewModel.deleteCustomGameVersion(it) }
                            )
                        }
                        composable(RzRoutes.SETTINGS_INFO) {
                            SettingsInfoScreen(
                                state = state,
                                onToggleDarkTheme = { viewModel.setDarkTheme(it) },
                                onClearOfflineData = { viewModel.clearAllLocalData() }
                            )
                        }
                    }
                }
            }
        }
    }
}
