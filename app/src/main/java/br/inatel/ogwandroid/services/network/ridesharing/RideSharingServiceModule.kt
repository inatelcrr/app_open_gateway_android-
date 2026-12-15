package br.inatel.ogwandroid.services.network.ridesharing

import br.inatel.ogwandroid.services.network.core.ApiAuthorizationInterceptor
import br.inatel.ogwandroid.services.network.core.RateLimitInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RideSharingServiceModule {
    @Provides
    @Singleton
    fun provideRideSharingApiService(
        rateLimitInterceptor: RateLimitInterceptor,
        apiAuthorizationInterceptor: ApiAuthorizationInterceptor
    ): RideSharingApiService {
        return RideSharingApiService(rateLimitInterceptor, apiAuthorizationInterceptor)
    }
}
