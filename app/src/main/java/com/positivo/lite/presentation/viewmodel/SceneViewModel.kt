package com.positivo.lite.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.positivo.lite.data.network.tuya.TuyaProtocol
import com.positivo.lite.domain.model.Scene
import com.positivo.lite.domain.repository.SceneRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SceneViewModel @Inject constructor(
    private val sceneRepository: SceneRepository,
    @TuyaProtocolQual private val tuyaProtocol: TuyaProtocol
) : ViewModel() {

    private val _scenes = MutableStateFlow<List<Scene>>(emptyList())
    val scenes: StateFlow<List<Scene>> = _scenes

    private val _customScenes = MutableStateFlow<List<Scene>>(emptyList())
    val customScenes: StateFlow<List<Scene>> = _customScenes

    private val _builtInScenes = MutableStateFlow<List<Scene>>(emptyList())
    val builtInScenes: StateFlow<List<Scene>> = _builtInScenes

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _selectedScene = MutableStateFlow<Scene?>(null)
    val selectedScene: StateFlow<Scene?> = _selectedScene

    init {
        loadScenes()
    }

    private fun loadScenes() {
        viewModelScope.launch {
            _isLoading.value = true
            sceneRepository.initializeBuiltInScenes()

            sceneRepository.allScenes.collect { all ->
                _scenes.value = all
            }

            sceneRepository.customScenes.collect { custom ->
                _customScenes.value = custom
            }

            sceneRepository.builtInScenes.collect { builtIn ->
                _builtInScenes.value = builtIn
            }

            _isLoading.value = false
        }
    }

    fun selectScene(scene: Scene) {
        _selectedScene.value = scene
    }

    fun createCustomScene(name: String, icon: String, color: Int, devices: List<Scene.DeviceState>): Scene {
        val scene = Scene(
            name = name,
            icon = icon,
            color = color,
            devices = devices,
            isBuiltIn = false
        )
        viewModelScope.launch {
            sceneRepository.insertScene(scene)
        }
        return scene
    }

    fun updateScene(scene: Scene) {
        viewModelScope.launch {
            sceneRepository.updateScene(scene)
        }
    }

    fun deleteScene(id: Long) {
        viewModelScope.launch {
            sceneRepository.deleteScene(id)
        }
    }

    fun deleteCustomScene(scene: Scene) {
        if (!scene.isBuiltIn) {
            deleteScene(scene.id)
        }
    }

    fun activateScene(scene: Scene): Boolean {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Envia comando para cada dispositivo da cena
                for (deviceState in scene.devices) {
                    when (deviceState.type) {
                        is com.positivo.lite.domain.model.DeviceType.LIGHT_WHITE, is com.positivo.lite.domain.model.DeviceType.LIGHT_RGB, is com.positivo.lite.domain.model.DeviceType.LIGHT_RGBWW -> {
                            val light = deviceState.device as? com.positivo.lite.domain.model.Light
                            if (light != null && light.localKey != null) {
                                // Usa o TuyaProtocol para controlar a lâmpada
                                tuyaProtocol.setPower(true)
                            }
                        }
                        is com.positivo.lite.domain.model.DeviceType.PLUG -> {
                            // Similar para plugs - enviaria comando Tuya para o plug
                        }
                        else -> {}
                    }
                }
                _isLoading.value = false
            } catch (e: Exception) {
                _error.value = e.message
                _isLoading.value = false
            }
        }
        // Retorna true imediatamente, a ativação é feita assincronamente
        return true
    }
}