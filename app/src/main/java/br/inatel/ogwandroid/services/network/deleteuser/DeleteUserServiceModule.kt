package br.inatel.ogwandroid.services.network.deleteuser

import br.inatel.ogwandroid.services.network.core.ApiAuthorizationInterceptor
import br.inatel.ogwandroid.services.network.core.RateLimitInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DeleteUserServiceModule {
    @Provides
    @Singleton
    fun provideDeleteUserRetrofitService(
        rateLimitInterceptor: RateLimitInterceptor,
        apiAuthorizationInterceptor: ApiAuthorizationInterceptor
    ): DeleteUserApiService {
        return DeleteUserApiService(rateLimitInterceptor, apiAuthorizationInterceptor)
    }
}