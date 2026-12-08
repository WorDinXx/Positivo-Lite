package com.positivo.lite.di

import com.positivo.lite.data.repository.DeviceRepository
import com.positivo.lite.data.repository.SceneRepository
import com.positivo.lite.data.repository.ScheduleRepository
import com.positivo.lite.domain.repository.DeviceRepository as DeviceRepositoryInterface
import com.positivo.lite.domain.repository.SceneRepository as SceneRepositoryInterface
import com.positivo.lite.domain.repository.ScheduleRepository as ScheduleRepositoryInterface
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideDeviceRepository(impl: DeviceRepository): DeviceRepositoryInterface = impl

    @Provides
    @Singleton
    fun provideSceneRepository(impl: SceneRepository): SceneRepositoryInterface = impl

    @Provides
    @Singleton
    fun provideScheduleRepository(impl: ScheduleRepository): ScheduleRepositoryInterface = impl
}