package br.inatel.ogwandroid.services.device

import br.inatel.ogwandroid.services.network.device.DeviceRetrofitService
import br.inatel.ogwandroid.services.preferences.EncryptedPreferencesManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DeviceManagerModule {
    @Provides
    @Singleton
    fun provideDeviceManager(
        encryptedPreferencesManager: EncryptedPreferencesManager,
        deviceRetrofitService: DeviceRetrofitService
    ): DeviceManager {
        return DeviceManager(
            encryptedPreferencesManager,
            deviceRetrofitService
        )
    }
}