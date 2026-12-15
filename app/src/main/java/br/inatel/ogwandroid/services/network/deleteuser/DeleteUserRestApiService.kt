package br.inatel.ogwandroid.services.network.deleteuser

import br.inatel.ogwandroid.services.network.deleteuser.dto.DeleteUserApiResponse
import retrofit2.Response
import retrofit2.http.DELETE

interface DeleteUserRestApiService {
    @DELETE("deleteuserphone")
    suspend fun deleteUser(): Response<DeleteUserApiResponse>
}