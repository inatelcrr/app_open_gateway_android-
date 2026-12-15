package br.inatel.ogwandroid.services.deleteuser

import br.inatel.ogwandroid.services.network.deleteuser.DeleteUserApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class DeleteUserManagerModule {
    @Provides
    @Singleton
    fun provideDeleteUserManager(
        deleteUserApiService: DeleteUserApiService
    ): DeleteUserManager {
        return DeleteUserManager(deleteUserApiService)
    }
}