package br.inatel.ogwandroid.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import br.inatel.ogwandroid.services.network.operations.dto.OpenGatewayOperationApiResponse
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Entity
data class OpenGatewayOperationEntity(
    @PrimaryKey(autoGenerate = false)
    val transactionId: String,
    val phoneNumber: String,
    val mobileCarrier: String,
    val createdAt: Long,
    val operationType: String,
    val status: String,
    val totalCost: Double
)

@Entity
data class OpenGatewayLogEntity(
    @PrimaryKey(autoGenerate = false)
    val logId: String,
    val operationTransactionId: String,
    val type: String,
    val timestamp: Long,
    val cost: Double,
    val data: String
)

data class OpenGatewayOperationEntityWithLogs(
    val operation: OpenGatewayOperationEntity,
    val logs: List<OpenGatewayLogEntity>
)

@Serializable
sealed interface OpenGatewayLogData

@Serializable
data class OpenGatewayNumberVerificationData(
    val isValid: Boolean
) : OpenGatewayLogData

@Serializable
data class OpenGatewaySimSwapData(
    val isValid: Boolean = false,
    val latestChange: Long = 0
) : OpenGatewayLogData

@Serializable
data class OpenGatewaySimSwapCheckData(
    val swapped: Boolean
) : OpenGatewayLogData

@Serializable
data class OpenGatewayDeviceSwapData(
    val isValid: Boolean = false,
    val latestChange: Long = 0
) : OpenGatewayLogData

@Serializable
data class OpenGatewayDeviceSwapCheckData(
    val swapped: Boolean
) : OpenGatewayLogData

@Serializable
data class OpenGatewayKycMatchData(
    val isIdDocumentValid: Boolean,
    val nameMatchScore: Int
) : OpenGatewayLogData

@Serializable
data class OpenGatewayDeviceLocationCheckData(
    val isValid: Boolean = false,
    val verificationResult: Boolean = false,
    val lastLocationTime: Long? = null
) : OpenGatewayLogData

@Serializable
data class OpenGatewayMostFrequentLocationData(
    val isValid: Boolean,
    val score: Int
) : OpenGatewayLogData

@Serializable
data class OpenGatewaySms2faData(
    val isValid: Boolean,
    val authenticationId: String = ""
) : OpenGatewayLogData

@Serializable
data class OpenGatewayTenureData(
    val isValid: Boolean,
    val contractType: String
) : OpenGatewayLogData

@Serializable
data class OpenGatewayDeviceRoamingStatusData(
    val isValid: Boolean = false,
    val roaming: Boolean,
    val countryCode: Int,
    val timestamp: Long = 0,
) : OpenGatewayLogData

@Serializable
data class OpenGatewayAgeVerificationData(
    val isValid: Boolean,
    val ageCheck: Boolean,
    val timestamp: Long = 0,
) : OpenGatewayLogData

@Serializable
data class OpenGatewayScamSignalData(
    val callInProgress: Boolean,
    val inboundCall: Boolean? = null,
    val callDuration: Long? = null,
    val callStartTime: Long? = null
) : OpenGatewayLogData

@Serializable
data class OpenGatewayTelcoIndexData(
    val scoringValue: Int
) : OpenGatewayLogData

fun OpenGatewayLogEntity.parseData(): OpenGatewayLogData {
    val json = Json { ignoreUnknownKeys = true }
    return when (type) {
        "NUMBER_VERIFICATION" -> json.decodeFromString<OpenGatewayNumberVerificationData>(data)
        "SIM_SWAP" -> json.decodeFromString<OpenGatewaySimSwapData>(data)
        "SIM_SWAP_CHECK" -> json.decodeFromString<OpenGatewaySimSwapCheckData>(data)
        "DEVICE_SWAP" -> json.decodeFromString<OpenGatewayDeviceSwapData>(data)
        "DEVICE_SWAP_CHECK" -> json.decodeFromString<OpenGatewayDeviceSwapCheckData>(data)
        "KYC_MATCH" -> json.decodeFromString<OpenGatewayKycMatchData>(data)
        "DEVICE_LOCATION_CHECK" -> json.decodeFromString<OpenGatewayDeviceLocationCheckData>(data)
        "SMS_2FA", "SMS_2FA_SEND", "SMS_2FA_VALIDATE" -> json.decodeFromString<OpenGatewaySms2faData>(data)
        "TENURE" -> json.decodeFromString<OpenGatewayTenureData>(data)
        "MOST_FREQUENT_LOCATION" -> json.decodeFromString<OpenGatewayMostFrequentLocationData>(data)
        "DEVICE_ROAMING_STATUS" -> json.decodeFromString<OpenGatewayDeviceRoamingStatusData>(data)
        "AGE_VERIFICATION" -> json.decodeFromString<OpenGatewayAgeVerificationData>(data)
        "SCAM_SIGNAL" -> json.decodeFromString<OpenGatewayScamSignalData>(data)
        "TELCO_INDEX" -> json.decodeFromString<OpenGatewayTelcoIndexData>(data)
        else -> json.decodeFromString<OpenGatewayNumberVerificationData>(data)
    }
}

fun OpenGatewayOperationApiResponse.toEntity(): OpenGatewayOperationEntity {
    return OpenGatewayOperationEntity(
        transactionId = this.transactionId,
        phoneNumber = this.phoneNumber,
        mobileCarrier = this.mobileCarrier,
        createdAt = this.createdAt,
        operationType = this.operationType,
        status = this.status,
        totalCost = this.totalCost,
    )
}

fun OpenGatewayOperationApiResponse.toLogEntities(): List<OpenGatewayLogEntity> {
    return this.openGatewayLogs.map { openGatewayLog ->
        OpenGatewayLogEntity(
            logId = "${this.transactionId}-${openGatewayLog.type}-${openGatewayLog.timestamp}",
            operationTransactionId = this.transactionId,
            type = openGatewayLog.type,
            timestamp = openGatewayLog.timestamp,
            cost = openGatewayLog.cost,
            data = openGatewayLog.data
        )
    }
}

fun OpenGatewayOperationApiResponse.toEntityWithLogs(): OpenGatewayOperationEntityWithLogs {
    return OpenGatewayOperationEntityWithLogs(
        operation = this.toEntity(),
        logs = this.toLogEntities()
    )
}