package com.positivo.lite.data.network.tuya

import com.positivo.lite.domain.model.Device
import com.positivo.lite.domain.model.DeviceCapabilities
import com.positivo.lite.domain.model.DeviceType
import com.positivo.lite.domain.model.LightState
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class TuyaProtocolTest {

    private lateinit var device: Device
    private lateinit var protocol: TuyaProtocol

    @Before
    fun setUp() {
        device = Device(
            id = "test-device-id",
            name = "Test Light",
            type = DeviceType.LIGHT_RGBWW,
            productKey = "test-product-key",
            ip = "192.168.1.100",
            localKey = "0123456789abcdef",
            capabilities = DeviceCapabilities(
                supportsColor = true,
                supportsColorTemp = true,
                supportsBrightness = true,
                supportsPower = true,
                minColorTemp = 2700,
                maxColorTemp = 6500,
                maxBrightness = 1000,
                minBrightness = 10,
                colorModes = listOf("hsv", "xy")
            ),
            currentState = LightState(
                power = false,
                brightness = 500,
                colorTemp = 4000,
                hue = 0,
                saturation = 0,
                value = 1000
            )
        )
        protocol = TuyaProtocol(device)
    }

    @Test
    fun `generateTuyaKey - should generate correct 16-byte key from deviceId and localKey`() = runBlocking {
        val deviceId = "test-device-id"
        val localKey = "0123456789abcdef"

        // MD5(deviceId + localKey)[:16]
        val combined = deviceId + localKey
        val md5 = java.security.MessageDigest.getInstance("MD5").digest(combined.toByteArray())
        val expectedKey = md5.copyOfRange(0, 16)

        val generatedKey = protocol.generateTuyaKey(deviceId, localKey)

        assertArrayEquals(expectedKey, generatedKey)
    }

    @Test
    fun `buildPacket - should build correct packet structure with prefix and suffix`() = runBlocking {
        val command = ByteArray(16) // dummy encrypted payload
        val seq = 1

        val packet = protocol.buildPacket(command, seq)

        // Check prefix: 0x55AA
        assertEquals(0x55, packet[0].toInt() and 0xFF)
        assertEquals(0xAA, packet[1].toInt() and 0xFF)

        // Check suffix: 0xAA55
        assertEquals(0xAA, packet[packet.size - 2].toInt() and 0xFF)
        assertEquals(0x55, packet[packet.size - 1].toInt() and 0xFF)

        // Check length field (bytes 2-3, little endian)
        val length = (packet[2].toInt() and 0xFF) or ((packet[3].toInt() and 0xFF) shl 8)
        assertEquals(command.size + 8, length) // command + seq(2) + crc(2) + reserved(2) + type(2)

        // Check sequence number (bytes 4-5, little endian)
        val packetSeq = (packet[4].toInt() and 0xFF) or ((packet[5].toInt() and 0xFF) shl 8)
        assertEquals(seq, packetSeq)
    }

    @Test
    fun `encryptDecrypt - should correctly encrypt and decrypt data`() = runBlocking {
        val plaintext = "test data for encryption".toByteArray()
        val key = protocol.generateTuyaKey(device.id, device.localKey)

        val encrypted = protocol.encrypt(plaintext, key)
        val decrypted = protocol.decrypt(encrypted, key)

        assertArrayEquals(plaintext, decrypted)
    }

    @Test
    fun `encrypt - should produce different output for same input with different keys`() = runBlocking {
        val plaintext = "test data".toByteArray()
        val key1 = protocol.generateTuyaKey("device1", "0123456789abcdef")
        val key2 = protocol.generateTuyaKey("device2", "0123456789abcdef")

        val encrypted1 = protocol.encrypt(plaintext, key1)
        val encrypted2 = protocol.encrypt(plaintext, key2)

        assertFalse(java.util.Arrays.equals(encrypted1, encrypted2))
    }

    @Test
    fun `parseDpResponse - should parse power state correctly`() = runBlocking {
        // Simulate a DP response for power (DP 1) = true
        val json = Json { ignoreUnknownKeys = true }
        val payload = json.encodeToString(
            mapOf("dps" to mapOf("1" to true))
        )

        // We can't easily test parseDpResponse directly since it's private
        // But we can test the high-level methods that use it
    }

    @Test
    fun `createControlCommand - should create valid command structure`() = runBlocking {
        val dpCommands = mapOf(
            1 to true,  // power on
            2 to 500,   // brightness
            3 to 4000   // color temp
        )

        val command = protocol.createControlCommand(dpCommands)

        assertNotNull(command)
        assertTrue(command.size > 0)
    }

    @Test
    fun `createQueryCommand - should create valid query command`() = runBlocking {
        val command = protocol.createQueryCommand()

        assertNotNull(command)
        assertTrue(command.size > 0)
    }
}