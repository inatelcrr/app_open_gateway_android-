package br.inatel.ogwandroid.services.network.userphoneinfo.dto

import kotlinx.serialization.Serializable

enum class UserPhoneInfoBlockedReason {
    NONE, TOO_MANY_ATTEMPTS
}

enum class UserPhoneInfoGrantedScope {
    READ, READ_WRITE
}

@Serializable
data class UserPhoneInfoApiResponse(
    val id: String,
    val phoneNumber: String,
    val group: String,
    val mobileCarrier: String,
    val isBlocked: Boolean,
    val blockedReason: UserPhoneInfoBlockedReason,
    val createdAt: Long,
    val grantedScope: UserPhoneInfoGrantedScope? = null,
    val latestOpenGatewayVerification: Long? = null,
    val isSimSwapValid: Boolean? = null,
    val latestSimSwapChange: Long? = null,
    val isDeviceSwapValid: Boolean? = null,
    val latestDeviceSwap: Long? = null,
    val isNumberVerificationValid: Boolean? = null
)