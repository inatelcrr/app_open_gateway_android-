package br.inatel.ogwandroid.services.authentication

import android.content.Context
import br.inatel.ogwandroid.services.network.NetworkManager
import br.inatel.ogwandroid.services.network.authentication.AuthenticationRetrofitService
import br.inatel.ogwandroid.services.preferences.EncryptedPreferencesManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthenticationManagerModule {
    @Provides
    @Singleton
    fun provideAuthenticationManager(
        @ApplicationContext applicationContext: Context,
        encryptedPreferencesManager: EncryptedPreferencesManager,
        authenticationRetrofitService: AuthenticationRetrofitService,
        networkManager: NetworkManager,
    ): AuthenticationManager {
        return AuthenticationManager(
            applicationContext,
            encryptedPreferencesManager,
            authenticationRetrofitService,
            networkManager,
        )
    }
}