package br.inatel.ogwandroid.services.network.core

import br.inatel.ogwandroid.services.authentication.AuthenticationManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Singleton

@Singleton
class ApiAuthorizationInterceptor(
    private val authenticationManager: AuthenticationManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        var request = chain.request()
        val accessToken = runBlocking(Dispatchers.IO) {
            authenticationManager.getAccessToken()
        }
        accessToken?.let { token ->
            request = request.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        }
        return chain.proceed(request)
    }
}
