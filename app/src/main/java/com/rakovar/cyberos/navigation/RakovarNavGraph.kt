package com.rakovar.cyberos.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.rakovar.cyberos.core.common.ModuleId
import com.rakovar.cyberos.feature.bluetooth.BluetoothLabScreen
import com.rakovar.cyberos.feature.dashboard.DashboardScreen
import com.rakovar.cyberos.feature.forensics.ForensicsHubScreen
import com.rakovar.cyberos.feature.network.NetworkLabScreen
import com.rakovar.cyberos.feature.nfc.NfcLabScreen
import com.rakovar.cyberos.feature.remote.UniversalRemoteScreen
import com.rakovar.cyberos.feature.sensors.SensorsAndSystemScreen
import com.rakovar.cyberos.feature.smarthome.SmartHomeAndDevicesScreen
import com.rakovar.cyberos.feature.tools.ExtendedToolsScreen
import com.rakovar.cyberos.feature.traffic.TrafficInspectorScreen
import com.rakovar.cyberos.feature.wifi.WiFiLabScreen

@Composable
fun RakovarNavGraph(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "dashboard") {
        composable("dashboard") {
            DashboardScreen(
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onOpenModule = { moduleId ->
                    navController.navigate("module/${moduleId.route}")
                }
            )
        }
        composable(
            route = "module/{moduleRoute}",
            arguments = listOf(navArgument("moduleRoute") { type = NavType.StringType })
        ) { backStack ->
            val route = backStack.arguments?.getString("moduleRoute") ?: ""
            val module = ModuleId.fromRoute(route)
            val onBack: () -> Unit = { navController.popBackStack() }

            when (module) {
                ModuleId.WIFI_LAB -> WiFiLabScreen(onBack = onBack)
                ModuleId.NETWORK_LAB -> NetworkLabScreen(onBack = onBack)
                ModuleId.TRAFFIC_INSPECTOR, ModuleId.FIREWALL -> TrafficInspectorScreen(module = module, onBack = onBack)
                ModuleId.BLUETOOTH_LAB -> BluetoothLabScreen(onBack = onBack)
                ModuleId.NFC_LAB, ModuleId.DIGITAL_KEYS -> NfcLabScreen(module = module, onBack = onBack)
                ModuleId.UNIVERSAL_REMOTE -> UniversalRemoteScreen(onBack = onBack)
                ModuleId.UNIVERSAL_RADAR, ModuleId.ROUTER_CONTROL, ModuleId.CCTV_CENTER,
                ModuleId.SMART_HOME, ModuleId.AUTO_LAB -> SmartHomeAndDevicesScreen(module = module, onBack = onBack)
                ModuleId.DIGITAL_FORENSICS, ModuleId.OSINT, ModuleId.VULNERABILITY_LAB,
                ModuleId.HEX_EDITOR, ModuleId.APK_ANALYZER, ModuleId.FILE_INSPECTOR,
                ModuleId.TIMELINE_ANALYSIS, ModuleId.METADATA_ANALYZER, ModuleId.SECURITY_AUDIT,
                ModuleId.CYBER_RANGE, ModuleId.CASE_MANAGER -> ForensicsHubScreen(module = module, onBack = onBack)
                ModuleId.SYSTEM_MONITOR, ModuleId.ANTISPY, ModuleId.AUDIO_LAB,
                ModuleId.MAGNETIC_LAB, ModuleId.ELECTRONICS_LAB, ModuleId.GPS_LAB,
                ModuleId.EMERGENCY_LAB, ModuleId.RADIO_LAB, ModuleId.USB_LAB -> SensorsAndSystemScreen(module = module, onBack = onBack)
                else -> ExtendedToolsScreen(module = module, onBack = onBack)
            }
        }
    }
}
