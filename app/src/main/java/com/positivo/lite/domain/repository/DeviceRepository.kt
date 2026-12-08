package com.positivo.lite.domain.repository

import com.positivo.lite.domain.model.Device
import com.positivo.lite.domain.model.DiscoveredDevice
import com.positivo.lite.domain.model.LightState
import kotlinx.coroutines.flow.Flow

interface DeviceRepository {
    val allDevices: Flow<List<Device>>
    val onlineDevices: Flow<List<Device>>
    val offlineDevices: Flow<List<Device>>

    suspend fun getDevice(id: String): Device?
    suspend fun insertDevice(device: Device)
    suspend fun updateDevice(device: Device)
    suspend fun deleteDevice(id: String)
    suspend fun updateDeviceState(id: String, isOnline: Boolean, state: LightState?)
    suspend fun updateDeviceIp(id: String, newIp: String)

    fun discoverDevices(): Flow<List<DiscoveredDevice>>
    suspend fun scanOnce(): List<DiscoveredDevice>
    suspend fun probeDevice(discovered: DiscoveredDevice): Device?
    suspend fun pairDevice(discovered: DiscoveredDevice, localKey: String): Device
    suspend fun testConnection(device: Device): Boolean
    suspend fun refreshDeviceState(device: Device): Device?
}