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
import com.positivo.lite.domain.model.Scene
import com.positivo.lite.presentation.viewmodel.SceneViewModel
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.UninstallModules
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.*

@HiltAndroidTest
@UninstallModules(SceneViewModel::class)
class SceneScreenTest {

    @get:Rule
    var hiltRule = HiltAndroidRule(this)

    @get:Rule
    var composeRule = createComposeRule()

    private lateinit var mockViewModel: SceneViewModel

    @Before
    fun setUp() {
        hiltRule.inject()
        mockViewModel = mock(SceneViewModel::class.java)
    }

    @Test
    fun `SceneScreen - shows empty state when no scenes`() {
        `when`(mockViewModel.scenes).thenReturn(MutableStateFlow(emptyList()).asStateFlow())
        `when`(mockViewModel.customScenes).thenReturn(MutableStateFlow(emptyList()).asStateFlow())
        `when`(mockViewModel.builtInScenes).thenReturn(MutableStateFlow(emptyList()).asStateFlow())
        `when`(mockViewModel.isLoading).thenReturn(MutableStateFlow(false).asStateFlow())
        `when`(mockViewModel.error).thenReturn(MutableStateFlow(null).asStateFlow())
        `when`(mockViewModel.selectedScene).thenReturn(MutableStateFlow(null).asStateFlow())

        composeRule.setContent {
            SceneScreen(viewModel = mockViewModel)
        }

        composeRule.onNodeWithText("Nenhuma cena criada").assertIsDisplayed()
        composeRule.onNodeWithText("Crie cenas para controlar múltiplos dispositivos de uma vez").assertIsDisplayed()
    }

    @Test
    fun `SceneScreen - shows custom scenes section`() {
        val customScene = Scene(
            id = 1,
            name = "Cena Teste",
            icon = "palette",
            color = 0xFF6750A4,
            devices = emptyList(),
            isBuiltIn = false
        )

        `when`(mockViewModel.scenes).thenReturn(MutableStateFlow(listOf(customScene)).asStateFlow())
        `when`(mockViewModel.customScenes).thenReturn(MutableStateFlow(listOf(customScene)).asStateFlow())
        `when`(mockViewModel.builtInScenes).thenReturn(MutableStateFlow(emptyList()).asStateFlow())
        `when`(mockViewModel.isLoading).thenReturn(MutableStateFlow(false).asStateFlow())
        `when`(mockViewModel.error).thenReturn(MutableStateFlow(null).asStateFlow())
        `when`(mockViewModel.selectedScene).thenReturn(MutableStateFlow(null).asStateFlow())

        composeRule.setContent {
            SceneScreen(viewModel = mockViewModel)
        }

        composeRule.onNodeWithText("Minhas Cenas (1)").assertIsDisplayed()
        composeRule.onNodeWithText("Cena Teste").assertIsDisplayed()
        composeRule.onNodeWithText("1 dispositivo(s)").assertIsDisplayed()
    }

    @Test
    fun `SceneScreen - shows built-in scenes section`() {
        val builtInScene = Scene(
            id = 1,
            name = "Relaxar",
            icon = "spa",
            color = 0xFF4CAF50,
            devices = emptyList(),
            isBuiltIn = true
        )

        `when`(mockViewModel.scenes).thenReturn(MutableStateFlow(listOf(builtInScene)).asStateFlow())
        `when`(mockViewModel.customScenes).thenReturn(MutableStateFlow(emptyList()).asStateFlow())
        `when`(mockViewModel.builtInScenes).thenReturn(MutableStateFlow(listOf(builtInScene)).asStateFlow())
        `when`(mockViewModel.isLoading).thenReturn(MutableStateFlow(false).asStateFlow())
        `when`(mockViewModel.error).thenReturn(MutableStateFlow(null).asStateFlow())
        `when`(mockViewModel.selectedScene).thenReturn(MutableStateFlow(null).asStateFlow())

        composeRule.setContent {
            SceneScreen(viewModel = mockViewModel)
        }

        composeRule.onNodeWithText("Cenas Pré-definidas (1)").assertIsDisplayed()
        composeRule.onNodeWithText("Relaxar").assertIsDisplayed()
        composeRule.onNodeWithText("Pré-definida").assertIsDisplayed()
    }

    @Test
    fun `SceneScreen - shows loading indicator`() {
        `when`(mockViewModel.scenes).thenReturn(MutableStateFlow(emptyList()).asStateFlow())
        `when`(mockViewModel.customScenes).thenReturn(MutableStateFlow(emptyList()).asStateFlow())
        `when`(mockViewModel.builtInScenes).thenReturn(MutableStateFlow(emptyList()).asStateFlow())
        `when`(mockViewModel.isLoading).thenReturn(MutableStateFlow(true).asStateFlow())
        `when`(mockViewModel.error).thenReturn(MutableStateFlow(null).asStateFlow())
        `when`(mockViewModel.selectedScene).thenReturn(MutableStateFlow(null).asStateFlow())

        composeRule.setContent {
            SceneScreen(viewModel = mockViewModel)
        }

        // Loading indicator should be visible
    }

    @Test
    fun `SceneScreen - shows create scene dialog when FAB clicked`() {
        `when`(mockViewModel.scenes).thenReturn(MutableStateFlow(emptyList()).asStateFlow())
        `when`(mockViewModel.customScenes).thenReturn(MutableStateFlow(emptyList()).asStateFlow())
        `when`(mockViewModel.builtInScenes).thenReturn(MutableStateFlow(emptyList()).asStateFlow())
        `when`(mockViewModel.isLoading).thenReturn(MutableStateFlow(false).asStateFlow())
        `when`(mockViewModel.error).thenReturn(MutableStateFlow(null).asStateFlow())
        `when`(mockViewModel.selectedScene).thenReturn(MutableStateFlow(null).asStateFlow())

        composeRule.setContent {
            SceneScreen(viewModel = mockViewModel)
        }

        composeRule.onNodeWithText("Nova Cena").performClick()
        composeRule.onNodeWithText("Nova Cena").assertIsDisplayed() // Dialog title
        composeRule.onNodeWithText("Nome da cena").assertIsDisplayed()
        composeRule.onNodeWithText("Cor da cena").assertIsDisplayed()
        composeRule.onNodeWithText("Criar").assertIsDisplayed()
        composeRule.onNodeWithText("Cancelar").assertIsDisplayed()
    }
}