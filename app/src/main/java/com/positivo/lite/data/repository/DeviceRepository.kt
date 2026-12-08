package com.positivo.lite.data.repository

import com.positivo.lite.data.local.AppDatabase
import com.positivo.lite.data.local.dao.DeviceDao
import com.positivo.lite.data.local.prefs.AppPreferences
import com.positivo.lite.data.network.discovery.DiscoveryService
import com.positivo.lite.data.network.tuya.TuyaProtocol
import com.positivo.lite.domain.model.Device
import com.positivo.lite.domain.model.DiscoveredDevice
import com.positivo.lite.domain.repository.DeviceRepository as DeviceRepositoryInterface
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeviceRepository @Inject constructor(
    private val deviceDao: DeviceDao,
    private val appPreferences: AppPreferences,
    private val discoveryService: DiscoveryService,
    private val database: AppDatabase
) : DeviceRepositoryInterface {

    override val allDevices: Flow<List<Device>> = deviceDao.getAll()
        .map { entities ->
            entities.map { entity ->
                val localKey = appPreferences.getLocalKey(entity.id) ?: ""
                entity.toDomain(localKey)
            }
        }

    override val onlineDevices: Flow<List<Device>> = allDevices
        .map { it.filter { it.isOnline } }
        .distinctUntilChanged()

    override val offlineDevices: Flow<List<Device>> = allDevices
        .map { it.filter { !it.isOnline } }
        .distinctUntilChanged()

    override suspend fun getDevice(id: String): Device? = withContext(Dispatchers.IO) {
        deviceDao.getById(id)?.let { entity ->
            val localKey = appPreferences.getLocalKey(entity.id) ?: ""
            entity.toDomain(localKey)
        }
    }

    override suspend fun insertDevice(device: Device) = withContext(Dispatchers.IO) {
        database.runTransaction {
            deviceDao.insert(device.toEntity())
            if (device.localKey.isNotEmpty()) {
                appPreferences.saveLocalKey(device.id, device.localKey)
            }
        }
    }

    override suspend fun updateDevice(device: Device) = withContext(Dispatchers.IO) {
        database.runTransaction {
            deviceDao.update(device.toEntity())
            if (device.localKey.isNotEmpty()) {
                appPreferences.saveLocalKey(device.id, device.localKey)
            }
        }
    }

    override suspend fun deleteDevice(id: String) = withContext(Dispatchers.IO) {
        database.runTransaction {
            deviceDao.deleteById(id)
            appPreferences.deleteLocalKey(id)
        }
    }

    override suspend fun updateDeviceState(id: String, isOnline: Boolean, state: com.positivo.lite.domain.model.LightState?) = withContext(Dispatchers.IO) {
        deviceDao.getById(id)?.let { entity ->
            val updated = entity.copy(
                isOnline = isOnline,
                lastSeen = System.currentTimeMillis(),
                brightness = state?.brightness ?: entity.brightness,
                colorTemp = state?.colorTemp ?: entity.colorTemp,
                hue = state?.hue ?: entity.hue,
                saturation = state?.saturation ?: entity.saturation,
                value = state?.value ?: entity.value,
                scene = state?.scene ?: entity.scene
            )
            deviceDao.update(updated)
        }
    }

    override suspend fun updateDeviceIp(id: String, newIp: String) = withContext(Dispatchers.IO) {
        deviceDao.getById(id)?.let { entity ->
            deviceDao.update(entity.copy(ip = newIp, lastSeen = System.currentTimeMillis()))
        }
    }

    override fun discoverDevices(): Flow<List<DiscoveredDevice>> = discoveryService.startDiscovery()

    override suspend fun scanOnce(): List<DiscoveredDevice> = discoveryService.scanNetwork()

    override suspend fun probeDevice(discovered: DiscoveredDevice): Device? = discoveryService.probeDevice(discovered)

    override suspend fun pairDevice(discovered: DiscoveredDevice, localKey: String): Device {
        val device = Device(
            id = discovered.deviceId,
            name = discovered.name,
            ip = discovered.ip,
            localKey = localKey,
            productKey = discovered.productKey,
            type = discovered.type,
            capabilities = discovered.type.defaultCapabilities,
            isOnline = true
        )
        insertDevice(device)
        return device
    }

    override suspend fun testConnection(device: Device): Boolean = withContext(Dispatchers.IO) {
        val protocol = TuyaProtocol(device)
        protocol.handshake()
    }

    override suspend fun refreshDeviceState(device: Device): Device? = withContext(Dispatchers.IO) {
        val protocol = TuyaProtocol(device)
        val state = protocol.queryState()
        state?.let {
            updateDeviceState(device.id, true, it)
            getDevice(device.id)
        }
    }
}