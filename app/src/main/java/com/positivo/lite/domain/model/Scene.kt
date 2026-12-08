package com.positivo.lite.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.positivo.lite.data.local.converter.Converters
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

@Entity(tableName = "scenes")
@Serializable
@TypeConverters(Converters::class)
data class Scene(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val icon: String,                    // Material icon name
    val color: Int,                      // ARGB color
    val deviceStates: Map<String, LightState>, // deviceId -> LightState
    val isBuiltIn: Boolean = false,      // Cena pré-definida do sistema
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
) {
    fun copyWith(
        name: String? = null,
        icon: String? = null,
        color: Int? = null,
        deviceStates: Map<String, LightState>? = null
    ): Scene = copy(
        name = name ?? this.name,
        icon = icon ?? this.icon,
        color = color ?? this.color,
        deviceStates = deviceStates ?? this.deviceStates,
        updatedAt = LocalDateTime.now()
    )

    companion object {
        // Cenas pré-definidas do sistema
        val BUILT_IN_SCENES = listOf(
            Scene(
                id = -1,
                name = "Leitura",
                icon = "menu_book",
                color = 0xFF4285F4, // Blue
                deviceStates = emptyMap(),
                isBuiltIn = true
            ),
            Scene(
                id = -2,
                name = "Relax",
                icon = "spa",
                color = 0xFF34A853, // Green
                deviceStates = emptyMap(),
                isBuiltIn = true
            ),
            Scene(
                id = -3,
                name = "Festa",
                icon = "celebration",
                color = 0xFFEA4335, // Red
                deviceStates = emptyMap(),
                isBuiltIn = true
            ),
            Scene(
                id = -4,
                name = "Foco",
                icon = "psychology",
                color = 0xFFFBBC05, // Yellow
                deviceStates = emptyMap(),
                isBuiltIn = true
            ),
            Scene(
                id = -5,
                name = "Cinema",
                icon = "movie",
                color = 0xFF9C27B0, // Purple
                deviceStates = emptyMap(),
                isBuiltIn = true
            ),
            Scene(
                id = -6,
                name = "Despertar",
                icon = "wb_sunny",
                color = 0xFFFF9800, // Orange
                deviceStates = emptyMap(),
                isBuiltIn = true
            ),
            Scene(
                id = -7,
                name = "Noite",
                icon = "nightlight_round",
                color = 0xFF607D8B, // Blue Grey
                deviceStates = emptyMap(),
                isBuiltIn = true
            )
        )
    }
}