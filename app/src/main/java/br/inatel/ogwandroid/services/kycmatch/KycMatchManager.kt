package br.inatel.ogwandroid.services.kycmatch

import android.content.Context
import android.util.Log
import br.inatel.ogwandroid.R
import br.inatel.ogwandroid.database.dao.KycMatchInfoDao
import br.inatel.ogwandroid.database.entity.KycMatchDataValidationInfo
import br.inatel.ogwandroid.database.entity.KycMatchInfoEntity
import br.inatel.ogwandroid.services.network.kycmatch.KycMatchApiService
import br.inatel.ogwandroid.services.network.kycmatch.dto.KycMatchApiRequest
import br.inatel.ogwandroid.services.network.kycmatch.dto.KycMatchApiResponse
import br.inatel.ogwandroid.services.network.kycmatch.dto.KycMatchDataValidationApiResponse
import javax.inject.Inject
import javax.inject.Singleton

sealed interface ValidateKycMatchApiResult {
    data class ValidateKycMatchCompleted(val kycMatchApiResponse: KycMatchApiResponse) : ValidateKycMatchApiResult
    data object TooManyRequests : ValidateKycMatchApiResult
    data class ValidateKycMatchError(val title: String, val description: String) : ValidateKycMatchApiResult
}

sealed interface FetchKycMatchApiResult {
    data class FetchKycMatchCompleted(val kycMatchApiResponse: KycMatchApiResponse) : FetchKycMatchApiResult
    data object TooManyRequests : FetchKycMatchApiResult
    data class FetchKycMatchError(val title: String, val description: String) : FetchKycMatchApiResult
}

private const val TAG = "KycMatchManager"

@Singleton
class KycMatchManager @Inject constructor(
    private val context: Context,
    private val kycMatchApiService: KycMatchApiService,
    private val kycMatchInfoDao: KycMatchInfoDao
) {
    suspend fun fetchKycMatch(): FetchKycMatchApiResult {
        return try {
            val response = kycMatchApiService.retrofitService.fetchKycMatch()
            if (response.isSuccessful) {
                response.body()?.let { kycMatchApiResponse ->
                    return FetchKycMatchApiResult.FetchKycMatchCompleted(kycMatchApiResponse)
                }
            } else if (response.code() == 429) {
                return FetchKycMatchApiResult.TooManyRequests
            }
            FetchKycMatchApiResult.FetchKycMatchError(
                title = context.getString(R.string.str_operation_failed),
                description = context.getString(R.string.str_failed_to_fetch_the_kyc_match)
            )
        } catch (e: Exception) {
            Log.e(TAG, "fetchKycMatch failed", e)
            FetchKycMatchApiResult.FetchKycMatchError(
                title = context.getString(R.string.str_operation_failed),
                description = context.getString(R.string.str_failed_to_fetch_the_kyc_match)
            )
        }
    }

    suspend fun validateKycMatch(kycMatchApiRequest: KycMatchApiRequest): ValidateKycMatchApiResult {
        return try {
            val response = kycMatchApiService.retrofitService.validateKycMatch(kycMatchApiRequest)
            if (response.isSuccessful) {
                response.body()?.let { kycMatchApiResponse ->
                    return ValidateKycMatchApiResult.ValidateKycMatchCompleted(kycMatchApiResponse)
                }
            } else if (response.code() == 429) {
                return ValidateKycMatchApiResult.TooManyRequests
            }
            ValidateKycMatchApiResult.ValidateKycMatchError(
                title = context.getString(R.string.str_operation_failed),
                description = context.getString(R.string.str_failed_to_fetch_the_kyc_match)
            )
        } catch (e: Exception) {
            Log.e(TAG, "validateKycMatch failed", e)
            ValidateKycMatchApiResult.ValidateKycMatchError(
                title = context.getString(R.string.str_operation_failed),
                description = context.getString(R.string.str_failed_to_fetch_the_kyc_match)
            )
        }
    }

    suspend fun getKycMatchInfoFromDb(userName: String): KycMatchInfoEntity? {
        return kycMatchInfoDao.getById(userName)
    }

    suspend fun persistKycMatchInfo(userName: String, kycMatchApiResponse: KycMatchApiResponse): KycMatchInfoEntity {
        val kycMatchInfoEntity = KycMatchInfoEntity(
            id = userName,
            validatedAt = kycMatchApiResponse.validatedAt,
            idDocument = this.kycMatchDataValidationApiResponseToKycMatchDataValidationInfo(kycMatchApiResponse.idDocument),
            address = this.kycMatchDataValidationApiResponseToKycMatchDataValidationInfo(kycMatchApiResponse.address),
            name = this.kycMatchDataValidationApiResponseToKycMatchDataValidationInfo(kycMatchApiResponse.name),
            givenName = this.kycMatchDataValidationApiResponseToKycMatchDataValidationInfo(kycMatchApiResponse.givenName),
            streetName = this.kycMatchDataValidationApiResponseToKycMatchDataValidationInfo(kycMatchApiResponse.streetName),
            streetNumber = this.kycMatchDataValidationApiResponseToKycMatchDataValidationInfo(kycMatchApiResponse.streetNumber),
            postalCode = this.kycMatchDataValidationApiResponseToKycMatchDataValidationInfo(kycMatchApiResponse.postalCode),
            region = this.kycMatchDataValidationApiResponseToKycMatchDataValidationInfo(kycMatchApiResponse.region),
            locality = this.kycMatchDataValidationApiResponseToKycMatchDataValidationInfo(kycMatchApiResponse.locality),
            country = this.kycMatchDataValidationApiResponseToKycMatchDataValidationInfo(kycMatchApiResponse.country),
            email = this.kycMatchDataValidationApiResponseToKycMatchDataValidationInfo(kycMatchApiResponse.email),
            birthdate = this.kycMatchDataValidationApiResponseToKycMatchDataValidationInfo(kycMatchApiResponse.birthdate),
            gender = this.kycMatchDataValidationApiResponseToKycMatchDataValidationInfo(kycMatchApiResponse.gender),
            houseNumberExtension = this.kycMatchDataValidationApiResponseToKycMatchDataValidationInfo(kycMatchApiResponse.houseNumberExtension),
            familyName = this.kycMatchDataValidationApiResponseToKycMatchDataValidationInfo(kycMatchApiResponse.familyName),
            nameKanaHankaku = this.kycMatchDataValidationApiResponseToKycMatchDataValidationInfo(kycMatchApiResponse.nameKanaHankaku),
            nameKanaZenkaku = this.kycMatchDataValidationApiResponseToKycMatchDataValidationInfo(kycMatchApiResponse.nameKanaZenkaku),
            middleNames = this.kycMatchDataValidationApiResponseToKycMatchDataValidationInfo(kycMatchApiResponse.middleNames),
            familyNameAtBirth = this.kycMatchDataValidationApiResponseToKycMatchDataValidationInfo(kycMatchApiResponse.familyNameAtBirth),
        )
        kycMatchInfoDao.insert(kycMatchInfoEntity)
        return kycMatchInfoEntity
    }

    suspend fun deleteKycMatchInfoInfoFromDb(userName: String) {
        kycMatchInfoDao.deleteById(userName)
    }

    private fun kycMatchDataValidationApiResponseToKycMatchDataValidationInfo(kycMatchDataValidationApiResponse: KycMatchDataValidationApiResponse?): KycMatchDataValidationInfo {
        if (kycMatchDataValidationApiResponse != null) {
            return KycMatchDataValidationInfo(
                content = kycMatchDataValidationApiResponse.content,
                match = kycMatchDataValidationApiResponse.match,
                matchScore = kycMatchDataValidationApiResponse.matchScore,
                isApproved = kycMatchDataValidationApiResponse.isApproved,
                isChecked = kycMatchDataValidationApiResponse.isChecked,
                isAvailable = kycMatchDataValidationApiResponse.isAvailable
            )
        } else {
            return KycMatchDataValidationInfo(
                content = "",
                match = false,
                matchScore = 0,
                isApproved = false,
                isChecked = false,
                isAvailable = false
            )
        }
    }
}