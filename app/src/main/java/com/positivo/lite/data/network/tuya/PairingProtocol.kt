package com.positivo.lite.data.network.tuya

import com.positivo.lite.util.CryptoUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Protocolo para pareamento (SmartConfig / AP Mode)
 */
class PairingProtocol {
    companion object {
        const val SMARTCONFIG_PORT = 48899
        const val AP_MODE_PORT = 80
        const val PORT = 6668 // Porta Tuya padrão
    }

    /**
     * SmartConfig (EZ Mode) - envia credenciais WiFi via broadcast UDP
     */
    suspend fun smartConfig(
        ssid: String,
        password: String,
        onProgress: (String) -> Unit
    ): PairingResult = withContext(Dispatchers.IO) {
        onProgress("Iniciando SmartConfig...")

        val socket = DatagramSocket()
        socket.setBroadcast(true)
        socket.soTimeout = 5000

        try {
            // Formato SmartConfig Tuya
            val packet = buildSmartConfigPacket(ssid, password)
            val broadcastAddr = InetAddress.getByName("255.255.255.255")

            // Envia múltiplas vezes
            repeat(20) { i ->
                onProgress("Enviando credenciais... ${i + 1}/20")
                val datagram = DatagramPacket(packet, packet.size, broadcastAddr, SMARTCONFIG_PORT)
                socket.send(datagram)
                Thread.sleep(100)
            }

            onProgress("Aguardando resposta da lâmpada...")

            // Aguarda resposta
            val buffer = ByteArray(1024)
            val responsePacket = DatagramPacket(buffer, buffer.size)
            socket.receive(responsePacket)

            val response = String(buffer, 0, responsePacket.length)
            return@withContext parsePairingResponse(response)
        } catch (e: Exception) {
            PairingResult(false, "Timeout: ${e.message}")
        } finally {
            socket.close()
        }
    }

    /**
     * AP Mode - conecta no hotspot da lâmpada e envia credenciais
     *
     * Flow:
     1. Usuário conecta manualmente ao hotspot da lâmpada (SSID: device_XXXX)
     2. App envia credenciais WiFi via HTTP POST para endpoint de configuração da lâmpada
     3. Lâmpada salva credenciais e reinicia conectando à rede alvo
     4. App aguarda dispositivo aparecer na rede alvo
     */
    suspend fun apMode(
        ssid: String,
        password: String,
        apSsid: String,
        apPassword: String?,
        onProgress: (String) -> Unit
    ): PairingResult = withContext(Dispatchers.IO) {
        onProgress("Iniciando pareamento AP Mode...")

        // Etapa 1: Verificar se o telefone está conectado ao AP da lâmpada
        onProgress("Verificando conexão ao hotspot da lâmpada...")

        // Nota: O app assume que o usuário já conectou manualmente ao AP da lâmpada
        // A lâmpada geralmente cria um AP com SSID do tipo "device_XXXXXXXX" ou "SmartLife_XXXX"

        // Etapa 2: Enviar credenciais via HTTP para a lâmpada no modo AP
        // A lâmpada geralmente hospeda um servidor HTTP na porta 80 no modo AP
        onProgress("Enviando credenciais para a lâmpada...")

        val httpResult = sendCredentialsToApDevice(apSsid, apPassword, ssid, password)

        if (httpResult.success) {
            onProgress("Credenciais enviadas. Aguardando dispositivo reconectar...")

            // Etapa 3: Aguardar dispositivo aparecer na rede alvo
            // Pequena pausa para a lâmpada salvar e reiniciar
            Thread.sleep(3000)

            // Verificar se dispositivo ficou online na rede alvo
            val reachable = attemptDeviceReconnection(ssid, password, 10000, 500)
            if (reachable) {
                PairingResult(true, "Pareamento AP Mode concluído!", null, null, null)
            } else {
                PairingResult(false, "Dispositivo não respondeu após credenciais enviadas")
            }
        } else {
            PairingResult(false, httpResult.message)
        }
    }

    private fun sendCredentialsToApDevice(
        apSsid: String,
        apPassword: String?,
        targetSsid: String,
        targetPassword: String
    ): PairingResult {
        // Tenta conectar ao AP da lâmpada (geralmente sem senha ou senha padrão)
        // e enviar credenciais via HTTP
        return try {
            // A lâmpada no modo AP geralmente está no IP 10.10.10.1 ou 192.168.4.1
            // Tentamos IPs comuns
            val apIps = listOf("10.10.10.1", "192.168.4.1", "192.168.1.1")

            for (apIp in apIps) {
                try {
                    val socket = Socket()
                    socket.connect(InetSocketAddress(apIp, AP_MODE_PORT), 5000)
                    socket.soTimeout = 5000

                    // Envia credenciais via HTTP POST
                    val requestBody = "ssid=${targetSsid}&password=${targetPassword}"
                    val httpRequest = "POST /config HTTP/1.1\r\n" +
                            "Host: $apIp\r\n" +
                            "Content-Type: application/x-www-form-urlencoded\r\n" +
                            "Content-Length: ${requestBody.length}\r\n" +
                            "Connection: close\r\n\r\n" +
                            requestBody

                    socket.outputStream.write(httpRequest.toByteArray())
                    socket.outputStream.flush()

                    val input = socket.inputStream
                    val buffer = ByteArray(2048)
                    val bytesRead = input.read(buffer)

                    val response = String(buffer, 0, bytesRead)
                    socket.close()

                    // Parse resposta HTTP
                    if (response.contains("200") || response.contains("success") || response.contains("OK")) {
                        return PairingResult(true, "Credenciais aceitas pela lâmpada")
                    }
                } catch (e: Exception) {
                    // Tentar próximo IP
                    continue
                }
            }

            PairingResult(false, "Não foi possível conectar ao hotspot da lâmpada. Verifique se o telefone está conectado ao AP da lâmpada (SSID: $apSsid)")
        } catch (e: Exception) {
            PairingResult(false, "Erro ao enviar credenciais: ${e.message}")
        }
    }

    /**
     * Tenta reconectar o dispositivo na rede alvo após envio de credenciais
     */
    private fun attemptDeviceReconnection(
        targetSsid: String,
        targetPassword: String,
        timeoutMs: Int,
        checkInterval: Int
    ): Boolean {
        // Verificar periodicamente se o dispositivo ficou reachable na rede alvo
        val endTime = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < endTime) {
            Thread.sleep(checkInterval)
            // Tentar conexão TCP para ver se dispositivo responde
            try {
                val socket = Socket()
                socket.connect(InetSocketAddress(targetSsid, PORT), 2000)
                socket.close()
                return true // Dispositivo respondendo
            } catch (e: Exception) {
                // Ainda não conectado, continuar tentando
            }
        }
        false
    }

    private fun buildSmartConfigPacket(ssid: String, password: String): ByteArray {
        // Tuya SmartConfig packet format
        val ssidBytes = ssid.toByteArray()
        val passBytes = password.toByteArray()

        val buffer = ByteBuffer.allocate(1 + ssidBytes.size + 1 + passBytes.size + 4).order(ByteOrder.LITTLE_ENDIAN)
        buffer.put(ssidBytes.size.toByte())
        buffer.put(ssidBytes)
        buffer.put(passBytes.size.toByte())
        buffer.put(passBytes)
        buffer.putInt(0) // token/crc placeholder

        return buffer.array()
    }

    private fun parsePairingResponse(response: String): PairingResult {
        // Parse resposta JSON da lâmpada
        return try {
            val json = Json { ignoreUnknownKeys = true }
            val map = json.decodeFromString<Map<String, Any>>(response)
            val success = (map["success"] as? Boolean) ?: false
            val deviceId = map["deviceId"] as? String
            val localKey = map["localKey"] as? String
            val ip = map["ip"] as? String

            if (success && deviceId != null && localKey != null) {
                PairingResult(true, "Sucesso", deviceId, localKey, ip ?: "")
            } else {
                PairingResult(false, map["error"] as? String ?: "Falha no pareamento")
            }
        } catch (e: Exception) {
            PairingResult(false, "Resposta inválida: ${e.message}")
        }
    }
}

data class PairingResult(
    val success: Boolean,
    val message: String,
    val deviceId: String? = null,
    val localKey: String? = null,
    val ip: String? = null
)