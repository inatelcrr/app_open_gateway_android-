package br.inatel.ogwandroid.services.network.device

import br.inatel.ogwandroid.services.configuration.AppConfiguration
import br.inatel.ogwandroid.services.network.core.ApiAuthorizationInterceptor
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeviceRetrofitService @Inject constructor(
    private val apiAuthorizationInterceptor: ApiAuthorizationInterceptor
) {
    private var _retrofitService: DeviceApiService? = null
    val retrofitService: DeviceApiService
        get() = _retrofitService ?: throw IllegalStateException("Retrofit service not initialized")

    fun initialize(appConfiguration: AppConfiguration) {
        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .callTimeout(60, TimeUnit.SECONDS)
            .addInterceptor(apiAuthorizationInterceptor)
            .build()

        val retrofit = Retrofit.Builder()
            .addConverterFactory(Json.asConverterFactory("application/json".toMediaType()))
            .baseUrl(appConfiguration.mobileBaseUrl)
            .client(okHttpClient)
            .build()
        this._retrofitService = retrofit.create(DeviceApiService::class.java)
    }
}
