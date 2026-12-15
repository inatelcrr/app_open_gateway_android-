package br.inatel.ogwandroid.services.network.operations

import br.inatel.ogwandroid.services.network.operations.dto.OperationsPaginatedResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface OperationsRestApiService {
    @GET("operations")
    suspend fun fetchOperations(
        @Query("from") from: Long,
        @Query("to") to: Long,
        @Query("limit") limit: Int,
        @Query("lastEvaluatedTimestamp") lastTimestamp: Long? = null
    ): Response<OperationsPaginatedResponse>
}