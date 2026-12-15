package br.inatel.ogwandroid.services.configuration

import android.content.Context
import br.inatel.ogwandroid.services.authentication.AuthenticationManager
import br.inatel.ogwandroid.services.device.DeviceManager
import br.inatel.ogwandroid.services.network.authentication.AuthenticationRetrofitService
import br.inatel.ogwandroid.services.network.deleteuser.DeleteUserApiService
import br.inatel.ogwandroid.services.network.device.DeviceRetrofitService
import br.inatel.ogwandroid.services.network.kycmatch.KycMatchApiService
import br.inatel.ogwandroid.services.network.operations.OperationsApiService
import br.inatel.ogwandroid.services.network.ridesharing.RideSharingApiService
import br.inatel.ogwandroid.services.network.userphoneinfo.UserPhoneInfoApiService
import br.inatel.ogwandroid.services.preferences.EncryptedPreferencesManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ConfigurationAppManagerModule {
    @Provides
    @Singleton
    fun provideConfigurationAppManager(
        @ApplicationContext appContext: Context,
        authenticationManager: AuthenticationManager,
        encryptedPreferencesManager: EncryptedPreferencesManager,
        authenticationRetrofitService: AuthenticationRetrofitService,
        userPhoneInfoApiService: UserPhoneInfoApiService,
        kycMatchApiService: KycMatchApiService,
        deviceRetrofitService: DeviceRetrofitService,
        deviceManager: DeviceManager,
        operationsRetrofitService: OperationsApiService,
        deleteUserApiService: DeleteUserApiService,
        rideSharingApiService: RideSharingApiService
    ): ConfigurationAppManager {
        return ConfigurationAppManager(
            appContext,
            authenticationManager,
            encryptedPreferencesManager,
            authenticationRetrofitService,
            userPhoneInfoApiService,
            kycMatchApiService,
            deviceRetrofitService,
            deviceManager,
            operationsRetrofitService,
            deleteUserApiService,
            rideSharingApiService
        )
    }
}