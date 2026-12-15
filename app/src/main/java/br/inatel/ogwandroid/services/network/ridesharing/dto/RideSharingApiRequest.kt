package br.inatel.ogwandroid.services.network.ridesharing.dto

import kotlinx.serialization.Serializable

@Serializable
data class DriverValidationRequest(
    val phoneNumber: String? = null,
    val smsVerificationCode: String? = null
)

@Serializable
data class RideSharingApiRequest(
    val rideId: String,
    val transactionId: String,
    val step: Int,
    val stepTicket: String,
    val driverValidationRequest: DriverValidationRequest? = null
)

@Serializable
data class RideSharingApiRequestWrapper(
    val data: RideSharingApiRequest
)
