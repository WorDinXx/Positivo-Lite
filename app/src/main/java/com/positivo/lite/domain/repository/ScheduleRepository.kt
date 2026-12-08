package com.positivo.lite.domain.repository

import com.positivo.lite.domain.model.Schedule
import kotlinx.coroutines.flow.Flow

interface ScheduleRepository {
    val allSchedules: Flow<List<Schedule>>
    val enabledSchedules: Flow<List<Schedule>>
    val upcomingSchedules: Flow<List<Schedule>>

    suspend fun getSchedule(id: Long): Schedule?
    suspend fun insertSchedule(schedule: Schedule): Long
    suspend fun updateSchedule(schedule: Schedule)
    suspend fun deleteSchedule(id: Long)
    suspend fun deleteSchedule(schedule: Schedule)
    suspend fun deleteAllSchedules()
    suspend fun getSchedulesForDevice(deviceId: String): Flow<List<Schedule>>
    suspend fun getNextExecution(schedule: Schedule): Long?
}