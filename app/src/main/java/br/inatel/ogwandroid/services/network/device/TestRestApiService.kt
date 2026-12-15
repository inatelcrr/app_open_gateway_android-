package br.inatel.ogwandroid.services.network.device

import br.inatel.ogwandroid.services.network.device.dto.DeviceManagementApiRequest
import br.inatel.ogwandroid.services.network.device.dto.DeviceRegistrationResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.Header
import retrofit2.http.POST

interface DeviceApiService {
    @POST("devices")
    suspend fun registerDevice(
        @Header("username") username: String,
        @Body deviceManagementApiRequest: DeviceManagementApiRequest
    ): Response<DeviceRegistrationResponse>

    @DELETE("devices")
    suspend fun unregisterDevice(
        @Header("username") username: String,
        @Header("registrationtoken") registrationToken: String,
    ): Response<DeviceRegistrationResponse>
}