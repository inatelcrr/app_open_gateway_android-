package br.inatel.ogwandroid.services.operations

import android.util.Log
import br.inatel.ogwandroid.database.dao.OpenGatewayOperationDao
import br.inatel.ogwandroid.database.entity.OpenGatewayLogEntity
import br.inatel.ogwandroid.database.entity.OpenGatewayOperationEntity
import br.inatel.ogwandroid.database.entity.OpenGatewayOperationEntityWithLogs
import br.inatel.ogwandroid.database.entity.toEntityWithLogs
import br.inatel.ogwandroid.services.network.operations.OperationsApiService
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "OperationsManager"

@Singleton
class OperationsManager @Inject constructor(
    private val operationsApiService: OperationsApiService,
    private val openGatewayOperationDao: OpenGatewayOperationDao
) {
    suspend fun fetchOperationsWithLogsAndSave(
        from: Long,
    ) {
       fetchOperationsFromApi(from)
    }

    private suspend fun fetchOperationsFromApi(
        from: Long,
        lastEvaluatedTimestamp: Long? = null
    ) {
        try {
            val response = operationsApiService.retrofitService.fetchOperations(
                from,
                System.currentTimeMillis(),
                5,
                lastEvaluatedTimestamp
            )

            if (response.isSuccessful) {
                response.body()?.let { operationsPaginatedResponse ->
                    val currentItems = operationsPaginatedResponse.operations.map { it.toEntityWithLogs() }

                    if (currentItems.isNotEmpty()) {
                        saveOpenGatewayOperationsWithLogs(currentItems)
                    }

                    if (operationsPaginatedResponse.hasMore && operationsPaginatedResponse.lastEvaluatedTimestamp != null) {
                        fetchOperationsFromApi(
                            from,
                            operationsPaginatedResponse.lastEvaluatedTimestamp
                        )
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "fetchOperationsFromApi failed", e)
        }
    }

    private suspend fun saveOpenGatewayOperationsWithLogs(openGatewayOperationEntityWithLogsList: List<OpenGatewayOperationEntityWithLogs>) {
        openGatewayOperationEntityWithLogsList.forEach { operation ->
            openGatewayOperationDao.saveOpenGatewayOperationWithLogs(operation)
        }
    }

    fun getAllOperationsFromDbFlow(): Flow<List<OpenGatewayOperationEntity>> {
        return openGatewayOperationDao.getOpenGatewayOperationsFlow()
    }

    suspend fun getLatestOpenGatewayOperation(): OpenGatewayOperationEntity? {
        return openGatewayOperationDao.getLatestOpenGatewayOperation()
    }

    fun getOperationByTransactionIdFromDb(transactionId: String): OpenGatewayOperationEntity {
        return openGatewayOperationDao.getOpenGatewayOperationByTransactionId(transactionId)
    }

    suspend fun deleteAllOperationsFromDb() {
        openGatewayOperationDao.deleteAllOperations()
    }

    fun getAllOperationLogsFromDb(operationTransactionId: String): List<OpenGatewayLogEntity> {
        return openGatewayOperationDao.getOpenGatewayOperationLogs(operationTransactionId)
    }

    suspend fun deleteAllOperationLogsFromDb() {
        openGatewayOperationDao.deleteAllOperationLogs()
    }
}
