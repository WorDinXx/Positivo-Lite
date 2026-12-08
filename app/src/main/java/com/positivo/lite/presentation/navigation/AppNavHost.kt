package com.positivo.lite.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.positivo.lite.domain.model.Device
import com.positivo.lite.domain.model.DiscoveredDevice
import com.positivo.lite.presentation.ui.screen.DeviceDetailScreen
import com.positivo.lite.presentation.ui.screen.DeviceListScreen
import com.positivo.lite.presentation.ui.screen.PairingWizardScreen
import com.positivo.lite.presentation.ui.screen.SceneScreen
import com.positivo.lite.presentation.ui.screen.SettingsScreen
import com.positivo.lite.presentation.viewmodel.DeviceDetailViewModel
import com.positivo.lite.presentation.viewmodel.DeviceListViewModel
import com.positivo.lite.presentation.viewmodel.PairingWizardViewModel
import com.positivo.lite.presentation.viewmodel.SceneViewModel
import com.positivo.lite.presentation.viewmodel.SettingsViewModel

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val deviceListViewModel = hiltViewModel<DeviceListViewModel>()
    val pairingWizardViewModel = hiltViewModel<PairingWizardViewModel>()
    val deviceDetailViewModel = hiltViewModel<DeviceDetailViewModel>()
    val sceneViewModel = hiltViewModel<SceneViewModel>()
    val settingsViewModel = hiltViewModel<SettingsViewModel>()

    NavHost(navController, startDestination = "device_list") {
        composable("device_list") {
            DeviceListScreen(viewModel = deviceListViewModel)
        }

        composable(
            route = "pairing_wizard",
            arguments = androidx.navigation.navArgument("discovered_device") {
                type = androidx.navigation.NavType.ParcelableArrayType(DiscoveredDevice::class.java)
            }
        ) { backStackEntry ->
            val discovered = backStackEntry.getParcelable<DiscoveredDevice>("discovered_device")
            discovered?.let {
                PairingWizardScreen(
                    discovered = it,
                    onPairingComplete = { device ->
                        navController.popBackStack()
                        // TODO: Navigate to device detail
                    },
                    onCancel = { navController.popBackStack() }
                )
            }
        }

        composable(
            route = "device_detail",
            arguments = androidx.navigation.navArgument("device") {
                type = androidx.navigation.NavType.ParcelableArrayType(Device::class.java)
            }
        ) { backStackEntry ->
            val device = backStackEntry.getParcelable<Device>("device")
            device?.let {
                DeviceDetailScreen(device = it, viewModel = deviceDetailViewModel)
            }
        }

        composable("scenes") {
            SceneScreen(viewModel = sceneViewModel)
        }

        composable("settings") {
            SettingsScreen(viewModel = settingsViewModel)
        }
    }
}