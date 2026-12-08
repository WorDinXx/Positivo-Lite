package com.positivo.lite.data.network.discovery

import com.positivo.lite.domain.model.DiscoveredDevice
import com.positivo.lite.domain.model.DeviceType
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class DiscoveryServiceTest {

    @Test
    fun `parseDiscoveryResponse - should parse valid UDP discovery response`() = runBlocking {
        val json = Json { ignoreUnknownKeys = true }

        // Sample discovery response from Tuya device
        val responseJson = """
            {
                "ip": "192.168.1.100",
                "gwId": "abcdef1234567890",
                "productKey": "test-product-key",
                "version": "3.3",
                "active": 2
            }
        """.trimIndent()

        val parsed = json.decodeFromString<DiscoveredDevice>(responseJson)

        assertEquals("192.168.1.100", parsed.ip)
        assertEquals("abcdef1234567890", parsed.deviceId)
        assertEquals("test-product-key", parsed.productKey)
        assertEquals("3.3", parsed.version)
        assertEquals(DeviceType.UNKNOWN, parsed.type) // Type detection happens separately
    }

    @Test
    fun `detectDeviceType - should detect RGBWW light by product key`() = runBlocking {
        val service = DiscoveryService()

        // Test various product keys
        val rgbwwType = service.detectDeviceType("smart_lamp_rgbww")
        assertEquals(DeviceType.LIGHT_RGBWW, rgbwwType)

        val rgbType = service.detectDeviceType("smart_bulb_rgb")
        assertEquals(DeviceType.LIGHT_RGB, rgbType)

        val whiteType = service.detectDeviceType("smart_bulb_white")
        assertEquals(DeviceType.LIGHT_WHITE, whiteType)

        val plugType = service.detectDeviceType("smart_socket")
        assertEquals(DeviceType.PLUG, plugType)

        val switchType = service.detectDeviceType("smart_switch")
        assertEquals(DeviceType.SWITCH, switchType)

        val unknownType = service.detectDeviceType("unknown_device")
        assertEquals(DeviceType.UNKNOWN, unknownType)
    }

    @Test
    fun `getCapabilitiesByProductKey - should return correct capabilities for RGBWW`() = runBlocking {
        val service = DiscoveryService()

        val capabilities = service.getCapabilitiesByProductKey("smart_lamp_rgbww")

        assertTrue(capabilities.supportsColor)
        assertTrue(capabilities.supportsColorTemp)
        assertTrue(capabilities.supportsBrightness)
        assertTrue(capabilities.supportsPower)
        assertEquals(2700, capabilities.minColorTemp)
        assertEquals(6500, capabilities.maxColorTemp)
        assertEquals(1000, capabilities.maxBrightness)
        assertEquals(listOf("hsv", "xy"), capabilities.colorModes)
    }

    @Test
    fun `getCapabilitiesByProductKey - should return correct capabilities for white light`() = runBlocking {
        val service = DiscoveryService()

        val capabilities = service.getCapabilitiesByProductKey("smart_bulb_white")

        assertFalse(capabilities.supportsColor)
        assertTrue(capabilities.supportsColorTemp)
        assertTrue(capabilities.supportsBrightness)
        assertTrue(capabilities.supportsPower)
    }

    @Test
    fun `getCapabilitiesByProductKey - should return correct capabilities for plug`() = runBlocking {
        val service = DiscoveryService()

        val capabilities = service.getCapabilitiesByProductKey("smart_socket")

        assertFalse(capabilities.supportsColor)
        assertFalse(capabilities.supportsColorTemp)
        assertFalse(capabilities.supportsBrightness)
        assertTrue(capabilities.supportsPower)
    }
}