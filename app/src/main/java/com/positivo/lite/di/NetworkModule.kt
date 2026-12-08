package com.positivo.lite.di

import com.positivo.lite.data.network.discovery.DiscoveryService
import com.positivo.lite.data.network.tuya.PairingProtocol
import com.positivo.lite.data.network.tuya.TuyaProtocol
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideDiscoveryService(): DiscoveryService {
        // DiscoveryService is created via Hilt injection (has @Inject constructor)
        // This is just for documentation - Hilt will auto-provide it
        throw UnsupportedOperationException("Use Hilt injection")
    }

    @Provides
    @Singleton
    fun providePairingProtocol(): PairingProtocol = PairingProtocol()

    @Provides
    @TuyaProtocolQual
    fun provideTuyaProtocol(device: com.positivo.lite.domain.model.Device): TuyaProtocol {
        return TuyaProtocol(device)
    }
}