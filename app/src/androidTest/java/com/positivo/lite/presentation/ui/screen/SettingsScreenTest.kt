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
import com.positivo.lite.presentation.viewmodel.SettingsViewModel
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.UninstallModules
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.*

@HiltAndroidTest
@UninstallModules(SettingsViewModel::class)
class SettingsScreenTest {

    @get:Rule
    var hiltRule = HiltAndroidRule(this)

    @get:Rule
    var composeRule = createComposeRule()

    private lateinit var mockViewModel: SettingsViewModel

    @Before
    fun setUp() {
        hiltRule.inject()
        mockViewModel = mock(SettingsViewModel::class.java)
    }

    @Test
    fun `SettingsScreen - shows all sections`() {
        `when`(mockViewModel.theme).thenReturn(MutableStateFlow("system").asStateFlow())
        `when`(mockViewModel.language).thenReturn(MutableStateFlow("pt").asStateFlow())
        `when`(mockViewModel.discoveryInterval).thenReturn(MutableStateFlow(300000L).asStateFlow())
        `when`(mockViewModel.autoDiscovery).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.showOffline).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.sortBy).thenReturn(MutableStateFlow("name").asStateFlow())
        `when`(mockViewModel.hapticFeedback).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.animationsEnabled).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.firstRun).thenReturn(MutableStateFlow(false).asStateFlow())
        `when`(mockViewModel.error).thenReturn(MutableStateFlow(null).asStateFlow())

        composeRule.setContent {
            SettingsScreen(viewModel = mockViewModel)
        }

        composeRule.onNodeWithText("Configurações").assertIsDisplayed()
        composeRule.onNodeWithText("Aparência").assertIsDisplayed()
        composeRule.onNodeWithText("Descoberta de Dispositivos").assertIsDisplayed()
        composeRule.onNodeWithText("Interface").assertIsDisplayed()
        composeRule.onNodeWithText("Sobre").assertIsDisplayed()
    }

    @Test
    fun `SettingsScreen - shows theme setting`() {
        `when`(mockViewModel.theme).thenReturn(MutableStateFlow("dark").asStateFlow())
        `when`(mockViewModel.language).thenReturn(MutableStateFlow("pt").asStateFlow())
        `when`(mockViewModel.discoveryInterval).thenReturn(MutableStateFlow(300000L).asStateFlow())
        `when`(mockViewModel.autoDiscovery).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.showOffline).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.sortBy).thenReturn(MutableStateFlow("name").asStateFlow())
        `when`(mockViewModel.hapticFeedback).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.animationsEnabled).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.firstRun).thenReturn(MutableStateFlow(false).asStateFlow())
        `when`(mockViewModel.error).thenReturn(MutableStateFlow(null).asStateFlow())

        composeRule.setContent {
            SettingsScreen(viewModel = mockViewModel)
        }

        composeRule.onNodeWithText("Tema").assertIsDisplayed()
        composeRule.onNodeWithText("Escuro").assertIsDisplayed() // Current selection
    }

    @Test
    fun `SettingsScreen - shows discovery settings`() {
        `when`(mockViewModel.theme).thenReturn(MutableStateFlow("system").asStateFlow())
        `when`(mockViewModel.language).thenReturn(MutableStateFlow("pt").asStateFlow())
        `when`(mockViewModel.discoveryInterval).thenReturn(MutableStateFlow(300000L).asStateFlow())
        `when`(mockViewModel.autoDiscovery).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.showOffline).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.sortBy).thenReturn(MutableStateFlow("name").asStateFlow())
        `when`(mockViewModel.hapticFeedback).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.animationsEnabled).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.firstRun).thenReturn(MutableStateFlow(false).asStateFlow())
        `when`(mockViewModel.error).thenReturn(MutableStateFlow(null).asStateFlow())

        composeRule.setContent {
            SettingsScreen(viewModel = mockViewModel)
        }

        composeRule.onNodeWithText("Descoberta Automática").assertIsDisplayed()
        composeRule.onNodeWithText("Intervalo de Escaneamento").assertIsDisplayed()
        composeRule.onNodeWithText("Mostrar Dispositivos Offline").assertIsDisplayed()
        composeRule.onNodeWithText("Ordenar por").assertIsDisplayed()
    }

    @Test
    fun `SettingsScreen - shows interface settings`() {
        `when`(mockViewModel.theme).thenReturn(MutableStateFlow("system").asStateFlow())
        `when`(mockViewModel.language).thenReturn(MutableStateFlow("pt").asStateFlow())
        `when`(mockViewModel.discoveryInterval).thenReturn(MutableStateFlow(300000L).asStateFlow())
        `when`(mockViewModel.autoDiscovery).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.showOffline).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.sortBy).thenReturn(MutableStateFlow("name").asStateFlow())
        `when`(mockViewModel.hapticFeedback).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.animationsEnabled).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.firstRun).thenReturn(MutableStateFlow(false).asStateFlow())
        `when`(mockViewModel.error).thenReturn(MutableStateFlow(null).asStateFlow())

        composeRule.setContent {
            SettingsScreen(viewModel = mockViewModel)
        }

        composeRule.onNodeWithText("Feedback Tátil").assertIsDisplayed()
        composeRule.onNodeWithText("Animações").assertIsDisplayed()
    }

    @Test
    fun `SettingsScreen - shows about section`() {
        `when`(mockViewModel.theme).thenReturn(MutableStateFlow("system").asStateFlow())
        `when`(mockViewModel.language).thenReturn(MutableStateFlow("pt").asStateFlow())
        `when`(mockViewModel.discoveryInterval).thenReturn(MutableStateFlow(300000L).asStateFlow())
        `when`(mockViewModel.autoDiscovery).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.showOffline).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.sortBy).thenReturn(MutableStateFlow("name").asStateFlow())
        `when`(mockViewModel.hapticFeedback).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.animationsEnabled).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.firstRun).thenReturn(MutableStateFlow(false).asStateFlow())
        `when`(mockViewModel.error).thenReturn(MutableStateFlow(null).asStateFlow())

        composeRule.setContent {
            SettingsScreen(viewModel = mockViewModel)
        }

        composeRule.onNodeWithText("Versão").assertIsDisplayed()
        composeRule.onNodeWithText("1.0.0").assertIsDisplayed()
        composeRule.onNodeWithText("Licenças Open Source").assertIsDisplayed()
        composeRule.onNodeWithText("Privacidade").assertIsDisplayed()
    }

    @Test
    fun `SettingsScreen - shows reset button when not first run`() {
        `when`(mockViewModel.theme).thenReturn(MutableStateFlow("system").asStateFlow())
        `when`(mockViewModel.language).thenReturn(MutableStateFlow("pt").asStateFlow())
        `when`(mockViewModel.discoveryInterval).thenReturn(MutableStateFlow(300000L).asStateFlow())
        `when`(mockViewModel.autoDiscovery).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.showOffline).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.sortBy).thenReturn(MutableStateFlow("name").asStateFlow())
        `when`(mockViewModel.hapticFeedback).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.animationsEnabled).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.firstRun).thenReturn(MutableStateFlow(false).asStateFlow())
        `when`(mockViewModel.error).thenReturn(MutableStateFlow(null).asStateFlow())

        composeRule.setContent {
            SettingsScreen(viewModel = mockViewModel)
        }

        composeRule.onNodeWithText("Resetar App (Apagar todos os dados)").assertIsDisplayed()
    }

    @Test
    fun `SettingsScreen - hides reset button on first run`() {
        `when`(mockViewModel.theme).thenReturn(MutableStateFlow("system").asStateFlow())
        `when`(mockViewModel.language).thenReturn(MutableStateFlow("pt").asStateFlow())
        `when`(mockViewModel.discoveryInterval).thenReturn(MutableStateFlow(300000L).asStateFlow())
        `when`(mockViewModel.autoDiscovery).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.showOffline).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.sortBy).thenReturn(MutableStateFlow("name").asStateFlow())
        `when`(mockViewModel.hapticFeedback).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.animationsEnabled).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.firstRun).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.error).thenReturn(MutableStateFlow(null).asStateFlow())

        composeRule.setContent {
            SettingsScreen(viewModel = mockViewModel)
        }

        composeRule.onNodeWithText("Resetar App (Apagar todos os dados)").assertDoesNotExist()
    }
}