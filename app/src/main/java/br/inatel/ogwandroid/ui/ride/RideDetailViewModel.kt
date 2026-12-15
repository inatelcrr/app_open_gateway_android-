package br.inatel.ogwandroid.ui.ride

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.inatel.ogwandroid.R
import br.inatel.ogwandroid.services.authentication.AuthenticationManager
import br.inatel.ogwandroid.services.authentication.AuthorizationCodeTransactionResult
import br.inatel.ogwandroid.services.network.NetworkManager
import br.inatel.ogwandroid.services.network.authentication.dto.AuthorizationCodeFlow
import br.inatel.ogwandroid.services.network.ridesharing.dto.DriverVerifications
import br.inatel.ogwandroid.services.network.ridesharing.dto.PassengerVerifications
import br.inatel.ogwandroid.services.network.ridesharing.dto.RideSharingErrorStatus
import br.inatel.ogwandroid.services.ridesharing.RideStepResult
import br.inatel.ogwandroid.services.ridesharing.RideSharingManager
import br.inatel.ogwandroid.services.tips.TipsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RideDetailViewModel @Inject constructor(
    private val authenticationManager: AuthenticationManager,
    private val rideSharingManager: RideSharingManager,
    private val networkManager: NetworkManager,
    private val tipsManager: TipsManager,
    @param:ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(RideDetailUiState())
    val uiState = _uiState.asStateFlow()

    private val _cellularSettingsEvent = MutableSharedFlow<Unit>()
    val cellularSettingsEvent = _cellularSettingsEvent.asSharedFlow()

    private var transactionId: String? = null
    private var nextStepTicket: String? = null

    init {
        observeLoginStatus()
    }

    fun startVerification(rideId: String) {
        if (!networkManager.isCellularAvailable(context)) {
            viewModelScope.launch {
                _cellularSettingsEvent.emit(Unit)
            }
            return
        }

        val phoneNumber = authenticationManager.userAuthenticationInfo.phoneNumber

        if (phoneNumber == null) {
            _uiState.update {
                RideDetailUiState(
                    error = true,
                    message = context.getString(R.string.str_user_not_logged_in)
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                RideDetailUiState(isLoading = true, currentStep = RideVerificationStep.STEP1_RUNNING)
            }

            val authorizationCodeTransactionResult =
                authenticationManager.startAuthorizationCodeFlow(
                    phoneNumber,
                    AuthorizationCodeFlow.RIDE_SHARING
                )

            when (authorizationCodeTransactionResult) {
                is AuthorizationCodeTransactionResult.Ok -> {
                    transactionId = authorizationCodeTransactionResult.authorizationCodeTransactionResponse.transactionId
                    val stepTicket = authorizationCodeTransactionResult.authorizationCodeTransactionResponse.stepTicket ?: ""

                    when (val stepResult = rideSharingManager.executeStep1(
                        rideId = rideId,
                        transactionId = transactionId!!,
                        stepTicket = stepTicket
                    )) {
                        is RideStepResult.StepCompleted -> {
                            val response = stepResult.response
                            if (response.errorStatus != RideSharingErrorStatus.NONE) {
                                _uiState.update {
                                    RideDetailUiState(
                                        passengerVerifications = response.passengerVerifications,
                                        errorStatus = response.errorStatus,
                                        error = true,
                                        currentStep = RideVerificationStep.FAILED
                                    )
                                }
                                if (response.errorStatus == RideSharingErrorStatus.PASSENGER_VERIFICATIONS_FAILED) {
                                    tipsManager.incrementNewOperations(1)
                                }
                            } else {
                                nextStepTicket = response.nextStepTicket
                                _uiState.update {
                                    RideDetailUiState(
                                        passengerVerifications = response.passengerVerifications,
                                        errorStatus = RideSharingErrorStatus.NONE,
                                        currentStep = RideVerificationStep.STEP2_WAITING_PHONE_NUMBER
                                    )
                                }
                                tipsManager.incrementNewOperations(1)
                            }
                        }

                        is RideStepResult.TooManyRequests -> {
                            // Handled by RateLimitInterceptor
                        }

                        is RideStepResult.StepError -> {
                            _uiState.update {
                                RideDetailUiState(
                                    error = true,
                                    message = stepResult.title,
                                    currentStep = RideVerificationStep.FAILED
                                )
                            }
                        }
                    }
                }

                is AuthorizationCodeTransactionResult.Error -> {
                    _uiState.update {
                        RideDetailUiState(
                            error = true,
                            message = authorizationCodeTransactionResult.title,
                            currentStep = RideVerificationStep.FAILED
                        )
                    }
                }

                is AuthorizationCodeTransactionResult.UnsupportedFlow -> {
                    _uiState.update {
                        RideDetailUiState(
                            error = true,
                            message = authorizationCodeTransactionResult.title,
                            currentStep = RideVerificationStep.FAILED
                        )
                    }
                }
            }
        }
    }

    fun sendDriverSmsCode(rideId: String, driverPhoneNumber: String) {
        val currentTransactionId = transactionId
        val currentStepTicket = nextStepTicket

        if (currentTransactionId == null || currentStepTicket == null) {
            _uiState.update {
                it.copy(
                    error = true,
                    message = context.getString(R.string.str_ride_verification_failed),
                    currentStep = RideVerificationStep.FAILED
                )
            }
            return
        }

        val formattedDriverPhoneNumber = "+55$driverPhoneNumber"

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, currentStep = RideVerificationStep.STEP2_RUNNING, driverPhoneNumber = driverPhoneNumber)
            }

            when (val stepResult = rideSharingManager.executeStep2(
                rideId = rideId,
                transactionId = currentTransactionId,
                stepTicket = currentStepTicket,
                driverPhoneNumber = formattedDriverPhoneNumber
            )) {
                is RideStepResult.StepCompleted -> {
                    val response = stepResult.response
                    if (response.errorStatus != RideSharingErrorStatus.NONE) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorStatus = response.errorStatus,
                                error = true,
                                currentStep = RideVerificationStep.FAILED
                            )
                        }
                    } else {
                        nextStepTicket = response.nextStepTicket
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                currentStep = RideVerificationStep.STEP3_WAITING_SMS_CODE
                            )
                        }
                        tipsManager.incrementNewOperations(1)
                    }
                }

                is RideStepResult.TooManyRequests -> {
                    // Handled by RateLimitInterceptor
                }

                is RideStepResult.StepError -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = true,
                            message = stepResult.title,
                            currentStep = RideVerificationStep.FAILED
                        )
                    }
                }
            }
        }
    }

    fun validateDriverSmsCode(rideId: String, smsVerificationCode: String) {
        val currentTransactionId = transactionId
        val currentStepTicket = nextStepTicket

        if (currentTransactionId == null || currentStepTicket == null) {
            _uiState.update {
                it.copy(
                    error = true,
                    message = context.getString(R.string.str_ride_verification_failed),
                    currentStep = RideVerificationStep.FAILED
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, currentStep = RideVerificationStep.STEP3_RUNNING)
            }

            when (val stepResult = rideSharingManager.executeStep3(
                rideId = rideId,
                transactionId = currentTransactionId,
                stepTicket = currentStepTicket,
                smsVerificationCode = smsVerificationCode
            )) {
                is RideStepResult.StepCompleted -> {
                    val response = stepResult.response
                    if (response.errorStatus != RideSharingErrorStatus.NONE) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorStatus = response.errorStatus,
                                error = true,
                                currentStep = RideVerificationStep.FAILED
                            )
                        }
                        if (response.errorStatus == RideSharingErrorStatus.DRIVER_PHONE_NUMBER_SMS_CODE_VERIFICATION_FAILED) {
                            tipsManager.incrementNewOperations(1)
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                driverVerifications = response.driverVerifications,
                                errorStatus = RideSharingErrorStatus.NONE,
                                currentStep = RideVerificationStep.COMPLETED
                            )
                        }
                        tipsManager.incrementNewOperations(1)
                    }
                }

                is RideStepResult.TooManyRequests -> {
                    // Handled by RateLimitInterceptor
                }

                is RideStepResult.StepError -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = true,
                            message = stepResult.title,
                            currentStep = RideVerificationStep.FAILED
                        )
                    }
                }
            }
        }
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

    fun clearState() {
        transactionId = null
        nextStepTicket = null
        _uiState.update {
            RideDetailUiState()
        }
    }
}

enum class RideVerificationStep {
    IDLE,
    STEP1_RUNNING,
    STEP2_WAITING_PHONE_NUMBER,
    STEP2_RUNNING,
    STEP3_WAITING_SMS_CODE,
    STEP3_RUNNING,
    COMPLETED,
    FAILED
}

data class RideDetailUiState(
    val passengerVerifications: PassengerVerifications? = null,
    val driverVerifications: DriverVerifications? = null,
    val errorStatus: RideSharingErrorStatus = RideSharingErrorStatus.NONE,
    val currentStep: RideVerificationStep = RideVerificationStep.IDLE,
    val isLoading: Boolean = false,
    val error: Boolean = false,
    val message: String? = null,
    val driverPhoneNumber: String? = null
)
