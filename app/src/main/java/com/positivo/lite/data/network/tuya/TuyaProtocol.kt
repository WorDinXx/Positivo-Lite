package com.positivo.lite.data.network.tuya

import com.positivo.lite.domain.model.Device
import com.positivo.lite.domain.model.LightState
import com.positivo.lite.util.CryptoUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withContext
import kotlinx.io.core.ByteReadPacket
import kotlinx.io.core.readAvailable
import kotlinx.io.core.writeFully
import kotlinx.io.jvm.javaSocket
import kotlinx.serialization.json.Json
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.TimeUnit

/**
 * Implementação do protocolo Tuya Local (v3.3+)
 * Porta padrão: 6668 (UDP e TCP)
 * Criptografia: AES-128-ECB com chave = MD5(deviceId + localKey)[0:16]
 */
class TuyaProtocol(
    private val device: Device
) {
    private val tuyaKey: ByteArray = CryptoUtil.generateTuyaKey(device.id, device.localKey)
    private val json = Json { ignoreUnknownKeys = true }

    companion object {
        const val PORT = 6668
        const val UDP_BROADCAST_PORT = 6667
        const val PROTOCOL_VERSION = "3.3"
        const val HEADER_SIZE = 16
        const val PREFIX = 0x000055AA.toInt()
        const val SUFFIX = 0x0000AA55.toInt()

        // Comandos
        const val CMD_HANDSHAKE = 0x0009
        const val CMD_HEARTBEAT = 0x0000
        const val CMD_DP_QUERY = 0x000a
        const val CMD_DP_CONTROL = 0x0007
        const val CMD_DP_REFRESH = 0x0008
        const val CMD_UUID = 0x000c
        const val CMD_AP_CONFIG = 0x0006

        // Respostas
        const val RESP_OK = 0x0000
        const val RESP_HANDSHAKE = 0x0010
        const val RESP_DP_QUERY = 0x0011
        const val RESP_DP_CONTROL = 0x0012
    }

    /**
     * Constrói pacote Tuya
     */
    private fun buildPacket(
        command: Int,
        payload: ByteArray,
        sequence: Int = 0,
        isResponse: Boolean = false
    ): ByteArray {
        val encrypted = if (payload.isNotEmpty()) CryptoUtil.tuyaEncrypt(payload, tuyaKey) else ByteArray(0)
        val length = HEADER_SIZE + encrypted.size

        val buffer = ByteBuffer.allocate(length + 4).order(ByteOrder.LITTLE_ENDIAN)
        buffer.putInt(PREFIX)                           // Prefix
        buffer.putInt(command)                          // Command
        buffer.putInt(length)                           // Length
        buffer.putInt(sequence)                         // Sequence
        buffer.putInt(if (isResponse) 1 else 0)         // Flags
        buffer.putInt(0)                                // Reserved
        if (encrypted.isNotEmpty()) buffer.put(encrypted)

        // Adiciona sufixo
        val result = ByteArray(length + 4)
        System.arraycopy(buffer.array(), 0, result, 0, length)
        ByteBuffer.wrap(result, length, 4).order(ByteOrder.LITTLE_ENDIAN).putInt(SUFFIX)
        return result
    }

    /**
     * Parseia resposta Tuya
     */
    private fun parseResponse(data: ByteArray): TuyaResponse? {
        if (data.size < HEADER_SIZE + 4) return null

        val buffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
        val prefix = buffer.getInt()
        if (prefix != PREFIX) return null

        val command = buffer.getInt()
        val length = buffer.getInt()
        val sequence = buffer.getInt()
        val flags = buffer.getInt()
        buffer.getInt() // reserved

        val payloadSize = length - HEADER_SIZE
        val encrypted = if (payloadSize > 0) {
            ByteArray(payloadSize).also { buffer.get(it) }
        } else ByteArray(0)

        val suffix = buffer.getInt()
        if (suffix != SUFFIX) return null

        val decrypted = if (encrypted.isNotEmpty()) {
            try {
                CryptoUtil.tuyaDecrypt(encrypted, tuyaKey)
            } catch (e: Exception) {
                return null
            }
        } else ByteArray(0)

        return TuyaResponse(command, sequence, flags, decrypted)
    }

    data class TuyaResponse(
        val command: Int,
        val sequence: Int,
        val flags: Int,
        val payload: ByteArray
    ) {
        fun getJson(): String? = if (payload.isNotEmpty()) String(payload) else null
    }

    /**
     * Envia comando via TCP com retry
     */
    suspend fun sendTcpCommand(command: Int, payload: ByteArray, timeoutMs: Int = 5000): TuyaResponse? = withContext(Dispatchers.IO) {
        var lastError: Exception? = null
        repeat(3) { attempt ->
            try {
                val socket = Socket()
                socket.soTimeout = timeoutMs
                socket.connect(InetSocketAddress(device.ip, PORT), timeoutMs)

                val sequence = (System.currentTimeMillis() % 10000).toInt()
                val packet = buildPacket(command, payload, sequence)

                socket.outputStream.write(packet)
                socket.outputStream.flush()

                // Lê resposta
                val responseBuffer = ByteArray(2048)
                val read = socket.inputStream.read(responseBuffer)
                socket.close()

                if (read > 0) {
                    val response = responseBuffer.copyOfRange(0, read)
                    return parseResponse(response)
                }
            } catch (e: Exception) {
                lastError = e
                if (attempt < 2) Thread.sleep(200 * (attempt + 1))
            }
        }
        throw lastError ?: Exception("TCP command failed after retries")
    }

    /**
     * Envia comando UDP (para descoberta/heartbeat)
     */
    suspend fun sendUdpCommand(command: Int, payload: ByteArray, timeoutMs: Int = 3000): TuyaResponse? = withContext(Dispatchers.IO) {
        val socket = DatagramSocket()
        socket.soTimeout = timeoutMs
        socket.setBroadcast(true)

        try {
            val sequence = (System.currentTimeMillis() % 10000).toInt()
            val packet = buildPacket(command, payload, sequence)
            val address = InetAddress.getByName(device.ip)
            val datagram = DatagramPacket(packet, packet.size, address, PORT)
            socket.send(datagram)

            val responseBuffer = ByteArray(2048)
            val responsePacket = DatagramPacket(responseBuffer, responseBuffer.size)
            socket.receive(responsePacket)

            return parseResponse(responsePacket.data.copyOfRange(0, responsePacket.length))
        } finally {
            socket.close()
        }
    }

    // ===== Comandos de Alto Nível =====

    /**
     * Handshake inicial
     */
    suspend fun handshake(): Boolean {
        val payload = Json.encodeToString(mapOf("v" to PROTOCOL_VERSION)).toByteArray()
        val response = sendTcpCommand(CMD_HANDSHAKE, payload)
        return response?.command == RESP_HANDSHAKE && response.payload.isNotEmpty()
    }

    /**
     * Heartbeat para manter conexão
     */
    suspend fun heartbeat(): Boolean {
        val response = sendTcpCommand(CMD_HEARTBEAT, ByteArray(0))
        return response?.command == RESP_OK
    }

    /**
     * Consulta estado dos DPs (Data Points)
     */
    suspend fun queryState(): LightState? {
        val payload = Json.encodeToString(mapOf("t" to System.currentTimeMillis() / 1000)).toByteArray()
        val response = sendTcpCommand(CMD_DP_QUERY, payload)

        return response?.getJson()?.let { json ->
            parseDpResponse(json)
        }
    }

    /**
     * Controla DPs
     */
    suspend fun control(dpCommands: Map<String, Any>): Boolean {
        val payload = Json.encodeToString(dpCommands).toByteArray()
        val response = sendTcpCommand(CMD_DP_CONTROL, payload)
        return response?.command == RESP_DP_CONTROL
    }

    /**
     * Liga/Desliga (DP 20)
     */
    suspend fun setPower(on: Boolean): Boolean = control(mapOf("20" to on))

    /**
     * Define brilho (DP 21) - escala 0-1000
     */
    suspend fun setBrightness(value: Int): Boolean = control(mapOf("21" to value.coerceIn(0, 1000)))

    /**
     * Define temperatura de cor (DP 22) - escala 0-1000
     */
    suspend fun setColorTemp(value: Int): Boolean = control(mapOf("22" to value.coerceIn(0, 1000)))

    /**
     * Define cor HSV (DP 24) - string "h,s,v"
     */
    suspend fun setColor(hue: Int, saturation: Int, value: Int): Boolean =
        control(mapOf("24" to "$hue,$saturation,$value"))

    /**
     * Ativa cena (DP 26)
     */
    suspend fun setScene(sceneId: String): Boolean = control(mapOf("26" to sceneId))

    /**
     * Parseia resposta de query DP para LightState
     */
    private fun parseDpResponse(jsonStr: String): LightState {
        val jsonObj = json.decodeFromString<Map<String, Any>>(jsonStr)
        val dps = (jsonObj["dps"] as? Map<String, Any>) ?: emptyMap()

        var power = false
        var brightness = 1000
        var colorTemp = 4000
        var hue = 0
        var saturation = 0
        var value = 1000
        var scene = ""

        dps.forEach { (dp, val) ->
            when (dp) {
                "20" -> power = (val as? Boolean) ?: false
                "21" -> brightness = ((val as? Number)?.toInt() ?: 1000).coerceIn(0, 1000)
                "22" -> {
                    val tuyaVal = ((val as? Number)?.toInt() ?: 0).coerceIn(0, 1000)
                    colorTemp = LightState.tuyaToKelvin(tuyaVal)
                }
                "24" -> {
                    val str = val as? String ?: ""
                    str.split(",").let { parts ->
                        if (parts.size == 3) {
                            hue = parts[0].toIntOrNull() ?: 0
                            saturation = parts[1].toIntOrNull() ?: 0
                            value = parts[2].toIntOrNull() ?: 1000
                        }
                    }
                }
                "26" -> scene = val as? String ?: ""
            }
        }

        return LightState(
            power = power,
            brightness = brightness,
            colorTemp = colorTemp,
            hue = hue,
            saturation = saturation,
            value = value,
            scene = scene
        )
    }
}

