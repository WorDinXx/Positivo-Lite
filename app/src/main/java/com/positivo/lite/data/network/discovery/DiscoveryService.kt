package com.positivo.lite.data.network.discovery

import android.content.Context
import android.net.wifi.WifiManager
import com.positivo.lite.data.network.tuya.TuyaProtocol
import com.positivo.lite.domain.model.Device
import com.positivo.lite.domain.model.DeviceType
import com.positivo.lite.domain.model.DiscoveredDevice
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.NetworkInterface
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DiscoveryService @Inject constructor(
    private val context: Context
) {
    private val scope = CoroutineScope(Dispatchers.IO)

    companion object {
        const val TUYA_DISCOVERY_PORT = 6667
        const val TUYA_COMMAND_PORT = 6668
        const val DISCOVERY_TIMEOUT_MS = 5000
        const val SCAN_INTERVAL_MS = 300000 // 5 minutos
    }

    /**
     * Inicia descoberta contínua de dispositivos Tuya na rede local
     * Retorna um canal que emite dispositivos descobertos
     */
    fun startDiscovery(): ReceiveChannel<DiscoveredDevice> = Channel(Channel.UNLIMITED).apply {
        scope.launch {
            while (isActive) {
                try {
                    scanNetwork().forEach { device ->
                        trySend(device)
                    }
                } catch (e: Exception) {
                    // Log erro mas continua
                }
                delay(SCAN_INTERVAL_MS)
            }
        }
    }

    /**
     * Escaneia a rede local uma vez e retorna dispositivos encontrados
     */
    suspend fun scanNetwork(): List<DiscoveredDevice> = withContext(Dispatchers.IO) {
        val devices = mutableMapOf<String, DiscoveredDevice>()

        // 1. UDP Broadcast Discovery (Tuya)
        discoverViaUdpBroadcast(devices)

        // 2. mDNS Discovery (opcional - Tuya não usa mDNS padrão)
        // discoverViaMdns(devices)

        // 3. SSDP Discovery (para dispositivos compatíveis)
        discoverViaSsdp(devices)

        devices.values.toList()
    }

    /**
     * Descoberta via UDP Broadcast (protocolo Tuya)
     * Envia pacote de descoberta na porta 6667 e aguarda respostas
     */
    private fun discoverViaUdpBroadcast(devices: MutableMap<String, DiscoveredDevice>) {
        val socket = DatagramSocket()
        socket.setBroadcast(true)
        socket.soTimeout = DISCOVERY_TIMEOUT_MS

        try {
            // Pacote de descoberta Tuya
            val payload = buildDiscoveryPacket()
            val broadcastAddr = InetAddress.getByName("255.255.255.255")
            val packet = DatagramPacket(payload, payload.size, broadcastAddr, TUYA_DISCOVERY_PORT)

            // Envia 3 vezes para garantir
            repeat(3) {
                socket.send(packet)
                Thread.sleep(100)
            }

            // Aguarda respostas
            val buffer = ByteArray(2048)
            val responsePacket = DatagramPacket(buffer, buffer.size)
            val endTime = System.currentTimeMillis() + DISCOVERY_TIMEOUT_MS

            while (System.currentTimeMillis() < endTime) {
                try {
                    socket.soTimeout = (endTime - System.currentTimeMillis()).toInt()
                    socket.receive(responsePacket)

                    val response = buffer.copyOfRange(0, responsePacket.length)
                    parseDiscoveryResponse(response, responsePacket.address.hostAddress)
                        ?.let { devices[it.ip] = it }
                } catch (e: java.net.SocketTimeoutException) {
                    break
                }
            }
        } finally {
            socket.close()
        }
    }

    /**
     * Constrói pacote de descoberta Tuya
     */
    private fun buildDiscoveryPacket(): ByteArray {
        // Tuya discovery packet: prefix + command + payload
        val buffer = java.nio.ByteBuffer.allocate(32).order(java.nio.ByteOrder.LITTLE_ENDIAN)
        buffer.putInt(0x000055AA) // Prefix
        buffer.putInt(0x0000)     // Command: Discovery
        buffer.putInt(0x0018)     // Length
        buffer.putInt(0)          // Sequence
        buffer.putInt(0)          // Flags
        buffer.putInt(0)          // Reserved
        // Payload vazio para descoberta
        buffer.putInt(0x0000AA55) // Suffix
        return buffer.array()
    }

    /**
     * Parseia resposta de descoberta
     */
    private fun parseDiscoveryResponse(data: ByteArray, ip: String): DiscoveredDevice? {
        if (data.size < 20) return null

        val buffer = java.nio.ByteBuffer.wrap(data).order(java.nio.ByteOrder.LITTLE_ENDIAN)
        val prefix = buffer.getInt()
        if (prefix != 0x000055AA) return null

        val command = buffer.getInt()
        val length = buffer.getInt()
        buffer.getInt() // sequence
        buffer.getInt() // flags
        buffer.getInt() // reserved

        val payloadSize = length - 16
        if (payloadSize <= 0) return null

        val payload = ByteArray(payloadSize)
        buffer.get(payload)

        // Tenta decodificar JSON do payload
        return try {
            val jsonStr = String(payload)
            val json = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }
            val map = json.decodeFromString<Map<String, Any>>(jsonStr)

            val deviceId = map["deviceId"] as? String ?: map["gwId"] as? String ?: ""
            val productKey = map["productKey"] as? String ?: map["productId"] as? String ?: ""
            val localKey = map["localKey"] as? String ?: ""
            val name = map["name"] as? String ?: "Dispositivo $deviceId"
            val version = map["version"] as? String ?: "3.3"

            if (deviceId.isEmpty()) return null

            // Determina tipo pelo productKey
            val type = when {
                productKey.contains("light", true) || productKey.contains("bulb", true) -> DeviceType.LIGHT
                productKey.contains("plug", true) || productKey.contains("outlet", true) -> DeviceType.PLUG
                productKey.contains("switch", true) -> DeviceType.SWITCH
                else -> DeviceType.LIGHT
            }

            DiscoveredDevice(
                ip = ip,
                deviceId = deviceId,
                productKey = productKey,
                name = name,
                version = version,
                type = type,
                localKey = localKey,
                rssi = 0 // Não disponível via UDP
            )
        } catch (e: Exception) {
            // Se não conseguir parsear JSON, tenta extrair info básica
            null
        }
    }

    /**
     * Descoberta via SSDP (Simple Service Discovery Protocol)
     */
    private fun discoverViaSsdp(devices: MutableMap<String, DiscoveredDevice>) {
        val socket = DatagramSocket()
        socket.soTimeout = 3000
        socket.setBroadcast(true)

        try {
            val ssdpRequest = """
                M-SEARCH * HTTP/1.1\r
                HOST: 239.255.255.250:1900\r
                MAN: "ssdp:discover"\r
                MX: 3\r
                ST: urn:tuya-com:device:*:*\r
                \r
            """.trimIndent().toByteArray()

            val broadcastAddr = InetAddress.getByName("239.255.255.250")
            val packet = DatagramPacket(ssdpRequest, ssdpRequest.size, broadcastAddr, 1900)

            repeat(2) {
                socket.send(packet)
                Thread.sleep(200)
            }

            val buffer = ByteArray(2048)
            val responsePacket = DatagramPacket(buffer, buffer.size)
            val endTime = System.currentTimeMillis() + 5000

            while (System.currentTimeMillis() < endTime) {
                try {
                    socket.soTimeout = (endTime - System.currentTimeMillis()).toInt()
                    socket.receive(responsePacket)

                    val response = String(buffer, 0, responsePacket.length)
                    parseSsdpResponse(response, responsePacket.address.hostAddress)
                        ?.let { devices[it.ip] = it }
                } catch (e: java.net.SocketTimeoutException) {
                    break
                }
            }
        } finally {
            socket.close()
        }
    }

    private fun parseSsdpResponse(response: String, ip: String): DiscoveredDevice? {
        // Parse SSDP response headers
        val lines = response.lines().toList()
        val headers = mutableMapOf<String, String>()

        lines.forEach { line ->
            val parts = line.split(":", limit = 2)
            if (parts.size == 2) {
                headers[parts[0].lowercase().trim()] = parts[1].trim()
            }
        }

        val usn = headers["usn"] ?: ""
        val location = headers["location"] ?: ""
        val server = headers["server"] ?: ""

        // Extrai deviceId do USN
        val deviceId = usn.takeAfterLast(":").takeBefore("::")

        return if (deviceId.isNotEmpty()) {
            DiscoveredDevice(
                ip = ip,
                deviceId = deviceId,
                productKey = "",
                name = "Dispositivo Tuya ($deviceId)",
                version = "3.3",
                type = DeviceType.LIGHT,
                localKey = "",
                rssi = 0
            )
        } else null
    }

    /**
     * Obtém IP local do dispositivo
     */
    private fun getLocalIp(): String? {
        val wifiManager = context.getSystemService(Context.WIFI_SERVICE) as WifiManager
        val ipAddress = wifiManager.connectionInfo.ipAddress
        return if (ipAddress != 0) {
            String.format("%d.%d.%d.%d",
                ipAddress and 0xFF,
                (ipAddress shr 8) and 0xFF,
                (ipAddress shr 16) and 0xFF,
                (ipAddress shr 24) and 0xFF
            )
        } else {
            // Fallback: tenta obter via NetworkInterface
            try {
                NetworkInterface.getNetworkInterfaces().asSequence()
                    .flatMap { it.inetAddresses.asSequence() }
                    .firstOrNull { !it.isLoopbackAddress && it.hostAddress.contains(".") }
                    ?.hostAddress
            } catch (e: Exception) {
                null
            }
        }
    }

    /**
     * Tenta conectar e obter info completa de um dispositivo descoberto
     */
    suspend fun probeDevice(discovered: DiscoveredDevice): Device? = withContext(Dispatchers.IO) {
        // Se já tem localKey, cria dispositivo direto
        if (discovered.localKey.isNotEmpty()) {
            return Device(
                id = discovered.deviceId,
                name = discovered.name,
                ip = discovered.ip,
                localKey = discovered.localKey,
                productKey = discovered.productKey,
                type = discovered.type,
                capabilities = getCapabilitiesForType(discovered.type)
            )
        }

        // Tenta handshake para validar
        val protocol = TuyaProtocol(Device(
            id = discovered.deviceId,
            name = discovered.name,
            ip = discovered.ip,
            localKey = "", // Sem localKey não consegue handshake
            productKey = discovered.productKey,
            type = discovered.type,
            capabilities = getCapabilitiesForType(discovered.type)
        ))

        // Retorna dispositivo descoberto (sem localKey)
        Device(
            id = discovered.deviceId,
            name = discovered.name,
            ip = discovered.ip,
            localKey = "",
            productKey = discovered.productKey,
            type = discovered.type,
            capabilities = getCapabilitiesForType(discovered.type),
            isOnline = true
        )
    }

    private fun getCapabilitiesForType(type: DeviceType) = when (type) {
        DeviceType.LIGHT -> com.positivo.lite.domain.model.DeviceCapabilities(
            supportsColor = true,
            supportsColorTemp = true,
            supportsBrightness = true,
            supportsScenes = true,
            minColorTemp = 2700,
            maxColorTemp = 6500
        )
        DeviceType.PLUG -> com.positivo.lite.domain.model.DeviceCapabilities(
            supportsColor = false,
            supportsColorTemp = false,
            supportsBrightness = false,
            supportsScenes = false
        )
        DeviceType.SWITCH -> com.positivo.lite.domain.model.DeviceCapabilities(
            supportsColor = false,
            supportsColorTemp = false,
            supportsBrightness = false,
            supportsScenes = false
        )
        DeviceType.OTHER -> com.positivo.lite.domain.model.DeviceCapabilities()
    }
}