package br.inatel.ogwandroid.services.user

import android.content.Context
import android.util.Log
import br.inatel.ogwandroid.R
import br.inatel.ogwandroid.database.dao.UserPhoneInfoDao
import br.inatel.ogwandroid.database.entity.UserPhoneInfoEntity
import br.inatel.ogwandroid.services.kycmatch.FetchKycMatchApiResult
import br.inatel.ogwandroid.services.network.kycmatch.dto.KycMatchApiResponse
import br.inatel.ogwandroid.services.network.userphoneinfo.UserPhoneInfoApiService
import br.inatel.ogwandroid.services.network.userphoneinfo.dto.UserPhoneInfoApiResponse
import javax.inject.Inject
import javax.inject.Singleton

sealed interface FetchUserPhoneInfoApiResult {
    data class FetchUserPhoneInfoCompleted(val userPhoneInfoApiResponse: UserPhoneInfoApiResponse) : FetchUserPhoneInfoApiResult
    data object TooManyRequests : FetchUserPhoneInfoApiResult
    data class FetchUserPhoneInfoError(val title: String, val description: String) : FetchUserPhoneInfoApiResult
}

private const val TAG = "UserManager"

@Singleton
class UserManager @Inject constructor(
    private val context: Context,
    private val userPhoneInfoApiService: UserPhoneInfoApiService,
    private val userPhoneInfoDao: UserPhoneInfoDao
) {
    suspend fun fetchUserPhoneInfo(): FetchUserPhoneInfoApiResult {
        return try {
            val response = userPhoneInfoApiService.retrofitService.getUserPhoneInfo()
            if (response.isSuccessful) {
                response.body()?.let { userPhoneInfoApiResponse ->
                    return FetchUserPhoneInfoApiResult.FetchUserPhoneInfoCompleted(userPhoneInfoApiResponse)
                }
            } else if (response.code() == 429) {
                return FetchUserPhoneInfoApiResult.TooManyRequests
            }
            FetchUserPhoneInfoApiResult.FetchUserPhoneInfoError(
                title = context.getString(R.string.str_operation_failed),
                description = context.getString(R.string.str_failed_to_fetch_the_user_phone_info)
            )
        } catch (e: Exception) {
            Log.e(TAG, "fetchUserPhoneInfo failed", e)
            FetchUserPhoneInfoApiResult.FetchUserPhoneInfoError(
                title = context.getString(R.string.str_operation_failed),
                description = context.getString(R.string.str_failed_to_fetch_the_user_phone_info)
            )
        }
    }

    suspend fun getUserPhoneInfoFromDb(userName: String): UserPhoneInfoEntity? {
        return userPhoneInfoDao.getById(userName)
    }

    suspend fun persistUserPhoneInfo(apiResponse: UserPhoneInfoApiResponse): UserPhoneInfoEntity {
        val entity = UserPhoneInfoEntity(
            id = apiResponse.id,
            phoneNumber = apiResponse.phoneNumber,
            mobileCarrier = apiResponse.mobileCarrier,
            isBlocked = apiResponse.isBlocked,
            blockedReason = apiResponse.blockedReason,
            createdAt = apiResponse.createdAt,
            grantedScope = apiResponse.grantedScope,
            latestOpenGatewayVerification = apiResponse.latestOpenGatewayVerification,
            isSimSwapValid = apiResponse.isSimSwapValid,
            isDeviceSwapValid = apiResponse.isDeviceSwapValid,
            isNumberVerificationValid = apiResponse.isNumberVerificationValid
        )
        userPhoneInfoDao.insert(entity)
        return entity
    }

    suspend fun deleteUserPhoneInfoFromDb(userName: String) {
        userPhoneInfoDao.deleteById(userName)
    }
}