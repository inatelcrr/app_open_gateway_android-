package br.inatel.ogwandroid.services.network.operations

import br.inatel.ogwandroid.services.network.core.ApiAuthorizationInterceptor
import br.inatel.ogwandroid.services.network.core.RateLimitInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object OperationsServiceModule {
    @Provides
    @Singleton
    fun provideOperationsApiService(
        rateLimitInterceptor: RateLimitInterceptor,
        apiAuthorizationInterceptor: ApiAuthorizationInterceptor
    ): OperationsApiService {
        return OperationsApiService(rateLimitInterceptor, apiAuthorizationInterceptor)
    }
}