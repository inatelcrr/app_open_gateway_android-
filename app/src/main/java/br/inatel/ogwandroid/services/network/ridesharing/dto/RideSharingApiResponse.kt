package br.inatel.ogwandroid.services.network.ridesharing.dto

import kotlinx.serialization.Serializable

@Serializable
data class PassengerVerifications(
    val phoneNumberVerified: Boolean? = null,
    val simSwapValid: Boolean? = null,
    val deviceSwapValid: Boolean? = null,
    val userRegistrationValid: Boolean? = null,
    val approved: Boolean? = null
)

@Serializable
data class DriverVerifications(
    val simSwaped: Boolean? = null,
    val deviceSwaped: Boolean? = null,
    val callInProgress: Boolean? = null,
    val inboundCall: Boolean? = null,
    val callDuration: Long? = null,
    val callStartTime: Long? = null
)

enum class RideSharingErrorStatus {
    NONE,
    TRANSACTION_NOT_FOUND,
    WRONG_FLOW_TYPE,
    WRONG_PHONE_NUMBER,
    NO_AUTHORIZATION_CODE,
    RIDE_NOT_FOUND,
    PASSENGER_REGISTRATION_NOT_FOUND,
    PASSENGER_NAME_NOT_MATCH,
    PASSENGER_DOCUMENT_NOT_MATCH,
    PASSENGER_VERIFICATIONS_FAILED,
    MISSING_DRIVER_PHONE_NUMBER,
    FAILED_TO_SEND_SMS_CODE_VERIFICATION,
    DRIVER_PHONE_NUMBER_SMS_CODE_VERIFICATION_FAILED,
    INVALID_REQUEST_BODY,
    USER_BLOCKED,
    FAILED_RESOLVING_DRIVER_CARRIER,
    MISSING_SMS_VERIFICATION_CODE
}

@Serializable
data class RideSharingApiResponse(
    val rideId: String,
    val passengerVerifications: PassengerVerifications? = null,
    val driverVerifications: DriverVerifications? = null,
    val nextStepTicket: String? = null,
    val errorStatus: RideSharingErrorStatus
)
