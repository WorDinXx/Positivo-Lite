package com.positivo.lite.data.repository

import com.positivo.lite.data.local.AppDatabase
import com.positivo.lite.data.local.dao.ScheduleDao
import com.positivo.lite.domain.model.Schedule
import com.positivo.lite.domain.repository.ScheduleRepository as ScheduleRepositoryInterface
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScheduleRepository @Inject constructor(
    private val scheduleDao: ScheduleDao,
    private val database: AppDatabase
) : ScheduleRepositoryInterface {

    override val allSchedules: Flow<List<Schedule>> = scheduleDao.getAll()

    override val enabledSchedules: Flow<List<Schedule>> = scheduleDao.getEnabled()

    override val upcomingSchedules: Flow<List<Schedule>> = scheduleDao.getUpcoming(System.currentTimeMillis())

    override suspend fun getSchedule(id: Long): Schedule? = withContext(Dispatchers.IO) {
        scheduleDao.getById(id)
    }

    override suspend fun insertSchedule(schedule: Schedule): Long = withContext(Dispatchers.IO) {
        scheduleDao.insert(schedule)
    }

    override suspend fun updateSchedule(schedule: Schedule) = withContext(Dispatchers.IO) {
        scheduleDao.update(schedule)
    }

    override suspend fun deleteSchedule(id: Long) = withContext(Dispatchers.IO) {
        scheduleDao.deleteById(id)
    }

    override suspend fun deleteSchedule(schedule: Schedule) = withContext(Dispatchers.IO) {
        scheduleDao.delete(schedule)
    }

    override suspend fun deleteAllSchedules() = withContext(Dispatchers.IO) {
        scheduleDao.deleteAll()
    }

    override suspend fun getSchedulesForDevice(deviceId: String): Flow<List<Schedule>> = scheduleDao.getByDeviceId(deviceId)

    override suspend fun getNextExecution(schedule: Schedule): Long? = withContext(Dispatchers.IO) {
        schedule.nextExecutionTime
    }
}