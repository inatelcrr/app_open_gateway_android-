package br.inatel.ogwandroid.services.network.authentication

import br.inatel.ogwandroid.services.network.authentication.dto.AuthorizationCodeTransactionRequest
import br.inatel.ogwandroid.services.network.authentication.dto.AuthorizationCodeTransactionResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface AuthenticationApiService {
    @POST("authorizationcodetransactions")
    suspend fun callAuthorizationCodeTransactionAPI(
        @Body request: AuthorizationCodeTransactionRequest,
        @Header("Content-Type") contentType: String = "application/json"
    ): Response<AuthorizationCodeTransactionResponse>
}