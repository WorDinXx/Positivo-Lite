package com.positivo.lite.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.positivo.lite.domain.model.Device
import com.positivo.lite.domain.model.Schedule
import com.positivo.lite.domain.model.Timer
import com.positivo.lite.domain.usecase.ScheduleUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScheduleViewModel @Inject constructor(
    private val scheduleUseCase: ScheduleUseCase
) : ViewModel() {

    private val _schedules = MutableStateFlow<List<Schedule>>(emptyList())
    val schedules: StateFlow<List<Schedule>> = _schedules

    private val _enabledSchedules = MutableStateFlow<List<Schedule>>(emptyList())
    val enabledSchedules: StateFlow<List<Schedule>> = _enabledSchedules

    private val _upcomingSchedules = MutableStateFlow<List<Schedule>>(emptyList())
    val upcomingSchedules: StateFlow<List<Schedule>> = _upcomingSchedules

    private val _schedulesForDevice = MutableStateFlow<List<Schedule>>(emptyList())
    val schedulesForDevice: StateFlow<List<Schedule>> = _schedulesForDevice

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        loadSchedules()
    }

    private fun loadSchedules() {
        viewModelScope.launch {
            _isLoading.value = true
            scheduleUseCase.allSchedules.collect { _schedules.value = it }
            scheduleUseCase.enabledSchedules.collect { _enabledSchedules.value = it }
            scheduleUseCase.upcomingSchedules.collect { _upcomingSchedules.value = it }
            _isLoading.value = false
        }
    }

    fun loadSchedulesForDevice(deviceId: String) {
        viewModelScope.launch {
            scheduleUseCase.getSchedulesForDevice(deviceId).collect { _schedulesForDevice.value = it }
        }
    }

    fun createTimer(device: Device, name: String, action: Timer.TimerAction, at: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                scheduleUseCase.createTimer(device.id, name, action, at)
            } catch (e: Exception) {
                _error.value = "Erro ao criar timer: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createDailySchedule(
        device: Device,
        name: String,
        action: Schedule.ScheduleAction,
        at: Long, // hora do dia em millis desde meia-noite
        days: List<Int> = List(7) { it }
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                scheduleUseCase.createDailySchedule(device.id, name, action, at, days)
            } catch (e: Exception) {
                _error.value = "Erro ao criar agendamento: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createWeeklySchedule(
        device: Device,
        name: String,
        action: Schedule.ScheduleAction,
        at: Long,
        days: List<Int>
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                scheduleUseCase.createWeeklySchedule(device.id, name, action, at, days)
            } catch (e: Exception) {
                _error.value = "Erro ao criar agendamento: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createSunSchedule(
        device: Device,
        name: String,
        action: Schedule.ScheduleAction,
        trigger: Schedule.Trigger.SunTrigger,
        offsetMinutes: Int = 0
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                scheduleUseCase.createSunSchedule(device.id, name, action, trigger, offsetMinutes)
            } catch (e: Exception) {
                _error.value = "Erro ao criar agendamento: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateSchedule(schedule: Schedule) {
        viewModelScope.launch {
            scheduleUseCase.updateSchedule(schedule)
        }
    }

    fun deleteSchedule(id: Long) {
        viewModelScope.launch {
            scheduleUseCase.deleteSchedule(id)
        }
    }

    fun setEnabled(id: Long, enabled: Boolean) {
        viewModelScope.launch {
            scheduleUseCase.setEnabled(id, enabled)
        }
    }

    fun getNextExecution(schedule: Schedule): Long? {
        return schedule.nextExecutionTime
    }
}