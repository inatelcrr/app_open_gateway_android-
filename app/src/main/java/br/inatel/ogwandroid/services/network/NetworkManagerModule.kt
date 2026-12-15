package br.inatel.ogwandroid.services.network

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkManagerModule {
    @Provides
    @Singleton
    fun provideNetworkManager(
        @ApplicationContext applicationContext: Context,
    ): NetworkManager {
        return NetworkManager(
            applicationContext
        )
    }
}