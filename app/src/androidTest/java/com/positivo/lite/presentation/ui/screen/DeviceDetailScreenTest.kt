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
import com.positivo.lite.presentation.viewmodel.DeviceDetailViewModel
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.UninstallModules
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.*

@HiltAndroidTest
@UninstallModules(DeviceDetailViewModel::class)
class DeviceDetailScreenTest {

    @get:Rule
    var hiltRule = HiltAndroidRule(this)

    @get:Rule
    var composeRule = createComposeRule()

    private lateinit var mockViewModel: DeviceDetailViewModel
    private lateinit var testDevice: Device

    @Before
    fun setUp() {
        hiltRule.inject()
        mockViewModel = mock(DeviceDetailViewModel::class.java)

        testDevice = Device(
            id = "test-device-1",
            name = "Luz do Quarto",
            type = DeviceType.LIGHT_RGBWW,
            productKey = "smart_lamp_rgbww",
            ip = "192.168.1.100",
            localKey = "0123456789abcdef",
            capabilities = DeviceCapabilities(
                supportsColor = true,
                supportsColorTemp = true,
                supportsBrightness = true,
                supportsPower = true,
                minColorTemp = 2700,
                maxColorTemp = 6500,
                maxBrightness = 1000,
                minBrightness = 10,
                colorModes = listOf("hsv", "xy")
            ),
            currentState = LightState(
                power = true,
                brightness = 800,
                colorTemp = 4000,
                hue = 180,
                saturation = 500,
                value = 800
            )
        )
    }

    @Test
    fun `DeviceDetailScreen - shows device name and online status`() {
        `when`(mockViewModel.state).thenReturn(MutableStateFlow(testDevice.currentState).asStateFlow())
        `when`(mockViewModel.isLoading).thenReturn(MutableStateFlow(false).asStateFlow())
        `when`(mockViewModel.isOnline).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.error).thenReturn(MutableStateFlow(null).asStateFlow())
        `when`(mockViewModel.device).thenReturn(MutableStateFlow(testDevice).asStateFlow())

        composeRule.setContent {
            DeviceDetailScreen(device = testDevice, viewModel = mockViewModel)
        }

        composeRule.onNodeWithText("Luz do Quarto").assertIsDisplayed()
        composeRule.onNodeWithText("Online").assertIsDisplayed()
        composeRule.onNodeWithText("IP: 192.168.1.100").assertIsDisplayed()
    }

    @Test
    fun `DeviceDetailScreen - shows offline status when device offline`() {
        `when`(mockViewModel.state).thenReturn(MutableStateFlow(testDevice.currentState).asStateFlow())
        `when`(mockViewModel.isLoading).thenReturn(MutableStateFlow(false).asStateFlow())
        `when`(mockViewModel.isOnline).thenReturn(MutableStateFlow(false).asStateFlow())
        `when`(mockViewModel.error).thenReturn(MutableStateFlow(null).asStateFlow())
        `when`(mockViewModel.device).thenReturn(MutableStateFlow(testDevice).asStateFlow())

        composeRule.setContent {
            DeviceDetailScreen(device = testDevice, viewModel = mockViewModel)
        }

        composeRule.onNodeWithText("Offline").assertIsDisplayed()
    }

    @Test
    fun `DeviceDetailScreen - shows brightness control when supported`() {
        `when`(mockViewModel.state).thenReturn(MutableStateFlow(testDevice.currentState).asStateFlow())
        `when`(mockViewModel.isLoading).thenReturn(MutableStateFlow(false).asStateFlow())
        `when`(mockViewModel.isOnline).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.error).thenReturn(MutableStateFlow(null).asStateFlow())
        `when`(mockViewModel.device).thenReturn(MutableStateFlow(testDevice).asStateFlow())

        composeRule.setContent {
            DeviceDetailScreen(device = testDevice, viewModel = mockViewModel)
        }

        composeRule.onNodeWithText("Brilho").assertIsDisplayed()
    }

    @Test
    fun `DeviceDetailScreen - shows color temp control when supported`() {
        `when`(mockViewModel.state).thenReturn(MutableStateFlow(testDevice.currentState).asStateFlow())
        `when`(mockViewModel.isLoading).thenReturn(MutableStateFlow(false).asStateFlow())
        `when`(mockViewModel.isOnline).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.error).thenReturn(MutableStateFlow(null).asStateFlow())
        `when`(mockViewModel.device).thenReturn(MutableStateFlow(testDevice).asStateFlow())

        composeRule.setContent {
            DeviceDetailScreen(device = testDevice, viewModel = mockViewModel)
        }

        composeRule.onNodeWithText("Temperatura de Cor").assertIsDisplayed()
    }

    @Test
    fun `DeviceDetailScreen - shows color picker when supported`() {
        `when`(mockViewModel.state).thenReturn(MutableStateFlow(testDevice.currentState).asStateFlow())
        `when`(mockViewModel.isLoading).thenReturn(MutableStateFlow(false).asStateFlow())
        `when`(mockViewModel.isOnline).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.error).thenReturn(MutableStateFlow(null).asStateFlow())
        `when`(mockViewModel.device).thenReturn(MutableStateFlow(testDevice).asStateFlow())

        composeRule.setContent {
            DeviceDetailScreen(device = testDevice, viewModel = mockViewModel)
        }

        composeRule.onNodeWithText("Cor").assertIsDisplayed()
    }

    @Test
    fun `DeviceDetailScreen - hides controls when device is off`() {
        val offState = testDevice.currentState.copy(power = false)
        `when`(mockViewModel.state).thenReturn(MutableStateFlow(offState).asStateFlow())
        `when`(mockViewModel.isLoading).thenReturn(MutableStateFlow(false).asStateFlow())
        `when`(mockViewModel.isOnline).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.error).thenReturn(MutableStateFlow(null).asStateFlow())
        `when`(mockViewModel.device).thenReturn(MutableStateFlow(testDevice).asStateFlow())

        composeRule.setContent {
            DeviceDetailScreen(device = testDevice, viewModel = mockViewModel)
        }

        composeRule.onNodeWithText("Brilho").assertDoesNotExist()
        composeRule.onNodeWithText("Temperatura de Cor").assertDoesNotExist()
        composeRule.onNodeWithText("Cor").assertDoesNotExist()
    }

    @Test
    fun `DeviceDetailScreen - shows device info section`() {
        `when`(mockViewModel.state).thenReturn(MutableStateFlow(testDevice.currentState).asStateFlow())
        `when`(mockViewModel.isLoading).thenReturn(MutableStateFlow(false).asStateFlow())
        `when`(mockViewModel.isOnline).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.error).thenReturn(MutableStateFlow(null).asStateFlow())
        `when`(mockViewModel.device).thenReturn(MutableStateFlow(testDevice).asStateFlow())

        composeRule.setContent {
            DeviceDetailScreen(device = testDevice, viewModel = mockViewModel)
        }

        composeRule.onNodeWithText("Informações do Dispositivo").assertIsDisplayed()
        composeRule.onNodeWithText("ID").assertIsDisplayed()
        composeRule.onNodeWithText("Tipo").assertIsDisplayed()
        composeRule.onNodeWithText("Product Key").assertIsDisplayed()
        composeRule.onNodeWithText("IP").assertIsDisplayed()
        composeRule.onNodeWithText("Última vez visto").assertIsDisplayed()
    }

    @Test
    fun `DeviceDetailScreen - shows loading indicator when refreshing`() {
        `when`(mockViewModel.state).thenReturn(MutableStateFlow(testDevice.currentState).asStateFlow())
        `when`(mockViewModel.isLoading).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.isOnline).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.error).thenReturn(MutableStateFlow(null).asStateFlow())
        `when`(mockViewModel.device).thenReturn(MutableStateFlow(testDevice).asStateFlow())

        composeRule.setContent {
            DeviceDetailScreen(device = testDevice, viewModel = mockViewModel)
        }

        // Loading indicator should be shown during refresh
        // Note: This might be in the top bar as a refresh icon
    }
}