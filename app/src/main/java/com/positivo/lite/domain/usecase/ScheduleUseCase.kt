package com.positivo.lite.domain.usecase

import com.positivo.lite.domain.model.Schedule
import com.positivo.lite.domain.model.Timer
import com.positivo.lite.domain.model.ScheduleAction
import com.positivo.lite.domain.repository.ScheduleRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ScheduleUseCase @Inject constructor(
    private val scheduleRepository: ScheduleRepository
) {
    val allSchedules: Flow<List<Schedule>> = scheduleRepository.allSchedules
    val enabledSchedules: Flow<List<Schedule>> = scheduleRepository.enabledSchedules
    val upcomingSchedules: Flow<List<Schedule>> = scheduleRepository.upcomingSchedules

    suspend fun getSchedule(id: Long): Schedule? = withContext(Dispatchers.IO) {
        scheduleRepository.getSchedule(id)
    }

    suspend fun createSchedule(schedule: Schedule): Long = withContext(Dispatchers.IO) {
        scheduleRepository.insertSchedule(schedule)
    }

    suspend fun updateSchedule(schedule: Schedule) = withContext(Dispatchers.IO) {
        scheduleRepository.updateSchedule(schedule)
    }

    suspend fun deleteSchedule(id: Long) = withContext(Dispatchers.IO) {
        scheduleRepository.deleteSchedule(id)
    }

    suspend fun deleteSchedule(schedule: Schedule) = withContext(Dispatchers.IO) {
        scheduleRepository.deleteSchedule(schedule)
    }

    suspend fun deleteAllSchedules() = withContext(Dispatchers.IO) {
        scheduleRepository.deleteAllSchedules()
    }

    suspend fun getSchedulesForDevice(deviceId: String): Flow<List<Schedule>> = withContext(Dispatchers.IO) {
        scheduleRepository.getSchedulesForDevice(deviceId)
    }

    suspend fun getNextExecution(schedule: Schedule): Long? = withContext(Dispatchers.IO) {
        scheduleRepository.getNextExecution(schedule)
    }

    /**
     * Cria um timer simples (liga/desliga uma vez)
     */
    suspend fun createTimer(
        deviceId: String,
        name: String,
        action: Timer.TimerAction,
        at: Long
    ): Long = createSchedule(
        Schedule(
            deviceId = deviceId,
            name = name,
            action = action,
            trigger = Schedule.Trigger.Once(at),
            enabled = true
        )
    )

    /**
     * Cria agendamento recorrente diário
     */
    suspend fun createDailySchedule(
        deviceId: String,
        name: String,
        action: ScheduleAction,
        at: Long, // hora do dia em millis desde meia-noite
        days: List<Int> = List(7) { it } // 0=Domingo ... 6=Sábado
    ): Long = createSchedule(
        Schedule(
            deviceId = deviceId,
            name = name,
            action = action,
            trigger = Schedule.Trigger.Daily(at, days),
            enabled = true
        )
    )

    /**
     * Cria agendamento semanal
     */
    suspend fun createWeeklySchedule(
        deviceId: String,
        name: String,
        action: ScheduleAction,
        at: Long, // hora do dia em millis
        days: List<Int>
    ): Long = createSchedule(
        Schedule(
            deviceId = deviceId,
            name = name,
            action = action,
            trigger = Schedule.Trigger.Weekly(at, days),
            enabled = true
        )
    )

    /**
     * Cria agendamento ao nascer/pôr do sol (requer localização)
     */
    suspend fun createSunSchedule(
        deviceId: String,
        name: String,
        action: ScheduleAction,
        trigger: Schedule.Trigger.SunTrigger,
        offsetMinutes: Int = 0
    ): Long = createSchedule(
        Schedule(
            deviceId = deviceId,
            name = name,
            action = action,
            trigger = Schedule.Trigger.Sun(trigger, offsetMinutes),
            enabled = true
        )
    )

    /**
     * Ativa/desativa agendamento
     */
    suspend fun setEnabled(id: Long, enabled: Boolean) = withContext(Dispatchers.IO) {
        scheduleRepository.getSchedule(id)?.let { schedule ->
            scheduleRepository.updateSchedule(schedule.copy(enabled = enabled))
        }
    }
}