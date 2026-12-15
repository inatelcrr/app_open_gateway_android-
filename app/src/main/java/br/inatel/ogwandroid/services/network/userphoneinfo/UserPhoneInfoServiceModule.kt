package br.inatel.ogwandroid.services.network.userphoneinfo

import br.inatel.ogwandroid.services.network.core.ApiAuthorizationInterceptor
import br.inatel.ogwandroid.services.network.core.RateLimitInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UserPhoneInfoServiceModule {
    @Provides
    @Singleton
    fun provideUserPhoneInfoRetrofitService(
        rateLimitInterceptor: RateLimitInterceptor,
        apiAuthorizationInterceptor: ApiAuthorizationInterceptor
    ): UserPhoneInfoApiService {
        return UserPhoneInfoApiService(rateLimitInterceptor, apiAuthorizationInterceptor)
    }
}