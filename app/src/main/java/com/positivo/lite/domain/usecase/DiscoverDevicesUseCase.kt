package com.positivo.lite.domain.usecase

import com.positivo.lite.domain.model.DiscoveredDevice
import com.positivo.lite.domain.model.Device
import com.positivo.lite.domain.repository.DeviceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject

class DiscoverDevicesUseCase @Inject constructor(
    private val deviceRepository: DeviceRepository
) {
    /**
     * Inicia descoberta contínua
     */
    fun discover(): Flow<List<DiscoveredDevice>> = deviceRepository.discoverDevices()

    /**
     * Escaneia uma vez
     */
    suspend fun scanOnce(): List<DiscoveredDevice> = withContext(Dispatchers.IO) {
        deviceRepository.scanOnce()
    }

    /**
     * Tenta obter info completa de um dispositivo descoberto
     */
    suspend fun probe(discovered: DiscoveredDevice): Device? = withContext(Dispatchers.IO) {
        deviceRepository.probeDevice(discovered)
    }

    /**
     * Atualiza estado de todos os dispositivos conhecidos
     */
    suspend fun refreshAllStates(): List<Device> = withContext(Dispatchers.IO) {
        val devices = deviceRepository.allDevices.first()
        val updated = mutableListOf<Device>()

        devices.forEach { device ->
            val refreshed = deviceRepository.refreshDeviceState(device)
            refreshed?.let { updated.add(it) }
        }

        updated
    }
}