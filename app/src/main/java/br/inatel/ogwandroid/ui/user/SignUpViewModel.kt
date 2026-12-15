package br.inatel.ogwandroid.ui.user

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.inatel.ogwandroid.R
import br.inatel.ogwandroid.services.authentication.AuthenticationManager
import br.inatel.ogwandroid.services.authentication.SignUpResult
import br.inatel.ogwandroid.services.network.NetworkManager
import br.inatel.ogwandroid.services.preferences.EncryptedPreferenceKeys
import br.inatel.ogwandroid.services.preferences.EncryptedPreferencesManager
import br.inatel.ogwandroid.services.tips.TipsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

sealed interface SignUpEvent {
    data object SignUpCompleted : SignUpEvent
    data class NavigateToCellularSettings(val description: String) : SignUpEvent
    data class SignUpError(val title: String, val description: String) : SignUpEvent
}

@HiltViewModel
class SignUpViewModel @Inject constructor(
    private val authenticationManager: AuthenticationManager,
    private val networkManager: NetworkManager,
    private val tipsManager: TipsManager,
    private val encryptedPreferencesManager: EncryptedPreferencesManager,
    @param:ApplicationContext private val context: Context
) : ViewModel() {
    private val _uiState = MutableStateFlow(SignUpUiState(SignUpDetails()))
    val uiState: StateFlow<SignUpUiState> = _uiState.asStateFlow()

    private val _eventFlow = MutableSharedFlow<SignUpEvent>()
    val eventFlow = _eventFlow.asSharedFlow()

    init {
        val tempPhoneNumber = encryptedPreferencesManager.getValue(EncryptedPreferenceKeys.TempPhoneNumber)
        tempPhoneNumber?.let { phoneNumber ->
            val newSignUpDetails = SignUpDetails(
                phoneNumber = phoneNumber,
            )
            _uiState.update { it.copy(
                isValidInput = this.validateInput(newSignUpDetails),
                signUpDetails = newSignUpDetails
            )}
        }
    }

    private fun formatPhoneNumberForBackend(phoneNumber: String): String {
        return "+55$phoneNumber"
    }

    fun initiateSignUp() {
        if (networkManager.isCellularAvailable(context)) {
            encryptedPreferencesManager.saveValue(uiState.value.signUpDetails.phoneNumber, EncryptedPreferenceKeys.TempPhoneNumber)
            _uiState.update { it.copy(isLoading = true) }
            val formattedPhoneNumber = formatPhoneNumberForBackend(_uiState.value.signUpDetails.phoneNumber)
            viewModelScope.launch {
                val result = withContext(Dispatchers.IO) {
                    authenticationManager.signUp(
                        formattedPhoneNumber,
                    )
                }
                _uiState.update { it.copy(isLoading = false) }
                when (result) {
                    is SignUpResult.SignUpCompleted -> {
                        _eventFlow.emit(SignUpEvent.SignUpCompleted)
                        tipsManager.incrementNewOperations(1)
                    }

                    is SignUpResult.UserAlreadyExists -> {
                        _eventFlow.emit(SignUpEvent.SignUpCompleted)
                    }

                    is SignUpResult.CellularNetworkInterfaceNotAvailable ->
                        _eventFlow.emit(SignUpEvent.NavigateToCellularSettings(result.description))

                    is SignUpResult.SignUpError ->
                        _eventFlow.emit(SignUpEvent.SignUpError(result.title, result.description))
                }
            }
        } else {
            viewModelScope.launch {
                _eventFlow.emit(SignUpEvent.NavigateToCellularSettings(context.getString(R.string.str_cellular_network_not_current_available)))
            }
        }
    }

    fun updateUiState(newSignUpDetails: SignUpDetails) {
        _uiState.update { currentState ->
            currentState.copy(
                signUpDetails = newSignUpDetails,
                isValidInput = this.validateInput(newSignUpDetails)
            )
        }
    }

    private fun validateInput(signUpDetails: SignUpDetails): Boolean {
        return with(signUpDetails) {
            val phoneRegex = Regex("^[0-9]{10,11}$")
            phoneNumber.isNotBlank() && phoneRegex.matches(phoneNumber)
        }
    }
}

data class SignUpUiState(
    val signUpDetails: SignUpDetails,
    val isValidInput: Boolean = false,
    val isLoading: Boolean = false
)

data class SignUpDetails(
    val phoneNumber: String = "",
)