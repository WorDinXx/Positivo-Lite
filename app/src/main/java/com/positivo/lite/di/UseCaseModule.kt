package com.positivo.lite.di

import com.positivo.lite.domain.usecase.ControlLightUseCase
import com.positivo.lite.domain.usecase.DiscoverDevicesUseCase
import com.positivo.lite.domain.usecase.PairDeviceUseCase
import com.positivo.lite.domain.usecase.ScheduleUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides
    @Singleton
    fun providePairDeviceUseCase(impl: PairDeviceUseCase): PairDeviceUseCase = impl

    @Provides
    @Singleton
    fun provideControlLightUseCase(impl: ControlLightUseCase): ControlLightUseCase = impl

    @Provides
    @Singleton
    fun provideDiscoverDevicesUseCase(impl: DiscoverDevicesUseCase): DiscoverDevicesUseCase = impl

    @Provides
    @Singleton
    fun provideScheduleUseCase(impl: ScheduleUseCase): ScheduleUseCase = impl
}