package br.inatel.ogwandroid.services.tips

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object TipsManagerModule {
    @Provides
    @Singleton
    fun provideTipsManager(
        @ApplicationContext applicationContext: Context,
    ): TipsManager {
        return TipsManager(applicationContext)
    }
}