package br.inatel.ogwandroid.services.network.kycmatch

import br.inatel.ogwandroid.services.network.kycmatch.dto.KycMatchApiRequest
import br.inatel.ogwandroid.services.network.kycmatch.dto.KycMatchApiResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface KycMatchRestApiService {
    @POST("kycmatch")
    suspend fun validateKycMatch(@Body kycMatchApiRequest: KycMatchApiRequest): Response<KycMatchApiResponse>

    @GET("kycmatch")
    suspend fun fetchKycMatch(): Response<KycMatchApiResponse>
}