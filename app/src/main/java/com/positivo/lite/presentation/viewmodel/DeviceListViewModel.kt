package com.positivo.lite.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.positivo.lite.domain.model.Device
import com.positivo.lite.domain.model.DiscoveredDevice
import com.positivo.lite.domain.usecase.ControlLightUseCase
import com.positivo.lite.domain.usecase.DiscoverDevicesUseCase
import com.positivo.lite.domain.usecase.PairDeviceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DeviceListViewModel @Inject constructor(
    private val discoverUseCase: DiscoverDevicesUseCase,
    private val pairUseCase: PairDeviceUseCase,
    private val controlUseCase: ControlLightUseCase
) : ViewModel() {

    // Estados
    private val _devices = MutableStateFlow<List<Device>>(emptyList())
    val devices: StateFlow<List<Device>> = _devices

    private val _discoveredDevices = MutableStateFlow<List<DiscoveredDevice>>(emptyList())
    val discoveredDevices: StateFlow<List<DiscoveredDevice>> = _discoveredDevices

    private val _isDiscovering = MutableStateFlow(false)
    val isDiscovering: StateFlow<Boolean> = _isDiscovering

    private val _pairingState = MutableStateFlow<PairingState>(PairingState.Idle)
    val pairingState: StateFlow<PairingState> = _pairingState

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private var discoverJob: kotlinx.coroutines.Job? = null

    init {
        // Observa dispositivos do repositório
        viewModelScope.launch {
            discoverUseCase.discover().collect { discovered ->
                _discoveredDevices.value = discovered
            }
        }
    }

    /**
     * Inicia descoberta contínua
     */
    fun startDiscovery() {
        _isDiscovering.value = true
        _error.value = null
    }

    /**
     * Para descoberta
     */
    fun stopDiscovery() {
        _isDiscovering.value = false
        discoverJob?.cancel()
    }

    /**
     * Escaneia uma vez
     */
    fun scanOnce() {
        viewModelScope.launch {
            _isDiscovering.value = true
            _error.value = null
            try {
                val discovered = discoverUseCase.scanOnce()
                _discoveredDevices.value = discovered
            } catch (e: Exception) {
                _error.value = "Erro ao escanear: ${e.message}"
            } finally {
                _isDiscovering.value = false
            }
        }
    }

    /**
     * Pareia dispositivo via SmartConfig (EZ Mode)
     */
    fun pairWithSmartConfig(
        discovered: DiscoveredDevice,
        ssid: String,
        password: String
    ) {
        _pairingState.value = PairingState.Pairing("Iniciando pareamento...")
        viewModelScope.launch {
            val result = pairUseCase.pairWithSmartConfig(discovered, ssid, password) { progress ->
                _pairingState.value = PairingState.Pairing(progress)
            }

            if (result.success) {
                _pairingState.value = PairingState.Success(result.device!!)
                _error.value = null
            } else {
                _pairingState.value = PairingState.Error(result.message)
                _error.value = result.message
            }
        }
    }

    /**
     * Pareia dispositivo via AP Mode
     */
    fun pairWithApMode(
        discovered: DiscoveredDevice,
        ssid: String,
        password: String,
        apSsid: String,
        apPassword: String?
    ) {
        _pairingState.value = PairingState.Pairing("Conectando ao hotspot...")
        viewModelScope.launch {
            val result = pairUseCase.pairWithApMode(discovered, ssid, password, apSsid, apPassword) { progress ->
                _pairingState.value = PairingState.Pairing(progress)
            }

            if (result.success) {
                _pairingState.value = PairingState.Success(result.device!!)
                _error.value = null
            } else {
                _pairingState.value = PairingState.Error(result.message)
                _error.value = result.message
            }
        }
    }

    /**
     * Liga/Desliga dispositivo
     */
    fun togglePower(device: Device) {
        viewModelScope.launch {
            val result = controlUseCase.setPower(device, !device.currentState.power)
            if (!result.success) {
                _error.value = result.message
            }
        }
    }

    /**
     * Remove dispositivo
     */
    fun removeDevice(device: Device) {
        viewModelScope.launch {
            // TODO: Implementar remoção via repository
        }
    }

    sealed interface PairingState {
        data class Idle : PairingState
        data class Pairing(val message: String) : PairingState
        data class Success(val device: Device) : PairingState
        data class Error(val message: String) : PairingState
    }
}