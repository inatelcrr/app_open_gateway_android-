package br.inatel.ogwandroid.services.network.userphoneinfo

import br.inatel.ogwandroid.services.network.userphoneinfo.dto.UserPhoneInfoApiResponse
import retrofit2.http.GET
import retrofit2.Response

interface UserPhoneInfoRestApiService {
    @GET("userphonesinfo")
    suspend fun getUserPhoneInfo(): Response<UserPhoneInfoApiResponse>
}