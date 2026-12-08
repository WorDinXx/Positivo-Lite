package com.positivo.lite.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.positivo.lite.domain.model.Device
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(device: Device): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(devices: List<Device>)

    @Update
    suspend fun update(device: Device): Int

    @Update
    suspend fun updateAll(devices: List<Device>)

    @Delete
    suspend fun delete(device: Device)

    @Query("DELETE FROM devices WHERE id = :id")
    suspend fun deleteById(id: String): Int

    @Query("SELECT * FROM devices ORDER BY sortOrder ASC, name ASC")
    fun getAll(): Flow<List<Device>>

    @Query("SELECT * FROM devices ORDER BY sortOrder ASC, name ASC")
    suspend fun getAllOnce(): List<Device>

    @Query("SELECT * FROM devices WHERE id = :id")
    suspend fun getById(id: String): Device?

    @Query("SELECT * FROM devices WHERE isOnline = 1 ORDER BY sortOrder ASC, name ASC")
    fun getOnline(): Flow<List<Device>>

    @Query("SELECT * FROM devices WHERE isFavorite = 1 ORDER BY sortOrder ASC, name ASC")
    fun getFavorites(): Flow<List<Device>>

    @Query("SELECT * FROM devices WHERE groupId = :groupId ORDER BY sortOrder ASC, name ASC")
    fun getByGroup(groupId: String): Flow<List<Device>>

    @Query("UPDATE devices SET isOnline = :isOnline, lastSeen = :lastSeen WHERE id = :id")
    suspend fun updateOnlineStatus(id: String, isOnline: Boolean, lastSeen: String)

    @Query("UPDATE devices SET sortOrder = :sortOrder WHERE id = :id")
    suspend fun updateSortOrder(id: String, sortOrder: Int)

    @Query("UPDATE devices SET name = :name WHERE id = :id")
    suspend fun updateName(id: String, name: String)

    @Query("UPDATE devices SET localKey = :localKey WHERE id = :id")
    suspend fun updateLocalKey(id: String, localKey: String)

    @Query("UPDATE devices SET ip = :ip WHERE id = :id")
    suspend fun updateIp(id: String, ip: String)

    @Query("UPDATE devices SET groupId = :groupId WHERE id = :id")
    suspend fun updateGroupId(id: String, groupId: String?)

    @Query("UPDATE devices SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: String, isFavorite: Boolean)

    @Query("DELETE FROM devices")
    suspend fun deleteAll()
}