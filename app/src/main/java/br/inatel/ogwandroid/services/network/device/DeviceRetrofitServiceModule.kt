package br.inatel.ogwandroid.services.network.device

import br.inatel.ogwandroid.services.network.core.ApiAuthorizationInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DeviceRetrofitServiceModule {

    @Provides
    @Singleton
    fun provideDeviceRetrofitService(
        apiAuthorizationInterceptor: ApiAuthorizationInterceptor
    ): DeviceRetrofitService {
        return DeviceRetrofitService(apiAuthorizationInterceptor)
    }
}
