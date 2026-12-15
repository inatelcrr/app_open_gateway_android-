package br.inatel.ogwandroid.services.kycmatch

import android.content.Context
import br.inatel.ogwandroid.database.dao.KycMatchInfoDao
import br.inatel.ogwandroid.services.network.kycmatch.KycMatchApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object KycMatchManagerModule {
    @Provides
    @Singleton
    fun provideKycMatchManager(
        @ApplicationContext applicationContext: Context,
        kycMatchApiService: KycMatchApiService,
        kycMatchInfoDao: KycMatchInfoDao
    ): KycMatchManager {
        return KycMatchManager(applicationContext, kycMatchApiService, kycMatchInfoDao)
    }
}