package com.positivo.lite.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.positivo.lite.data.local.converter.Converters
import com.positivo.lite.data.local.dao.DeviceDao
import com.positivo.lite.data.local.dao.ScheduleDao
import com.positivo.lite.data.local.dao.SceneDao
import com.positivo.lite.domain.model.Device
import com.positivo.lite.domain.model.Schedule
import com.positivo.lite.domain.model.Scene

@Database(
    entities = [Device::class, Schedule::class, Scene::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun deviceDao(): DeviceDao
    abstract fun scheduleDao(): ScheduleDao
    abstract fun sceneDao(): SceneDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "positivo_lite.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}