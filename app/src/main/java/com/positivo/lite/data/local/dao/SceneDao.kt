package com.positivo.lite.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.positivo.lite.domain.model.Scene
import kotlinx.coroutines.flow.Flow

@Dao
interface SceneDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(scene: Scene): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(scenes: List<Scene>)

    @Update
    suspend fun update(scene: Scene): Int

    @Delete
    suspend fun delete(scene: Scene)

    @Query("DELETE FROM scenes WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("SELECT * FROM scenes ORDER BY name ASC")
    fun getAll(): Flow<List<Scene>>

    @Query("SELECT * FROM scenes WHERE isBuiltIn = 0 ORDER BY name ASC")
    fun getCustom(): Flow<List<Scene>>

    @Query("SELECT * FROM scenes WHERE isBuiltIn = 1 ORDER BY name ASC")
    fun getBuiltIn(): Flow<List<Scene>>

    @Query("SELECT * FROM scenes WHERE id = :id")
    suspend fun getById(id: Long): Scene?

    @Query("DELETE FROM scenes WHERE isBuiltIn = 0")
    suspend fun deleteAllCustom(): Int

    @Query("DELETE FROM scenes")
    suspend fun deleteAll()
}