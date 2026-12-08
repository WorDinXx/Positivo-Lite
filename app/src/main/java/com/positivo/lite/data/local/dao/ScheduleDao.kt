package com.positivo.lite.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.positivo.lite.domain.model.Schedule
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(schedule: Schedule): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(schedules: List<Schedule>)

    @Update
    suspend fun update(schedule: Schedule): Int

    @Delete
    suspend fun delete(schedule: Schedule)

    @Query("DELETE FROM schedules WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("SELECT * FROM schedules WHERE deviceId = :deviceId ORDER BY time ASC")
    fun getByDevice(deviceId: String): Flow<List<Schedule>>

    @Query("SELECT * FROM schedules WHERE deviceId = :deviceId AND enabled = 1 ORDER BY time ASC")
    fun getEnabledByDevice(deviceId: String): Flow<List<Schedule>>

    @Query("SELECT * FROM schedules WHERE enabled = 1 ORDER BY time ASC")
    fun getAllEnabled(): Flow<List<Schedule>>

    @Query("SELECT * FROM schedules WHERE id = :id")
    suspend fun getById(id: Long): Schedule?

    @Query("UPDATE schedules SET enabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: Long, enabled: Boolean)

    @Query("DELETE FROM schedules WHERE deviceId = :deviceId")
    suspend fun deleteByDeviceId(deviceId: String): Int

    @Query("DELETE FROM schedules")
    suspend fun deleteAll()
}