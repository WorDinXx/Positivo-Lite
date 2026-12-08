package com.positivo.lite.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.positivo.lite.data.local.converter.Converters
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

@Entity(tableName = "devices")
@Serializable
@TypeConverters(Converters::class)
data class Device(
    @PrimaryKey val id: String,           // Device ID (MAC ou Tuya ID)
    val name: String,                     // Nome amigável
    val ip: String,                       // IP local
    val localKey: String,                 // Chave local AES (16 bytes hex)
    val productId: String,                // Product ID Tuya
    val deviceType: DeviceType,           // Tipo de dispositivo
    val capabilities: DeviceCapabilities, // Capacidades suportadas
    val isOnline: Boolean = false,        // Status online/offline
    val lastSeen: LocalDateTime = LocalDateTime.now(), // Última vez visto
    val firmwareVersion: String = "",     // Versão firmware
    val groupId: String? = null,          // Grupo/cena opcional
    val isFavorite: Boolean = false,      // Favorito para acesso rápido
    val sortOrder: Int = 0                // Ordem na lista
) {
    // Estado atual da lâmpada (não persistido no Room, só em memória)
    var currentState: LightState = LightState()
        @Suppress("UNUSED_PARAMETER")
        private set
}

enum class DeviceType(@Serializable(with = DeviceTypeSerializer::class) val code: String) {
    LIGHT_WHITE("light_white"),
    LIGHT_RGB("light_rgb"),
    LIGHT_RGBWW("light_rgbww"),
    PLUG("plug"),
    SWITCH("switch"),
    UNKNOWN("unknown");

    companion object {
        fun fromCode(code: String): DeviceType = values().firstOrNull { it.code == code } ?: UNKNOWN
    }
}

class DeviceTypeSerializer : kotlinx.serialization.KSerializer<DeviceType> {
    override val descriptor = kotlinx.serialization.descriptors.PrimitiveSerialDescriptor("DeviceType", kotlinx.serialization.descriptors.PrimitiveKind.STRING)
    override fun serialize(encoder: kotlinx.serialization.Encoder, value: DeviceType) = encoder.encodeString(value.code)
    override fun deserialize(decoder: kotlinx.serialization.Decoder): DeviceType = DeviceType.fromCode(decoder.decodeString())
}

@Serializable
data class DeviceCapabilities(
    val hasPower: Boolean = true,
    val hasBrightness: Boolean = true,
    val hasColorTemperature: Boolean = false,
    val hasColor: Boolean = false,
    val hasScenes: Boolean = false,
    val minBrightness: Int = 10,
    val maxBrightness: Int = 1000,
    val minColorTemp: Int = 2700,
    val maxColorTemp: Int = 6500,
    val supportsTimer: Boolean = true,
    val supportsSchedule: Boolean = true
) {
    companion object {
        val DEFAULT_WHITE = DeviceCapabilities(
            hasPower = true,
            hasBrightness = true,
            hasColorTemperature = false,
            hasColor = false
        )
        val DEFAULT_RGBWW = DeviceCapabilities(
            hasPower = true,
            hasBrightness = true,
            hasColorTemperature = true,
            hasColor = true,
            hasScenes = true,
            minColorTemp = 2700,
            maxColorTemp = 6500
        )
    }
}

@Serializable
data class LightState(
    val power: Boolean = false,
    val brightness: Int = 1000,      // 0-1000 (Tuya scale)
    val colorTemp: Int = 4000,       // Kelvin 2700-6500
    val hue: Int = 0,                // 0-360
    val saturation: Int = 1000,      // 0-1000
    val value: Int = 1000,           // 0-1000 (brilho HSV)
    val scene: String = "",          // Scene ID
    val timestamp: LocalDateTime = LocalDateTime.now()
) {
    fun copyWith(
        power: Boolean? = null,
        brightness: Int? = null,
        colorTemp: Int? = null,
        hue: Int? = null,
        saturation: Int? = null,
        value: Int? = null,
        scene: String? = null
    ): LightState = copy(
        power = power ?? this.power,
        brightness = brightness ?? this.brightness,
        colorTemp = colorTemp ?? this.colorTemp,
        hue = hue ?? this.hue,
        saturation = saturation ?? this.saturation,
        value = value ?? this.value,
        scene = scene ?? this.scene,
        timestamp = LocalDateTime.now()
    )

    // Converte brilho Tuya (0-1000) para porcentagem (0-100)
    val brightnessPercent: Int get() = (brightness / 10.0).roundToInt()

    // Converte porcentagem para escala Tuya
    companion object {
        fun percentToTuya(percent: Int): Int = (percent * 10).coerceIn(0, 1000)
        fun kelvinToTuya(kelvin: Int, min: Int = 2700, max: Int = 6500): Int =
            ((kelvin - min) * 1000.0 / (max - min)).roundToInt().coerceIn(0, 1000)
        fun tuyaToKelvin(tuya: Int, min: Int = 2700, max: Int = 6500): Int =
            (min + tuya * (max - min) / 1000.0).roundToInt().coerceIn(min, max)
    }
}

@Serializable
data class DiscoveredDevice(
    val ip: String,
    val deviceId: String,
    val productId: String,
    val name: String,
    val deviceType: DeviceType,
    val localKey: String? = null
)