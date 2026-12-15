package br.inatel.ogwandroid.services.network.kycmatch

import br.inatel.ogwandroid.services.network.core.ApiAuthorizationInterceptor
import br.inatel.ogwandroid.services.network.core.RateLimitInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object KycMatchServiceModule {
    @Provides
    @Singleton
    fun provideKycMatchApiServiceRetrofitService(
        rateLimitInterceptor: RateLimitInterceptor,
        apiAuthorizationInterceptor: ApiAuthorizationInterceptor
    ): KycMatchApiService {
        return KycMatchApiService(rateLimitInterceptor, apiAuthorizationInterceptor)
    }
}