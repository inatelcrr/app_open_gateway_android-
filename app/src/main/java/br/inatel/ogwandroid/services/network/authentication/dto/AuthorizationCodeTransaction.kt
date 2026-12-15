package br.inatel.ogwandroid.services.network.authentication.dto

import kotlinx.serialization.Serializable

@Serializable
data class AuthorizationCodeTransactionRequest(
    val phoneNumber: String,
    val deviceType: String,
    val flowType: AuthorizationCodeFlow
)

@Serializable
data class AuthorizationCodeTransactionResponse(
    val transactionId: String,
    val expiresInSeconds: Int,
    val mobileCarrier: String,
    val baseUrl: String,
    val apiUrl: String,
    val clientId: String,
    val state: String,
    val stepTicket: String? = null,
    val resolvedFlow: ResolvedFlow? = null
)

@Serializable
data class SignInAnswerWithAuthorizationCode(
    val transactionId: String,
    val flowType: AuthorizationCodeFlow,
    val authorizationCodeCds: String? = null,
    val subscription1: Boolean
)

enum class AuthorizationCodeFlow {
    SIGNIN, SIGNIN_CD, SIGNUP, SIGNUP_CD, PHONE_NUMBER_VERIFICATION, PHONE_NUMBER_ASSOCIATION, DEMO1, PIX_TRANSFER, KYC_MATCH, RIDE_SHARING, OTHER
}

enum class ResolvedFlow {
    FLOW_A, FLOW_B
}

@Serializable
data class AuthorizationCodeStateRequest(
    val phoneNumber: String,
    val transactionId: String,
    val authorizationCodeFlow: AuthorizationCodeFlow
)