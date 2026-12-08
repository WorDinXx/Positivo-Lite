package com.positivo.lite.domain.usecase

import com.positivo.lite.data.network.tuya.PairingProtocol
import com.positivo.lite.data.network.tuya.PairingResult
import com.positivo.lite.domain.model.DiscoveredDevice
import com.positivo.lite.domain.repository.DeviceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class PairDeviceUseCase @Inject constructor(
    private val deviceRepository: DeviceRepository,
    private val pairingProtocol: PairingProtocol
) {
    operator fun invoke(
        discovered: DiscoveredDevice,
        ssid: String,
        password: String,
        onProgress: (String) -> Unit
    ) = PairDeviceResult(
        success = false,
        message = "",
        device = null
    )

    /**
     * Pareamento via SmartConfig (EZ Mode)
     */
    suspend fun pairWithSmartConfig(
        discovered: DiscoveredDevice,
        ssid: String,
        password: String,
        onProgress: (String) -> Unit
    ): PairDeviceResult = withContext(Dispatchers.IO) {
        val result = pairingProtocol.smartConfig(ssid, password, onProgress)
        if (result.success) {
            val device = deviceRepository.pairDevice(discovered, result.localKey!!)
            PairDeviceResult(true, "Pareamento realizado com sucesso!", device)
        } else {
            PairDeviceResult(false, result.message, null)
        }
    }

    /**
     * Pareamento via AP Mode
     */
    suspend fun pairWithApMode(
        discovered: DiscoveredDevice,
        ssid: String,
        password: String,
        apSsid: String,
        apPassword: String?,
        onProgress: (String) -> Unit
    ): PairDeviceResult = withContext(Dispatchers.IO) {
        val result = pairingProtocol.apMode(ssid, password, apSsid, apPassword, onProgress)
        if (result.success) {
            val device = deviceRepository.pairDevice(discovered, result.localKey!!)
            PairDeviceResult(true, "Pareamento realizado com sucesso!", device)
        } else {
            PairDeviceResult(false, result.message, null)
        }
    }
}

data class PairDeviceResult(
    val success: Boolean,
    val message: String,
    val device: com.positivo.lite.domain.model.Device?
)