package br.inatel.ogwandroid.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import br.inatel.ogwandroid.database.entity.OpenGatewayLogEntity
import br.inatel.ogwandroid.database.entity.OpenGatewayOperationEntity
import br.inatel.ogwandroid.database.entity.OpenGatewayOperationEntityWithLogs
import kotlinx.coroutines.flow.Flow

@Dao
interface OpenGatewayOperationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOperation(operation: OpenGatewayOperationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(logs: OpenGatewayLogEntity)

    @Transaction
    @Query("SELECT * FROM OpenGatewayOperationEntity ORDER BY createdAt DESC")
    fun getOpenGatewayOperations(): List<OpenGatewayOperationEntity>

    @Transaction
    @Query("SELECT * FROM OpenGatewayOperationEntity ORDER BY createdAt DESC")
    fun getOpenGatewayOperationsFlow(): Flow<List<OpenGatewayOperationEntity>>

    @Transaction
    @Query("SELECT * FROM OpenGatewayOperationEntity ORDER BY createdAt DESC LIMIT 1")
    suspend fun getLatestOpenGatewayOperation(): OpenGatewayOperationEntity?

    @Transaction
    @Query("SELECT * FROM OpenGatewayOperationEntity WHERE transactionId = :transactionId")
    fun getOpenGatewayOperationByTransactionId(transactionId: String): OpenGatewayOperationEntity

    @Transaction
    @Query("SELECT * FROM OpenGatewayLogEntity WHERE operationTransactionId = :operationTransactionId ORDER BY timestamp DESC")
    fun getOpenGatewayOperationLogs(operationTransactionId: String): List<OpenGatewayLogEntity>

    @Transaction
    @Query("SELECT * FROM OpenGatewayLogEntity WHERE logId = :logId")
    fun getOpenGatewayOperationLogByLogId(logId: String): OpenGatewayLogEntity

    @Transaction
    @Query("DELETE FROM OpenGatewayOperationEntity")
    suspend fun deleteAllOperations()

    @Transaction
    @Query("DELETE FROM OpenGatewayLogEntity")
    suspend fun deleteAllOperationLogs()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    @Transaction
    suspend fun saveOpenGatewayOperationWithLogs(openGatewayOperationEntityWithLogs: OpenGatewayOperationEntityWithLogs) {
        insertOperation(openGatewayOperationEntityWithLogs.operation)

        openGatewayOperationEntityWithLogs.logs.forEach { log ->
            insertLog(log)
        }
    }
}
