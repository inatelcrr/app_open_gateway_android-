package br.inatel.ogwandroid.services.operations

import br.inatel.ogwandroid.database.dao.OpenGatewayOperationDao
import br.inatel.ogwandroid.services.network.operations.OperationsApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object OperationsManagerModule {
    @Provides
    @Singleton
    fun provideOperationsManager(
        operationsApiService: OperationsApiService,
        openGatewayOperationDao: OpenGatewayOperationDao
    ): OperationsManager {
        return OperationsManager(operationsApiService, openGatewayOperationDao)
    }
}