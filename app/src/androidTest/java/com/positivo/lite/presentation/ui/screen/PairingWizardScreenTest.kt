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
import com.positivo.lite.domain.model.DiscoveredDevice
import com.positivo.lite.domain.model.DeviceType
import com.positivo.lite.presentation.viewmodel.PairingWizardViewModel
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.UninstallModules
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.*

@HiltAndroidTest
@UninstallModules(PairingWizardViewModel::class)
class PairingWizardScreenTest {

    @get:Rule
    var hiltRule = HiltAndroidRule(this)

    @get:Rule
    var composeRule = createComposeRule()

    private lateinit var mockViewModel: PairingWizardViewModel
    private lateinit var discoveredDevice: DiscoveredDevice

    @Before
    fun setUp() {
        hiltRule.inject()
        mockViewModel = mock(PairingWizardViewModel::class.java)

        discoveredDevice = DiscoveredDevice(
            ip = "192.168.1.100",
            deviceId = "abcdef1234567890",
            productKey = "smart_lamp_rgbww",
            name = "Nova Lâmpada RGBWW",
            version = "3.3",
            type = DeviceType.LIGHT_RGBWW
        )
    }

    @Test
    fun `PairingWizardScreen - shows mode selection step initially`() {
        `when`(mockViewModel.step).thenReturn(MutableStateFlow(PairingWizardViewModel.PairingStep.SelectMode).asStateFlow())
        `when`(mockViewModel.ssid).thenReturn(MutableStateFlow("").asStateFlow())
        `when`(mockViewModel.password).thenReturn(MutableStateFlow("").asStateFlow())
        `when`(mockViewModel.apSsid).thenReturn(MutableStateFlow("").asStateFlow())
        `when`(mockViewModel.apPassword).thenReturn(MutableStateFlow("").asStateFlow())
        `when`(mockViewModel.progress).thenReturn(MutableStateFlow("").asStateFlow())
        `when`(mockViewModel.result).thenReturn(MutableStateFlow(null).asStateFlow())
        `when`(mockViewModel.error).thenReturn(MutableStateFlow(null).asStateFlow())
        `when`(mockViewModel.discoveredDevice).thenReturn(MutableStateFlow(discoveredDevice).asStateFlow())

        composeRule.setContent {
            PairingWizardScreen(
                discovered = discoveredDevice,
                onPairingComplete = {},
                onCancel = {}
            )
        }

        composeRule.onNodeWithText("Parear Dispositivo").assertIsDisplayed()
        composeRule.onNodeWithText("Nova Lâmpada RGBWW").assertIsDisplayed()
        composeRule.onNodeWithText("IP: 192.168.1.100").assertIsDisplayed()
        composeRule.onNodeWithText("Escolha o método de pareamento").assertIsDisplayed()
        composeRule.onNodeWithText("Modo EZ (SmartConfig)").assertIsDisplayed()
        composeRule.onNodeWithText("Modo AP").assertIsDisplayed()
        composeRule.onNodeWithText("Continuar").assertIsDisplayed()
    }

    @Test
    fun `PairingWizardScreen - shows pairing progress step`() {
        `when`(mockViewModel.step).thenReturn(MutableStateFlow(PairingWizardViewModel.PairingStep.Pairing).asStateFlow())
        `when`(mockViewModel.progress).thenReturn(MutableStateFlow("Enviando credenciais...").asStateFlow())
        `when`(mockViewModel.ssid).thenReturn(MutableStateFlow("").asStateFlow())
        `when`(mockViewModel.password).thenReturn(MutableStateFlow("").asStateFlow())
        `when`(mockViewModel.apSsid).thenReturn(MutableStateFlow("").asStateFlow())
        `when`(mockViewModel.apPassword).thenReturn(MutableStateFlow("").asStateFlow())
        `when`(mockViewModel.result).thenReturn(MutableStateFlow(null).asStateFlow())
        `when`(mockViewModel.error).thenReturn(MutableStateFlow(null).asStateFlow())
        `when`(mockViewModel.discoveredDevice).thenReturn(MutableStateFlow(discoveredDevice).asStateFlow())

        composeRule.setContent {
            PairingWizardScreen(
                discovered = discoveredDevice,
                onPairingComplete = {},
                onCancel = {}
            )
        }

        composeRule.onNodeWithText("Enviando credenciais...").assertIsDisplayed()
    }

    @Test
    fun `PairingWizardScreen - shows success step`() {
        val pairedDevice = com.positivo.lite.domain.model.Device(
            id = "paired-device-1",
            name = "Nova Lâmpada RGBWW",
            type = DeviceType.LIGHT_RGBWW,
            productKey = "smart_lamp_rgbww",
            ip = "192.168.1.100",
            localKey = "0123456789abcdef",
            capabilities = com.positivo.lite.domain.model.DeviceCapabilities(
                supportsColor = true,
                supportsColorTemp = true,
                supportsBrightness = true,
                supportsPower = true,
                minColorTemp = 2700,
                maxColorTemp = 6500
            ),
            currentState = com.positivo.lite.domain.model.LightState()
        )

        val result = PairingWizardViewModel.PairingResult(true, "Sucesso", pairedDevice)

        `when`(mockViewModel.step).thenReturn(MutableStateFlow(PairingWizardViewModel.PairingStep.Success).asStateFlow())
        `when`(mockViewModel.result).thenReturn(MutableStateFlow(result).asStateFlow())
        `when`(mockViewModel.ssid).thenReturn(MutableStateFlow("").asStateFlow())
        `when`(mockViewModel.password).thenReturn(MutableStateFlow("").asStateFlow())
        `when`(mockViewModel.apSsid).thenReturn(MutableStateFlow("").asStateFlow())
        `when`(mockViewModel.apPassword).thenReturn(MutableStateFlow("").asStateFlow())
        `when`(mockViewModel.progress).thenReturn(MutableStateFlow("").asStateFlow())
        `when`(mockViewModel.error).thenReturn(MutableStateFlow(null).asStateFlow())
        `when`(mockViewModel.discoveredDevice).thenReturn(MutableStateFlow(discoveredDevice).asStateFlow())

        composeRule.setContent {
            PairingWizardScreen(
                discovered = discoveredDevice,
                onPairingComplete = {},
                onCancel = {}
            )
        }

        composeRule.onNodeWithText("Pareamento concluído!").assertIsDisplayed()
        composeRule.onNodeWithText("Nova Lâmpada RGBWW foi adicionado com sucesso").assertIsDisplayed()
        composeRule.onNodeWithText("Finalizar").assertIsDisplayed()
    }

    @Test
    fun `PairingWizardScreen - shows error step`() {
        `when`(mockViewModel.step).thenReturn(MutableStateFlow(PairingWizardViewModel.PairingStep.Error).asStateFlow())
        `when`(mockViewModel.error).thenReturn(MutableStateFlow("Timeout ao conectar").asStateFlow())
        `when`(mockViewModel.ssid).thenReturn(MutableStateFlow("").asStateFlow())
        `when`(mockViewModel.password).thenReturn(MutableStateFlow("").asStateFlow())
        `when`(mockViewModel.apSsid).thenReturn(MutableStateFlow("").asStateFlow())
        `when`(mockViewModel.apPassword).thenReturn(MutableStateFlow("").asStateFlow())
        `when`(mockViewModel.progress).thenReturn(MutableStateFlow("").asStateFlow())
        `when`(mockViewModel.result).thenReturn(MutableStateFlow(null).asStateFlow())
        `when`(mockViewModel.discoveredDevice).thenReturn(MutableStateFlow(discoveredDevice).asStateFlow())

        composeRule.setContent {
            PairingWizardScreen(
                discovered = discoveredDevice,
                onPairingComplete = {},
                onCancel = {}
            )
        }

        composeRule.onNodeWithText("Falha no pareamento").assertIsDisplayed()
        composeRule.onNodeWithText("Timeout ao conectar").assertIsDisplayed()
        composeRule.onNodeWithText("Tentar Novamente").assertIsDisplayed()
        composeRule.onNodeWithText("Cancelar").assertIsDisplayed()
    }

    @Test
    fun `PairingWizardScreen - shows device info card`() {
        `when`(mockViewModel.step).thenReturn(MutableStateFlow(PairingWizardViewModel.PairingStep.SelectMode).asStateFlow())
        `when`(mockViewModel.ssid).thenReturn(MutableStateFlow("").asStateFlow())
        `when`(mockViewModel.password).thenReturn(MutableStateFlow("").asStateFlow())
        `when`(mockViewModel.apSsid).thenReturn(MutableStateFlow("").asStateFlow())
        `when`(mockViewModel.apPassword).thenReturn(MutableStateFlow("").asStateFlow())
        `when`(mockViewModel.progress).thenReturn(MutableStateFlow("").asStateFlow())
        `when`(mockViewModel.result).thenReturn(MutableStateFlow(null).asStateFlow())
        `when`(mockViewModel.error).thenReturn(MutableStateFlow(null).asStateFlow())
        `when`(mockViewModel.discoveredDevice).thenReturn(MutableStateFlow(discoveredDevice).asStateFlow())

        composeRule.setContent {
            PairingWizardScreen(
                discovered = discoveredDevice,
                onPairingComplete = {},
                onCancel = {}
            )
        }

        composeRule.onNodeWithText("Nova Lâmpada RGBWW").assertIsDisplayed()
        composeRule.onNodeWithText("ID: abcdef1234567890").assertIsDisplayed()
        composeRule.onNodeWithText("IP: 192.168.1.100").assertIsDisplayed()
    }
}