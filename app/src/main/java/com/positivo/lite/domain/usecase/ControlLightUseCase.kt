package com.positivo.lite.domain.usecase

import com.positivo.lite.data.network.tuya.TuyaProtocol
import com.positivo.lite.domain.model.Device
import com.positivo.lite.domain.model.LightState
import com.positivo.lite.domain.repository.DeviceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ControlLightUseCase @Inject constructor(
    private val deviceRepository: DeviceRepository
) {
    /**
     * Liga/Desliga a luz
     */
    suspend fun setPower(device: Device, on: Boolean): ControlResult = withContext(Dispatchers.IO) {
        val protocol = TuyaProtocol(device)
        val success = protocol.setPower(on)
        if (success) {
            val newState = device.currentState.copy(power = on)
            deviceRepository.updateDeviceState(device.id, true, newState)
            ControlResult(true, if (on) "Luz ligada" else "Luz desligada")
        } else {
            deviceRepository.updateDeviceState(device.id, false, null)
            ControlResult(false, "Falha ao alterar estado")
        }
    }

    /**
     * Define brilho (0-1000)
     */
    suspend fun setBrightness(device: Device, brightness: Int): ControlResult = withContext(Dispatchers.IO) {
        val protocol = TuyaProtocol(device)
        val success = protocol.setBrightness(brightness.coerceIn(0, 1000))
        if (success) {
            val newState = device.currentState.copy(brightness = brightness.coerceIn(0, 1000))
            deviceRepository.updateDeviceState(device.id, true, newState)
            ControlResult(true, "Brilho alterado")
        } else {
            deviceRepository.updateDeviceState(device.id, false, null)
            ControlResult(false, "Falha ao alterar brilho")
        }
    }

    /**
     * Define temperatura de cor (em Kelvin, convertido para escala Tuya 0-1000)
     */
    suspend fun setColorTemp(device: Device, kelvin: Int): ControlResult = withContext(Dispatchers.IO) {
        val protocol = TuyaProtocol(device)
        val success = protocol.setColorTemp(LightState.kelvinToTuya(kelvin))
        if (success) {
            val newState = device.currentState.copy(colorTemp = kelvin.coerceIn(2700, 6500))
            deviceRepository.updateDeviceState(device.id, true, newState)
            ControlResult(true, "Temperatura de cor alterada")
        } else {
            deviceRepository.updateDeviceState(device.id, false, null)
            ControlResult(false, "Falha ao alterar temperatura")
        }
    }

    /**
     * Define cor HSV
     * hue: 0-360, saturation: 0-1000, value: 0-1000
     */
    suspend fun setColor(device: Device, hue: Int, saturation: Int, value: Int): ControlResult = withContext(Dispatchers.IO) {
        val protocol = TuyaProtocol(device)
        val success = protocol.setColor(
            hue.coerceIn(0, 360),
            saturation.coerceIn(0, 1000),
            value.coerceIn(0, 1000)
        )
        if (success) {
            val newState = device.currentState.copy(
                hue = hue.coerceIn(0, 360),
                saturation = saturation.coerceIn(0, 1000),
                value = value.coerceIn(0, 1000)
            )
            deviceRepository.updateDeviceState(device.id, true, newState)
            ControlResult(true, "Cor alterada")
        } else {
            deviceRepository.updateDeviceState(device.id, false, null)
            ControlResult(false, "Falha ao alterar cor")
        }
    }

    /**
     * Ativa uma cena pré-definida
     */
    suspend fun setScene(device: Device, sceneId: String): ControlResult = withContext(Dispatchers.IO) {
        val protocol = TuyaProtocol(device)
        val success = protocol.setScene(sceneId)
        if (success) {
            val newState = device.currentState.copy(scene = sceneId)
            deviceRepository.updateDeviceState(device.id, true, newState)
            ControlResult(true, "Cena ativada")
        } else {
            deviceRepository.updateDeviceState(device.id, false, null)
            ControlResult(false, "Falha ao ativar cena")
        }
    }

    /**
     * Atualiza estado completo do dispositivo
     */
    suspend fun refreshState(device: Device): ControlResult = withContext(Dispatchers.IO) {
        val protocol = TuyaProtocol(device)
        val state = protocol.queryState()
        if (state != null) {
            deviceRepository.updateDeviceState(device.id, true, state)
            ControlResult(true, "Estado atualizado", state)
        } else {
            deviceRepository.updateDeviceState(device.id, false, null)
            ControlResult(false, "Falha ao obter estado")
        }
    }

    /**
     * Testa conexão com o dispositivo
     */
    suspend fun testConnection(device: Device): Boolean = withContext(Dispatchers.IO) {
        val protocol = TuyaProtocol(device)
        protocol.handshake()
    }
}

data class ControlResult(
    val success: Boolean,
    val message: String,
    val state: LightState? = null
)