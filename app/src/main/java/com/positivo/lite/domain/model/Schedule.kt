package com.positivo.lite.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.positivo.lite.data.local.converter.Converters
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.serialization.Serializable

@Entity(tableName = "schedules")
@Serializable
@TypeConverters(Converters::class)
data class Schedule(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deviceId: String,
    val name: String,
    val enabled: Boolean = true,
    val action: ScheduleAction,
    val time: LocalTime,
    val days: Set<DayOfWeek> = setOf(),  // Vazio = uma vez, todos = diário
    val isOneTime: Boolean = false,      // Se true, executa uma vez e desabilita
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
) {
    fun copyWith(
        name: String? = null,
        enabled: Boolean? = null,
        action: ScheduleAction? = null,
        time: LocalTime? = null,
        days: Set<DayOfWeek>? = null,
        isOneTime: Boolean? = null
    ): Schedule = copy(
        name = name ?? this.name,
        enabled = enabled ?? this.enabled,
        action = action ?? this.action,
        time = time ?? this.time,
        days = days ?? this.days,
        isOneTime = isOneTime ?? this.isOneTime,
        updatedAt = LocalDateTime.now()
    )

    val isRecurring: Boolean get() = days.isNotEmpty()
    val displayDays: String get() = if (days.isEmpty()) "Uma vez" else days.joinToString(", ") { it.displayName }
}

@Serializable
sealed interface ScheduleAction {
    @Serializable data class TurnOn(val brightness: Int? = null, val colorTemp: Int? = null, val color: String? = null) : ScheduleAction
    @Serializable data class TurnOff : ScheduleAction
    @Serializable data class SetScene(val sceneId: String) : ScheduleAction
    @Serializable data class SetState(val state: LightState) : ScheduleAction
}

@Serializable
data class Timer(
    val deviceId: String,
    val durationMinutes: Int,
    val action: TimerAction,
    val startTime: LocalDateTime = LocalDateTime.now()
) {
    val endTime: LocalDateTime get() = startTime.plusMinutes(durationMinutes.toLong())
    val isExpired: Boolean get() = LocalDateTime.now() >= endTime
}

@Serializable
sealed interface TimerAction {
    @Serializable data class TurnOff : TimerAction
    @Serializable data class TurnOn(val brightness: Int? = null, val colorTemp: Int? = null) : TimerAction
}