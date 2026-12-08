package com.positivo.lite.data.local.converter

import androidx.room.TypeConverter
import com.positivo.lite.domain.model.DeviceCapabilities
import com.positivo.lite.domain.model.DeviceType
import com.positivo.lite.domain.model.LightState
import com.positivo.lite.domain.model.ScheduleAction
import com.positivo.lite.domain.model.TimerAction
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.format.DateTimeFormatter
import kotlinx.datetime.format.format
import kotlinx.datetime.format.parse
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }
private val dateTimeFormatter = DateTimeFormatter.ISO_DATE_TIME
private val timeFormatter = DateTimeFormatter.ISO_LOCAL_TIME

class Converters {

    @TypeConverter
    fun fromDeviceType(value: String): DeviceType = DeviceType.fromCode(value)

    @TypeConverter
    fun toDeviceType(value: DeviceType): String = value.code

    @TypeConverter
    fun fromLocalDateTime(value: String): LocalDateTime = value.parse(dateTimeFormatter)

    @TypeConverter
    fun toLocalDateTime(value: LocalDateTime): String = value.format(dateTimeFormatter)

    @TypeConverter
    fun fromLocalTime(value: String): LocalTime = value.parse(timeFormatter)

    @TypeConverter
    fun toLocalTime(value: LocalTime): String = value.format(timeFormatter)

    @TypeConverter
    fun fromDayOfWeekSet(value: String): Set<DayOfWeek> =
        if (value.isBlank()) emptySet()
        else value.split(",").map { DayOfWeek.valueOf(it) }.toSet()

    @TypeConverter
    fun toDayOfWeekSet(value: Set<DayOfWeek>): String = value.joinToString(",") { it.name }

    @TypeConverter
    fun fromLightState(value: String): LightState = json.decodeFromString(value)

    @TypeConverter
    fun toLightState(value: LightState): String = json.encodeToString(value)

    @TypeConverter
    fun fromDeviceCapabilities(value: String): DeviceCapabilities = json.decodeFromString(value)

    @TypeConverter
    fun toDeviceCapabilities(value: DeviceCapabilities): String = json.encodeToString(value)

    @TypeConverter
    fun fromScheduleAction(value: String): ScheduleAction = json.decodeFromString(value)

    @TypeConverter
    fun toScheduleAction(value: ScheduleAction): String = json.encodeToString(value)

    @TypeConverter
    fun fromTimerAction(value: String): TimerAction = json.decodeFromString(value)

    @TypeConverter
    fun toTimerAction(value: TimerAction): String = json.encodeToString(value)

    @TypeConverter
    fun fromDeviceStateMap(value: String): Map<String, LightState> =
        if (value.isBlank()) emptyMap()
        else json.decodeFromString<Map<String, LightState>>(value)

    @TypeConverter
    fun toDeviceStateMap(value: Map<String, LightState>): String = json.encodeToString(value)
}