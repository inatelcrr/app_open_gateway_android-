package br.inatel.ogwandroid.services.network.device.dto

import kotlinx.serialization.Serializable

@Serializable
data class DeviceRegistrationResponse(
    val message: String,
    val apiRequestId: String
)