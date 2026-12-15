package br.inatel.ogwandroid.services.ridesharing

import android.content.Context
import android.util.Log
import br.inatel.ogwandroid.R
import br.inatel.ogwandroid.services.network.ridesharing.RideSharingApiService
import br.inatel.ogwandroid.services.network.ridesharing.dto.DriverValidationRequest
import br.inatel.ogwandroid.services.network.ridesharing.dto.RideSharingApiDto
import br.inatel.ogwandroid.services.network.ridesharing.dto.RideSharingApiRequest
import br.inatel.ogwandroid.services.network.ridesharing.dto.RideSharingApiRequestWrapper
import br.inatel.ogwandroid.services.network.ridesharing.dto.RideSharingApiResponse
import javax.inject.Inject
import javax.inject.Singleton

sealed interface FetchRidesResult {
    data class Completed(val rides: List<RideSharingApiDto>) : FetchRidesResult
    data object TooManyRequests : FetchRidesResult
    data class Error(val title: String, val description: String) : FetchRidesResult
}

sealed interface RideStepResult {
    data class StepCompleted(val response: RideSharingApiResponse) : RideStepResult
    data object TooManyRequests : RideStepResult
    data class StepError(val title: String, val description: String) : RideStepResult
}

private const val TAG = "RideSharingManager"

@Singleton
class RideSharingManager @Inject constructor(
    private val context: Context,
    private val rideSharingApiService: RideSharingApiService,
) {
    suspend fun fetchRides(): FetchRidesResult {
        return try {
            val rides = rideSharingApiService.retrofitService.fetchRides()
            FetchRidesResult.Completed(rides)
        } catch (e: Exception) {
            FetchRidesResult.Error(
                title = context.getString(R.string.str_operation_failed),
                description = context.getString(R.string.str_failed_to_fetch_rides)
            )
        }
    }

    suspend fun executeStep1(
        rideId: String,
        transactionId: String,
        stepTicket: String
    ): RideStepResult {
        val request = RideSharingApiRequestWrapper(
            data = RideSharingApiRequest(
                rideId = rideId,
                transactionId = transactionId,
                step = 1,
                stepTicket = stepTicket
            )
        )
        return executeStepRequest(request)
    }

    suspend fun executeStep2(
        rideId: String,
        transactionId: String,
        stepTicket: String,
        driverPhoneNumber: String
    ): RideStepResult {
        val request = RideSharingApiRequestWrapper(
            data = RideSharingApiRequest(
                rideId = rideId,
                transactionId = transactionId,
                step = 2,
                stepTicket = stepTicket,
                driverValidationRequest = DriverValidationRequest(
                    phoneNumber = driverPhoneNumber
                )
            )
        )
        return executeStepRequest(request)
    }

    suspend fun executeStep3(
        rideId: String,
        transactionId: String,
        stepTicket: String,
        smsVerificationCode: String
    ): RideStepResult {
        val request = RideSharingApiRequestWrapper(
            data = RideSharingApiRequest(
                rideId = rideId,
                transactionId = transactionId,
                step = 3,
                stepTicket = stepTicket,
                driverValidationRequest = DriverValidationRequest(
                    smsVerificationCode = smsVerificationCode
                )
            )
        )
        return executeStepRequest(request)
    }

    private suspend fun executeStepRequest(request: RideSharingApiRequestWrapper): RideStepResult {
        return try {
            val response = rideSharingApiService.retrofitService.executeStep(request)
            if (response.isSuccessful) {
                response.body()?.let { rideSharingResponse ->
                    return RideStepResult.StepCompleted(rideSharingResponse)
                }
            } else if (response.code() == 429) {
                return RideStepResult.TooManyRequests
            }
            RideStepResult.StepError(
                title = context.getString(R.string.str_operation_failed),
                description = context.getString(R.string.str_ride_verification_failed)
            )
        } catch (e: Exception) {
            Log.e(TAG, "executeStepRequest failed", e)
            RideStepResult.StepError(
                title = context.getString(R.string.str_operation_failed),
                description = context.getString(R.string.str_ride_verification_failed)
            )
        }
    }
}
