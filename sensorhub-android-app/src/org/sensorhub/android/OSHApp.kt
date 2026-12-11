package org.sensorhub.android

import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.preference.PreferenceManager
import org.sensorhub.android.ui.SensorHubViewModel
import org.sensorhub.android.ui.features.client.OshClientViewModel
import org.sensorhub.android.ui.features.dashboard.DashboardScreen
import org.sensorhub.android.ui.features.dashboard.HubUiState
import org.sensorhub.android.ui.features.sensors.data.SensorRegistry
import org.sensorhub.android.ui.navigation.Navbar
import org.sensorhub.android.ui.navigation.NavigationItem
import org.sensorhub.android.ui.navigation.Screen
import org.sensorhub.android.ui.navigation.sharedRoutes
import org.sensorhub.android.ui.theme.OSHTheme

@Composable
fun OSHApp(hubViewModel: SensorHubViewModel = androidx.lifecycle.viewmodel.compose.viewModel()) {
    val navController = rememberNavController()
    val clientViewModel: OshClientViewModel = androidx.lifecycle.viewmodel.compose.viewModel()

    val navItems = listOf(
        NavigationItem("Home", Icons.Default.Home, route = Screen.Dashboard.route),
        NavigationItem("Node", iconRes = R.drawable.ic_node, route = Screen.Node.route),
        NavigationItem("Sensors", Icons.Default.Sensors, route = Screen.Sensors.route),
        NavigationItem("Map", Icons.Default.Map, route = Screen.Map.route),
    )
    val bottomNavRoutes = navItems.map { it.route }.toSet()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val showBottomNav = backStackEntry?.destination?.route in bottomNavRoutes

    Scaffold(
        bottomBar = {
            if (showBottomNav) Navbar(navController = navController, items = navItems)
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(padding)
        ) {
            // Dashboard route — app-owned because it needs SensorHubViewModel
            composable(Screen.Dashboard.route) {
                val state by hubViewModel.state.collectAsStateWithLifecycle()
                val context = LocalContext.current
                val permissions = permissionsForEnabledSensors(context)
                fun permissionsGranted() = permissions.all {
                    ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
                }
                val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
                    if (permissionsGranted()) hubViewModel.startHub()
                    else hubViewModel.reportError(context.getString(R.string.ui_grant_required_sensor_permissions))
                }
                LaunchedEffect(Unit) {
                    if (permissionsGranted()) hubViewModel.connect()
                }
                DashboardScreen(
                    state = state,
                    onNavigateToSettings = { navController.navigate(Screen.Settings.route) { launchSingleTop = true } },
                    onRunNameChange = hubViewModel::setRunName,
                    onStart = { if (permissionsGranted()) hubViewModel.startHub() else launcher.launch(permissions) },
                    onStop = hubViewModel::stopHub,
                )
            }
            sharedRoutes(navController, clientViewModel)
        }
    }
}

private fun permissionsForEnabledSensors(context: android.content.Context): Array<String> {
    val prefs = PreferenceManager.getDefaultSharedPreferences(context)
    return SensorRegistry.requiredPermissions(prefs, Build.VERSION.SDK_INT)
}

@Preview(showBackground = true, backgroundColor = 0xFF121212)
@Composable
private fun MainScreenPreview() {
    OSHTheme {
        OSHApp()
    }
}
