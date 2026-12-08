package com.positivo.lite.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.positivo.lite.domain.model.DiscoveredDevice
import com.positivo.lite.domain.usecase.PairDeviceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PairingWizardViewModel @Inject constructor(
    private val pairUseCase: PairDeviceUseCase
) : ViewModel() {

    private val _step = MutableStateFlow<PairingStep>(PairingStep.SelectMode)
    val step: StateFlow<PairingStep> = _step

    private val _discoveredDevice = MutableStateFlow<DiscoveredDevice?>(null)
    val discoveredDevice: StateFlow<DiscoveredDevice?> = _discoveredDevice

    private val _ssid = MutableStateFlow<String>("")
    val ssid: StateFlow<String> = _ssid

    private val _password = MutableStateFlow<String>("")
    val password: StateFlow<String> = _password

    private val _apSsid = MutableStateFlow<String>("")
    val apSsid: StateFlow<String> = _apSsid

    private val _apPassword = MutableStateFlow<String>("")
    val apPassword: StateFlow<String> = _apPassword

    private val _progress = MutableStateFlow<String>("")
    val progress: StateFlow<String> = _progress

    private val _result = MutableStateFlow<PairingResult?>(null)
    val result: StateFlow<PairingResult?> = _result

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun setDiscoveredDevice(device: DiscoveredDevice) {
        _discoveredDevice.value = device
        // Preenche SSID atual se disponível
        _ssid.value = getCurrentWifiSsid() ?: ""
    }

    private fun getCurrentWifiSsid(): String? {
        // TODO: Implementar obtenção do SSID atual via WifiManager
        return null
    }

    fun setSsid(ssid: String) { _ssid.value = ssid }
    fun setPassword(password: String) { _password.value = password }
    fun setApSsid(ssid: String) { _apSsid.value = ssid }
    fun setApPassword(password: String) { _apPassword.value = password }

    fun startSmartConfig() {
        _discoveredDevice.value?.let { device ->
            _step.value = PairingStep.Pairing
            _progress.value = "Preparando..."
            _error.value = null
            _result.value = null

            viewModelScope.launch {
                val result = pairUseCase.pairWithSmartConfig(
                    device,
                    _ssid.value,
                    _password.value
                ) { progress ->
                    _progress.value = progress
                }

                _result.value = PairingResult(result.success, result.message, result.device)
                if (result.success) {
                    _step.value = PairingStep.Success
                } else {
                    _step.value = PairingStep.Error
                    _error.value = result.message
                }
            }
        }
    }

    fun startApMode() {
        _discoveredDevice.value?.let { device ->
            _step.value = PairingStep.Pairing
            _progress.value = "Conectando ao hotspot..."
            _error.value = null
            _result.value = null

            viewModelScope.launch {
                val result = pairUseCase.pairWithApMode(
                    device,
                    _ssid.value,
                    _password.value,
                    _apSsid.value,
                    _apPassword.value.ifBlank { null }
                ) { progress ->
                    _progress.value = progress
                }

                _result.value = PairingResult(result.success, result.message, result.device)
                if (result.success) {
                    _step.value = PairingStep.Success
                } else {
                    _step.value = PairingStep.Error
                    _error.value = result.message
                }
            }
        }
    }

    fun reset() {
        _step.value = PairingStep.SelectMode
        _progress.value = ""
        _result.value = null
        _error.value = null
    }

    sealed interface PairingStep {
        object SelectMode : PairingStep
        object EnterCredentials : PairingStep
        object Pairing : PairingStep
        object Success : PairingStep
        object Error : PairingStep
    }

    data class PairingResult(
        val success: Boolean,
        val message: String,
        val device: com.positivo.lite.domain.model.Device?
    )
}