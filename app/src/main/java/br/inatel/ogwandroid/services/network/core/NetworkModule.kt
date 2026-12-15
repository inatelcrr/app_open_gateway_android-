package br.inatel.ogwandroid.services.network.core

import android.content.Context
import br.inatel.ogwandroid.services.authentication.AuthenticationManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Qualifier
import javax.inject.Singleton

@Retention(AnnotationRetention.BINARY)
@Qualifier
annotation class ApplicationScope

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    @ApplicationScope
    fun provideApplicationScope(): CoroutineScope {
        return CoroutineScope(SupervisorJob() + Dispatchers.Main)
    }

    @Provides
    @Singleton
    fun provideApiAuthorizationInterceptor(
        authenticationManager: AuthenticationManager
    ): ApiAuthorizationInterceptor {
        return ApiAuthorizationInterceptor(authenticationManager)
    }

    @Provides
    @Singleton
    fun provideRateLimitInterceptor(
        @ApplicationContext applicationContext: Context,
        authenticationManager: AuthenticationManager,
        globalErrorDispatcher: GlobalErrorDispatcher,
        @ApplicationScope applicationScope: CoroutineScope
    ): RateLimitInterceptor {
        return RateLimitInterceptor(applicationContext, globalErrorDispatcher, authenticationManager, applicationScope)
    }

    @Provides
    @Singleton
    fun provideGlobalErrorDispatcher(
    ): GlobalErrorDispatcher {
        return GlobalErrorDispatcher()
    }
}