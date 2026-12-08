package com.positivo.lite.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.positivo.lite.domain.model.Device
import com.positivo.lite.domain.model.LightState
import com.positivo.lite.domain.usecase.ControlLightUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DeviceDetailViewModel @Inject constructor(
    private val controlUseCase: ControlLightUseCase
) : ViewModel() {

    private val _device = MutableStateFlow<Device?>(null)
    val device: StateFlow<Device?> = _device

    private val _state = MutableStateFlow<LightState?>(null)
    val state: StateFlow<LightState?> = _state

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _isOnline = MutableStateFlow(false)
    val isOnline: StateFlow<Boolean> = _isOnline

    fun setDevice(device: Device) {
        _device.value = device
        _state.value = device.currentState
        _isOnline.value = device.isOnline
    }

    /**
     * Atualiza estado do dispositivo
     */
    fun refresh() {
        _device.value?.let { device ->
            _isLoading.value = true
            _error.value = null
            viewModelScope.launch {
                val result = controlUseCase.refreshState(device)
                if (result.success) {
                    result.state?.let { _state.value = it }
                    _isOnline.value = true
                } else {
                    _isOnline.value = false
                    _error.value = result.message
                }
                _isLoading.value = false
            }
        }
    }

    /**
     * Liga/Desliga
     */
    fun setPower(on: Boolean) {
        _device.value?.let { device ->
            viewModelScope.launch {
                val result = controlUseCase.setPower(device, on)
                if (result.success) {
                    _state.value = _state.value?.copy(power = on)
                    _isOnline.value = true
                } else {
                    _isOnline.value = false
                    _error.value = result.message
                }
            }
        }
    }

    /**
     * Define brilho (0-1000)
     */
    fun setBrightness(value: Int) {
        _device.value?.let { device ->
            viewModelScope.launch {
                val result = controlUseCase.setBrightness(device, value.coerceIn(0, 1000))
                if (result.success) {
                    _state.value = _state.value?.copy(brightness = value.coerceIn(0, 1000))
                    _isOnline.value = true
                } else {
                    _isOnline.value = false
                    _error.value = result.message
                }
            }
        }
    }

    /**
     * Define temperatura de cor (Kelvin)
     */
    fun setColorTemp(kelvin: Int) {
        _device.value?.let { device ->
            viewModelScope.launch {
                val result = controlUseCase.setColorTemp(device, kelvin.coerceIn(2700, 6500))
                if (result.success) {
                    _state.value = _state.value?.copy(colorTemp = kelvin.coerceIn(2700, 6500))
                    _isOnline.value = true
                } else {
                    _isOnline.value = false
                    _error.value = result.message
                }
            }
        }
    }

    /**
     * Define cor HSV
     */
    fun setColor(hue: Int, saturation: Int, value: Int) {
        _device.value?.let { device ->
            viewModelScope.launch {
                val result = controlUseCase.setColor(
                    device,
                    hue.coerceIn(0, 360),
                    saturation.coerceIn(0, 1000),
                    value.coerceIn(0, 1000)
                )
                if (result.success) {
                    _state.value = _state.value?.copy(
                        hue = hue.coerceIn(0, 360),
                        saturation = saturation.coerceIn(0, 1000),
                        value = value.coerceIn(0, 1000)
                    )
                    _isOnline.value = true
                } else {
                    _isOnline.value = false
                    _error.value = result.message
                }
            }
        }
    }

    /**
     * Ativa cena
     */
    fun setScene(sceneId: String) {
        _device.value?.let { device ->
            viewModelScope.launch {
                val result = controlUseCase.setScene(device, sceneId)
                if (result.success) {
                    _state.value = _state.value?.copy(scene = sceneId)
                    _isOnline.value = true
                } else {
                    _isOnline.value = false
                    _error.value = result.message
                }
            }
        }
    }

    /**
     * Testa conexão
     */
    fun testConnection(): Boolean {
        _device.value?.let { device ->
            viewModelScope.launch {
                _isLoading.value = true
                val success = controlUseCase.testConnection(device)
                _isOnline.value = success
                _error.value = if (success) null else "Dispositivo não responde"
                _isLoading.value = false
            }
        }
        return _isOnline.value
    }
}