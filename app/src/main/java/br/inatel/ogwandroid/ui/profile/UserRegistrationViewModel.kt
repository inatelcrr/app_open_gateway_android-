package br.inatel.ogwandroid.ui.profile

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.inatel.ogwandroid.R
import br.inatel.ogwandroid.database.entity.KycMatchInfoEntity
import br.inatel.ogwandroid.services.authentication.AuthenticationManager
import br.inatel.ogwandroid.services.authentication.AuthorizationCodeTransactionResult
import br.inatel.ogwandroid.services.kycmatch.FetchKycMatchApiResult
import br.inatel.ogwandroid.services.kycmatch.KycMatchManager
import br.inatel.ogwandroid.services.network.NetworkManager
import br.inatel.ogwandroid.services.network.authentication.dto.AuthorizationCodeFlow
import br.inatel.ogwandroid.services.network.kycmatch.dto.KycMatchApiRequest
import br.inatel.ogwandroid.services.kycmatch.ValidateKycMatchApiResult
import br.inatel.ogwandroid.services.tips.TipsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserRegistrationViewModel @Inject constructor(
    private val authenticationManager: AuthenticationManager,
    private val kycMatchManager: KycMatchManager,
    private val networkManager: NetworkManager,
    private val tipsManager: TipsManager,
    @param:ApplicationContext private val context: Context
) : ViewModel() {
    private val _uiState = MutableStateFlow(UserRegistrationUiState(UserRegistrationContent()))
    val uiState: StateFlow<UserRegistrationUiState> = _uiState.asStateFlow()

    private val _uiDetailsState = MutableStateFlow(UserRegistrationDetails())
    val uiDetailsState: StateFlow<UserRegistrationDetails> = _uiDetailsState.asStateFlow()

    private val _kycValidationEventFlow = MutableSharedFlow<ValidateKycMatchResult>()
    val kycValidationEventFlow = _kycValidationEventFlow.asSharedFlow()

    private val _cellularSettingsEvent = MutableSharedFlow<Unit>()
    val cellularSettingsEvent = _cellularSettingsEvent.asSharedFlow()

    init {
        observeLoginStatus()
        fetchKycMatchInfo()
    }

    private fun observeLoginStatus() {
        viewModelScope.launch {
            authenticationManager.isLogged.collect { loggedIn ->
                if (!loggedIn) {
                    clearState()
                }
            }
        }
    }

    fun validateKycMatchInfo() {
        if (!networkManager.isCellularAvailable(context)) {
            viewModelScope.launch {
                _cellularSettingsEvent.emit(Unit)
            }
            return
        }

        val userName = authenticationManager.userAuthenticationInfo.userName
        val phoneNumber = authenticationManager.userAuthenticationInfo.phoneNumber

        if (userName == null || phoneNumber == null) {
            viewModelScope.launch {
                _kycValidationEventFlow.emit(
                    ValidateKycMatchResult.Error(
                        context.getString(R.string.str_failed_to_validate_your_records),
                        context.getString(R.string.str_user_not_logged_in)
                    )
                )
            }
        } else {
            viewModelScope.launch {
                _uiState.update { it.copy(isValidating = true) }
                val authorizationCodeTransactionResult =
                    authenticationManager.startAuthorizationCodeFlow(
                        phoneNumber,
                        AuthorizationCodeFlow.KYC_MATCH
                    )
                when (authorizationCodeTransactionResult) {
                    is AuthorizationCodeTransactionResult.Ok -> {
                        val kycMatchApiResult = kycMatchManager.validateKycMatch(
                            kycMatchApiRequest = userRegistrationContentToKycMatchApiRequest(
                                authorizationCodeTransactionResult.authorizationCodeTransactionResponse.transactionId,
                                uiState.value.userRegistrationContent
                            )
                        )
                        when (kycMatchApiResult) {
                            is ValidateKycMatchApiResult.ValidateKycMatchCompleted -> {
                                val kycMatchInfoEntity = kycMatchManager.persistKycMatchInfo(
                                    userName = userName,
                                    kycMatchApiResult.kycMatchApiResponse
                                )
                                updateUiDetailsState(kycMatchInfoEntity)
                                _kycValidationEventFlow.emit(ValidateKycMatchResult.Succeed)
                                tipsManager.incrementNewOperations(1)
                            }
                            is ValidateKycMatchApiResult.TooManyRequests -> {
                                //Do Nothing
                            }
                            is ValidateKycMatchApiResult.ValidateKycMatchError -> {
                                _kycValidationEventFlow.emit(ValidateKycMatchResult.Error(kycMatchApiResult.title, kycMatchApiResult.description))
                            }
                        }
                    }

                    is AuthorizationCodeTransactionResult.Error -> {
                        _kycValidationEventFlow.emit(ValidateKycMatchResult.Error(authorizationCodeTransactionResult.title, authorizationCodeTransactionResult.description)
                        )
                    }

                    is AuthorizationCodeTransactionResult.UnsupportedFlow -> {
                        _kycValidationEventFlow.emit(ValidateKycMatchResult.Error(authorizationCodeTransactionResult.title, authorizationCodeTransactionResult.description))
                    }
                }
                _uiState.update { it.copy(isValidating = false) }
            }
        }
    }

    fun fetchKycMatchInfo() {
        _uiState.update {
            it.copy(
                isLoading = true,
                error = false,
                message = null
            )
        }
        val userName = authenticationManager.userAuthenticationInfo.userName

        if (userName == null) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    error = true,
                    message = context.getString(R.string.str_user_not_logged_in)
                )
            }
            return
        }

        viewModelScope.launch {
            when (val fetchKycMatchResult = kycMatchManager.fetchKycMatch()) {
                is FetchKycMatchApiResult.FetchKycMatchCompleted -> {
                    val kycMatchInfoEntity = kycMatchManager.persistKycMatchInfo(
                        userName = userName,
                        fetchKycMatchResult.kycMatchApiResponse
                    )
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            error = false,
                            message = null,
                            userRegistrationContent = kycMatchInfoEntityToUserRegistrationContent(
                                kycMatchInfoEntity
                            )
                        )
                    }
                    updateUiDetailsState(kycMatchInfoEntity)
                }
                else -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = false,
                            message = null
                        )
                    }
                }
            }
        }
    }

    fun updateUiState(userRegistrationContent: UserRegistrationContent) {
        _uiState.update { currentState ->
            currentState.copy(
                userRegistrationContent = userRegistrationContent,
            )
        }
    }

    private fun updateUiDetailsState(kycMatchInfoEntity: KycMatchInfoEntity) {
        _uiDetailsState.value = UserRegistrationDetails(
            validatedAt = kycMatchInfoEntity.validatedAt,
            name = UserRegistrationInfo(
                isApproved = kycMatchInfoEntity.name?.isApproved ?: false,
                isChecked = kycMatchInfoEntity.name?.isChecked ?: false,
                isAvailable = kycMatchInfoEntity.name?.isAvailable ?: false,
                match = kycMatchInfoEntity.name?.match ?: false,
                matchScore = kycMatchInfoEntity.name?.matchScore ?: 0
            ),
            givenName = UserRegistrationInfo(
                isApproved = kycMatchInfoEntity.givenName?.isApproved ?: false,
                isChecked = kycMatchInfoEntity.givenName?.isChecked ?: false,
                isAvailable = kycMatchInfoEntity.givenName?.isAvailable ?: false,
                match = kycMatchInfoEntity.givenName?.match ?: false,
                matchScore = kycMatchInfoEntity.givenName?.matchScore ?: 0
            ),
            idDocument = UserRegistrationInfo(
                isApproved = kycMatchInfoEntity.idDocument?.isApproved ?: false,
                isChecked = kycMatchInfoEntity.idDocument?.isChecked ?: false,
                isAvailable = kycMatchInfoEntity.idDocument?.isAvailable ?: false,
                match = kycMatchInfoEntity.idDocument?.match ?: false,
                matchScore = kycMatchInfoEntity.idDocument?.matchScore ?: 0
            ),
            email = UserRegistrationInfo(
                isApproved = kycMatchInfoEntity.email?.isApproved ?: false,
                isChecked = kycMatchInfoEntity.email?.isChecked ?: false,
                isAvailable = kycMatchInfoEntity.email?.isAvailable ?: false,
                match = kycMatchInfoEntity.email?.match ?: false,
                matchScore = kycMatchInfoEntity.email?.matchScore ?: 0
            ),
            birthdate = UserRegistrationInfo(
                isApproved = kycMatchInfoEntity.birthdate?.isApproved ?: false,
                isChecked = kycMatchInfoEntity.birthdate?.isChecked ?: false,
                isAvailable = kycMatchInfoEntity.birthdate?.isAvailable ?: false,
                match = kycMatchInfoEntity.birthdate?.match ?: false,
                matchScore = kycMatchInfoEntity.birthdate?.matchScore ?: 0
            ),
            gender = UserRegistrationInfo(
                isApproved = kycMatchInfoEntity.gender?.isApproved ?: false,
                isChecked = kycMatchInfoEntity.gender?.isChecked ?: false,
                isAvailable = kycMatchInfoEntity.gender?.isAvailable ?: false,
                match = kycMatchInfoEntity.gender?.match ?: false,
                matchScore = kycMatchInfoEntity.gender?.matchScore ?: 0
            ),
            address = UserRegistrationInfo(
                isApproved = kycMatchInfoEntity.address?.isApproved ?: false,
                isChecked = kycMatchInfoEntity.address?.isChecked ?: false,
                isAvailable = kycMatchInfoEntity.address?.isAvailable ?: false,
                match = kycMatchInfoEntity.address?.match ?: false,
                matchScore = kycMatchInfoEntity.address?.matchScore ?: 0
            ),
            streetName = UserRegistrationInfo(
                isApproved = kycMatchInfoEntity.streetName?.isApproved ?: false,
                isChecked = kycMatchInfoEntity.streetName?.isChecked ?: false,
                isAvailable = kycMatchInfoEntity.streetName?.isAvailable ?: false,
                match = kycMatchInfoEntity.streetName?.match ?: false,
                matchScore = kycMatchInfoEntity.streetName?.matchScore ?: 0
            ),
            streetNumber = UserRegistrationInfo(
                isApproved = kycMatchInfoEntity.streetNumber?.isApproved ?: false,
                isChecked = kycMatchInfoEntity.streetNumber?.isChecked ?: false,
                isAvailable = kycMatchInfoEntity.streetNumber?.isAvailable ?: false,
                match = kycMatchInfoEntity.streetNumber?.match ?: false,
                matchScore = kycMatchInfoEntity.streetNumber?.matchScore ?: 0
            ),
            postalCode = UserRegistrationInfo(
                isApproved = kycMatchInfoEntity.postalCode?.isApproved ?: false,
                isChecked = kycMatchInfoEntity.postalCode?.isChecked ?: false,
                isAvailable = kycMatchInfoEntity.postalCode?.isAvailable ?: false,
                match = kycMatchInfoEntity.postalCode?.match ?: false,
                matchScore = kycMatchInfoEntity.postalCode?.matchScore ?: 0
            ),
            region = UserRegistrationInfo(
                isApproved = kycMatchInfoEntity.region?.isApproved ?: false,
                isChecked = kycMatchInfoEntity.region?.isChecked ?: false,
                isAvailable = kycMatchInfoEntity.region?.isAvailable ?: false,
                match = kycMatchInfoEntity.region?.match ?: false,
                matchScore = kycMatchInfoEntity.region?.matchScore ?: 0
            ),
            locality = UserRegistrationInfo(
                isApproved = kycMatchInfoEntity.locality?.isApproved ?: false,
                isChecked = kycMatchInfoEntity.locality?.isChecked ?: false,
                isAvailable = kycMatchInfoEntity.locality?.isAvailable ?: false,
                match = kycMatchInfoEntity.locality?.match ?: false,
                matchScore = kycMatchInfoEntity.locality?.matchScore ?: 0
            ),
            country = UserRegistrationInfo(
                isApproved = kycMatchInfoEntity.country?.isApproved ?: false,
                isChecked = kycMatchInfoEntity.country?.isChecked ?: false,
                isAvailable = kycMatchInfoEntity.country?.isAvailable ?: false,
                match = kycMatchInfoEntity.country?.match ?: false,
                matchScore = kycMatchInfoEntity.country?.matchScore ?: 0
            ),
            familyName = UserRegistrationInfo(
                isApproved = kycMatchInfoEntity.familyName?.isApproved ?: false,
                isChecked = kycMatchInfoEntity.familyName?.isChecked ?: false,
                isAvailable = kycMatchInfoEntity.familyName?.isAvailable ?: false,
                match = kycMatchInfoEntity.familyName?.match ?: false,
                matchScore = kycMatchInfoEntity.familyName?.matchScore ?: 0
            ),
            middleNames = UserRegistrationInfo(
                isApproved = kycMatchInfoEntity.middleNames?.isApproved ?: false,
                isChecked = kycMatchInfoEntity.middleNames?.isChecked ?: false,
                isAvailable = kycMatchInfoEntity.middleNames?.isAvailable ?: false,
                match = kycMatchInfoEntity.middleNames?.match ?: false,
                matchScore = kycMatchInfoEntity.middleNames?.matchScore ?: 0
            ),
            familyNameAtBirth = UserRegistrationInfo(
                isApproved = kycMatchInfoEntity.familyNameAtBirth?.isApproved ?: false,
                isChecked = kycMatchInfoEntity.familyNameAtBirth?.isChecked ?: false,
                isAvailable = kycMatchInfoEntity.familyNameAtBirth?.isAvailable ?: false,
                match = kycMatchInfoEntity.familyNameAtBirth?.match ?: false,
                matchScore = kycMatchInfoEntity.familyNameAtBirth?.matchScore ?: 0
            ),
            houseNumberExtension = UserRegistrationInfo(
                isApproved = kycMatchInfoEntity.houseNumberExtension?.isApproved ?: false,
                isChecked = kycMatchInfoEntity.houseNumberExtension?.isChecked ?: false,
                isAvailable = kycMatchInfoEntity.houseNumberExtension?.isAvailable ?: false,
                match = kycMatchInfoEntity.houseNumberExtension?.match ?: false,
                matchScore = kycMatchInfoEntity.houseNumberExtension?.matchScore ?: 0
            ),
            nameKanaHankaku = UserRegistrationInfo(
                isApproved = kycMatchInfoEntity.nameKanaHankaku?.isApproved ?: false,
                isChecked = kycMatchInfoEntity.nameKanaHankaku?.isChecked ?: false,
                isAvailable = kycMatchInfoEntity.nameKanaHankaku?.isAvailable ?: false,
                match = kycMatchInfoEntity.nameKanaHankaku?.match ?: false,
                matchScore = kycMatchInfoEntity.nameKanaHankaku?.matchScore ?: 0
            ),
            nameKanaZenkaku = UserRegistrationInfo(
                isApproved = kycMatchInfoEntity.nameKanaZenkaku?.isApproved ?: false,
                isChecked = kycMatchInfoEntity.nameKanaZenkaku?.isChecked ?: false,
                isAvailable = kycMatchInfoEntity.nameKanaZenkaku?.isAvailable ?: false,
                match = kycMatchInfoEntity.nameKanaZenkaku?.match ?: false,
                matchScore = kycMatchInfoEntity.nameKanaZenkaku?.matchScore ?: 0
            ),
        )
    }

    private fun kycMatchInfoEntityToUserRegistrationContent(kycMatchInfoEntity: KycMatchInfoEntity): UserRegistrationContent {
        return UserRegistrationContent(
            name = kycMatchInfoEntity.name?.content ?: "",
            givenName = kycMatchInfoEntity.givenName?.content ?: "",
            idDocument = kycMatchInfoEntity.idDocument?.content ?: "",
            email = kycMatchInfoEntity.email?.content ?: "",
            birthdate = kycMatchInfoEntity.birthdate?.content ?: "",
            gender = kycMatchInfoEntity.gender?.content ?: "",
            address = kycMatchInfoEntity.address?.content ?: "",
            streetName = kycMatchInfoEntity.streetName?.content ?: "",
            streetNumber = kycMatchInfoEntity.streetNumber?.content ?: "",
            postalCode = kycMatchInfoEntity.postalCode?.content ?: "",
            region = kycMatchInfoEntity.region?.content ?: "",
            locality = kycMatchInfoEntity.locality?.content ?: "",
            country = kycMatchInfoEntity.country?.content ?: "",
            familyName = kycMatchInfoEntity.familyName?.content ?: "",
            middleNames = kycMatchInfoEntity.middleNames?.content ?: "",
            familyNameAtBirth = kycMatchInfoEntity.familyNameAtBirth?.content ?: "",
            houseNumberExtension = kycMatchInfoEntity.houseNumberExtension?.content ?: "",
            nameKanaHankaku = kycMatchInfoEntity.nameKanaHankaku?.content ?: "",
            nameKanaZenkaku = kycMatchInfoEntity.nameKanaZenkaku?.content ?: ""
        )
    }

    private fun userRegistrationContentToKycMatchApiRequest(transactionId: String, userRegistrationContent: UserRegistrationContent): KycMatchApiRequest {
        return KycMatchApiRequest(
            name = userRegistrationContent.name.ifEmpty { null },
            givenName = userRegistrationContent.givenName.ifEmpty { null },
            idDocument = userRegistrationContent.idDocument.ifEmpty { null },
            email = userRegistrationContent.email.ifEmpty { null },
            birthdate = userRegistrationContent.birthdate.ifEmpty { null },
            gender = userRegistrationContent.gender.ifEmpty { null },
            address = userRegistrationContent.address.ifEmpty { null },
            streetName = userRegistrationContent.streetName.ifEmpty { null },
            streetNumber = userRegistrationContent.streetNumber.ifEmpty { null },
            postalCode = userRegistrationContent.postalCode.ifEmpty { null },
            region = userRegistrationContent.region.ifEmpty { null },
            locality = userRegistrationContent.locality.ifEmpty { null },
            country = userRegistrationContent.country.ifEmpty { null },
            familyName = userRegistrationContent.familyName.ifEmpty { null },
            middleNames = userRegistrationContent.middleNames.ifEmpty { null },
            familyNameAtBirth = userRegistrationContent.familyNameAtBirth.ifEmpty { null },
            houseNumberExtension = userRegistrationContent.houseNumberExtension.ifEmpty { null },
            nameKanaHankaku = userRegistrationContent.nameKanaHankaku.ifEmpty { null },
            nameKanaZenkaku = userRegistrationContent.nameKanaZenkaku.ifEmpty { null },
            transactionId = transactionId,
        )
    }

    private fun clearState() {
        _uiState.update {
            UserRegistrationUiState(
                userRegistrationContent = UserRegistrationContent(),
                isLoading = false,
                isValidating = false,
                error = false,
                message = null
            )
        }
        _uiDetailsState.update {
            UserRegistrationDetails()
        }
    }
}

data class UserRegistrationUiState(
    val userRegistrationContent: UserRegistrationContent,
    val isValidating: Boolean = false,
    val isLoading: Boolean = true,
    val error: Boolean = false,
    val message: String? = null
)

data class UserRegistrationContent(
    val name: String = "",
    val givenName: String = "",
    val idDocument: String = "",
    val email: String = "",
    val birthdate: String = "",
    val gender: String = "",
    val address: String = "",
    val streetName: String = "",
    val streetNumber: String = "",
    val postalCode: String = "",
    val region: String = "",
    val locality: String = "",
    val country: String = "",
    val familyName: String = "",
    val middleNames: String = "",
    val familyNameAtBirth: String = "",
    val houseNumberExtension: String = "",
    val nameKanaHankaku: String = "",
    val nameKanaZenkaku: String = "",
)

data class UserRegistrationInfo(
    val match: Boolean = false,
    val matchScore: Int = 0,
    val isApproved: Boolean = false,
    val isChecked: Boolean = false,
    val isAvailable: Boolean = false
)

data class UserRegistrationDetails(
    val validatedAt: Long = 0,
    val name: UserRegistrationInfo = UserRegistrationInfo(),
    val givenName: UserRegistrationInfo = UserRegistrationInfo(),
    val idDocument: UserRegistrationInfo = UserRegistrationInfo(),
    val email: UserRegistrationInfo = UserRegistrationInfo(),
    val birthdate: UserRegistrationInfo = UserRegistrationInfo(),
    val gender: UserRegistrationInfo = UserRegistrationInfo(),
    val address: UserRegistrationInfo = UserRegistrationInfo(),
    val streetName: UserRegistrationInfo = UserRegistrationInfo(),
    val streetNumber: UserRegistrationInfo = UserRegistrationInfo(),
    val postalCode: UserRegistrationInfo = UserRegistrationInfo(),
    val region: UserRegistrationInfo = UserRegistrationInfo(),
    val locality: UserRegistrationInfo = UserRegistrationInfo(),
    val country: UserRegistrationInfo = UserRegistrationInfo(),
    val familyName: UserRegistrationInfo = UserRegistrationInfo(),
    val middleNames: UserRegistrationInfo = UserRegistrationInfo(),
    val familyNameAtBirth: UserRegistrationInfo = UserRegistrationInfo(),
    val houseNumberExtension: UserRegistrationInfo = UserRegistrationInfo(),
    val nameKanaHankaku: UserRegistrationInfo = UserRegistrationInfo(),
    val nameKanaZenkaku: UserRegistrationInfo = UserRegistrationInfo(),
)

sealed interface ValidateKycMatchResult {
    data object Succeed : ValidateKycMatchResult
    data class Error(val title: String, val description: String) : ValidateKycMatchResult
}
