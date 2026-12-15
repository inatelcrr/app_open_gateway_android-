package br.inatel.ogwandroid.services.network.core

import android.content.Context
import br.inatel.ogwandroid.R
import br.inatel.ogwandroid.services.authentication.AuthenticationManager
import br.inatel.ogwandroid.services.network.core.dto.BlockageType
import br.inatel.ogwandroid.services.network.core.dto.ThrottlingApiResponse
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RateLimitInterceptor @Inject constructor(
    private val context: Context,
    private val errorDispatcher: GlobalErrorDispatcher,
    private val authenticationManager: AuthenticationManager,
    private val scope: CoroutineScope
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val response = chain.proceed(chain.request())

        if (response.code == 429) {
            val throttlingApiResponse = Gson().fromJson(response.peekBody(1024).string(), ThrottlingApiResponse::class.java)

            val errorMessage = when(throttlingApiResponse.blockageType) {
                BlockageType.TEMPORARILY -> {
                    context.getString(R.string.str_too_many_requests) to context.getString(R.string.str_your_user_was_temporarily_blocked)
                }
                BlockageType.PERMANENT -> {
                    context.getString(R.string.str_too_many_requests) to context.getString(R.string.str_your_user_was_permanently_blocked)
                }
                else -> {
                    context.getString(R.string.str_too_many_requests) to context.getString(R.string.str_try_again_later)
                }
            }

            runBlocking {
                authenticationManager.signOut()
            }

            scope.launch {
                errorDispatcher.emitRateLimitError(
                    title = errorMessage.first,
                    message = errorMessage.second
                )
            }
        }
        return response
    }
}