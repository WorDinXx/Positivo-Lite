package com.positivo.lite.di

import android.content.Context
import androidx.room.Room
import com.positivo.lite.data.local.AppDatabase
import com.positivo.lite.data.local.dao.DeviceDao
import com.positivo.lite.data.local.dao.ScheduleDao
import com.positivo.lite.data.local.dao.SceneDao
import com.positivo.lite.data.local.prefs.AppPreferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@dagger.hilt.android.qualifiers.ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getInstance(context)
    }

    @Provides
    @Singleton
    fun provideDeviceDao(database: AppDatabase): DeviceDao = database.deviceDao()

    @Provides
    @Singleton
    fun provideScheduleDao(database: AppDatabase): ScheduleDao = database.scheduleDao()

    @Provides
    @Singleton
    fun provideSceneDao(database: AppDatabase): SceneDao = database.sceneDao()

    @Provides
    @Singleton
    fun provideAppPreferences(@dagger.hilt.android.qualifiers.ApplicationContext context: Context): AppPreferences {
        return AppPreferences(context)
    }
}