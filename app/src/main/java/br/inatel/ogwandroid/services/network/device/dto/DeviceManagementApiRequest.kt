package br.inatel.ogwandroid.services.network.device.dto

import kotlinx.serialization.Serializable

@Serializable
data class DeviceInfoApiRequest(
    val deviceOsType: String,
    val osVersion: String
)

@Serializable
data class DeviceManagementApiRequest(
    val registrationToken: String,
    val appVersion: String,
    val deviceInfo: DeviceInfoApiRequest
)