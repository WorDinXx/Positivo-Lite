package com.positivo.lite.presentation.ui.screen

import android.content.Context
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertDoesNotExist
import androidx.hilt.navigation.compose.HiltNavigationComposeTestRule
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.positivo.lite.domain.model.Device
import com.positivo.lite.domain.model.DeviceCapabilities
import com.positivo.lite.domain.model.DeviceType
import com.positivo.lite.domain.model.LightState
import com.positivo.lite.presentation.viewmodel.DeviceListViewModel
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.UninstallModules
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.*

@HiltAndroidTest
@UninstallModules(DeviceListViewModel::class)
class DeviceListScreenTest {

    @get:Rule
    var hiltRule = HiltAndroidRule(this)

    @get:Rule
    var composeRule = createComposeRule()

    private lateinit var mockViewModel: DeviceListViewModel

    @Before
    fun setUp() {
        hiltRule.inject()
        mockViewModel = mock(DeviceListViewModel::class.java)
    }

    @Test
    fun `DeviceListScreen - shows empty state when no devices`() {
        // Mock empty device lists
        `when`(mockViewModel.devices).thenReturn(MutableStateFlow(emptyList()).asStateFlow())
        `when`(mockViewModel.discoveredDevices).thenReturn(MutableStateFlow(emptyList()).asStateFlow())
        `when`(mockViewModel.isDiscovering).thenReturn(MutableStateFlow(false).asStateFlow())
        `when`(mockViewModel.pairingState).thenReturn(MutableStateFlow(DeviceListViewModel.PairingState.Idle).asStateFlow())
        `when`(mockViewModel.error).thenReturn(MutableStateFlow(null).asStateFlow())

        composeRule.setContent {
            DeviceListScreen(viewModel = mockViewModel)
        }

        composeRule.onNodeWithText("Nenhum dispositivo encontrado").assertIsDisplayed()
        composeRule.onNodeWithText("Toque no botão + para descobrir lâmpadas").assertIsDisplayed()
    }

    @Test
    fun `DeviceListScreen - shows paired devices list`() {
        val device = Device(
            id = "test-device-1",
            name = "Luz da Sala",
            type = DeviceType.LIGHT_RGBWW,
            productKey = "test-product",
            ip = "192.168.1.100",
            localKey = "0123456789abcdef",
            capabilities = DeviceCapabilities(
                supportsColor = true,
                supportsColorTemp = true,
                supportsBrightness = true,
                supportsPower = true,
                minColorTemp = 2700,
                maxColorTemp = 6500
            ),
            currentState = LightState(power = true, brightness = 500, colorTemp = 4000)
        )

        `when`(mockViewModel.devices).thenReturn(MutableStateFlow(listOf(device)).asStateFlow())
        `when`(mockViewModel.discoveredDevices).thenReturn(MutableStateFlow(emptyList()).asStateFlow())
        `when`(mockViewModel.isDiscovering).thenReturn(MutableStateFlow(false).asStateFlow())
        `when`(mockViewModel.pairingState).thenReturn(MutableStateFlow(DeviceListViewModel.PairingState.Idle).asStateFlow())
        `when`(mockViewModel.error).thenReturn(MutableStateFlow(null).asStateFlow())

        composeRule.setContent {
            DeviceListScreen(viewModel = mockViewModel)
        }

        composeRule.onNodeWithText("Meus Dispositivos (1)").assertIsDisplayed()
        composeRule.onNodeWithText("Luz da Sala").assertIsDisplayed()
        composeRule.onNodeWithText("Online").assertIsDisplayed()
    }

    @Test
    fun `DeviceListScreen - shows discovered unpaired devices`() {
        val discovered = com.positivo.lite.domain.model.DiscoveredDevice(
            ip = "192.168.1.101",
            deviceId = "new-device-123",
            productKey = "smart_lamp_rgbww",
            name = "Nova Lâmpada",
            version = "3.3",
            type = DeviceType.LIGHT_RGBWW
        )

        `when`(mockViewModel.devices).thenReturn(MutableStateFlow(emptyList()).asStateFlow())
        `when`(mockViewModel.discoveredDevices).thenReturn(MutableStateFlow(listOf(discovered)).asStateFlow())
        `when`(mockViewModel.isDiscovering).thenReturn(MutableStateFlow(false).asStateFlow())
        `when`(mockViewModel.pairingState).thenReturn(MutableStateFlow(DeviceListViewModel.PairingState.Idle).asStateFlow())
        `when`(mockViewModel.error).thenReturn(MutableStateFlow(null).asStateFlow())

        composeRule.setContent {
            DeviceListScreen(viewModel = mockViewModel)
        }

        composeRule.onNodeWithText("Dispositivos Encontrados (1)").assertIsDisplayed()
        composeRule.onNodeWithText("Nova Lâmpada").assertIsDisplayed()
        composeRule.onNodeWithText("IP: 192.168.1.101").assertIsDisplayed()
    }

    @Test
    fun `DeviceListScreen - shows scanning indicator when discovering`() {
        `when`(mockViewModel.devices).thenReturn(MutableStateFlow(emptyList()).asStateFlow())
        `when`(mockViewModel.discoveredDevices).thenReturn(MutableStateFlow(emptyList()).asStateFlow())
        `when`(mockViewModel.isDiscovering).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.pairingState).thenReturn(MutableStateFlow(DeviceListViewModel.PairingState.Idle).asStateFlow())
        `when`(mockViewModel.error).thenReturn(MutableStateFlow(null).asStateFlow())

        composeRule.setContent {
            DeviceListScreen(viewModel = mockViewModel)
        }

        composeRule.onNodeWithText("Escaneando rede...").assertIsDisplayed()
    }
}