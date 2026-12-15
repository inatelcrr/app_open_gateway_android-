package br.inatel.ogwandroid.services.network.operations.dto

import kotlinx.serialization.Serializable

@Serializable
data class OperationsPaginatedResponse(
    val operations: List<OpenGatewayOperationApiResponse>,
    val lastEvaluatedTimestamp: Long? = null,
    val hasMore: Boolean
)

@Serializable
data class OpenGatewayOperationApiResponse(
    val phoneNumber: String,
    val mobileCarrier: String,
    val createdAt: Long,
    val transactionId: String,
    val operationType: String,
    val status: String,
    val totalCost: Double,
    val openGatewayLogs: List<OpenGatewayLogApiResponse>
)

@Serializable
data class OpenGatewayLogApiResponse(
    val type: String,
    val timestamp: Long,
    val cost: Double,
    val data: String
)