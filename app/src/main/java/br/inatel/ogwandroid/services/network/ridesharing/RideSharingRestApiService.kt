package br.inatel.ogwandroid.services.network.ridesharing

import br.inatel.ogwandroid.services.network.ridesharing.dto.RideSharingApiDto
import br.inatel.ogwandroid.services.network.ridesharing.dto.RideSharingApiRequestWrapper
import br.inatel.ogwandroid.services.network.ridesharing.dto.RideSharingApiResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface RideSharingRestApiService {
    @GET("genericdemo2")
    suspend fun fetchRides(): List<RideSharingApiDto>

    @POST("genericdemo2")
    suspend fun executeStep(@Body request: RideSharingApiRequestWrapper): Response<RideSharingApiResponse>
}
