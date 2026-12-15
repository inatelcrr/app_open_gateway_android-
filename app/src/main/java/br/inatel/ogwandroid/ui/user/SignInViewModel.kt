package br.inatel.ogwandroid.ui.user

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.inatel.ogwandroid.R
import br.inatel.ogwandroid.services.authentication.AuthenticationManager
import br.inatel.ogwandroid.services.authentication.SignInResult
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

sealed interface SignInEvent {
    data object SignInCompleted : SignInEvent
    data class NavigateToCellularSettings(val description: String) : SignInEvent
    data class SignInError(val title: String, val description: String) : SignInEvent
}

@HiltViewModel
class SignInViewModel @Inject constructor(
    private val authenticationManager: AuthenticationManager,
    private val networkManager: NetworkManager,
    private val tipsManager: TipsManager,
    private val encryptedPreferencesManager: EncryptedPreferencesManager,
    @param:ApplicationContext private val context: Context
) : ViewModel() {
    private val _uiState = MutableStateFlow(SignInUiState(SignInDetails()))
    val uiState: StateFlow<SignInUiState> = _uiState.asStateFlow()

    private val _eventFlow = MutableSharedFlow<SignInEvent>()
    val eventFlow = _eventFlow.asSharedFlow()

    init {
        val tempPhoneNumber = encryptedPreferencesManager.getValue(EncryptedPreferenceKeys.TempPhoneNumber)
        tempPhoneNumber?.let { phoneNumber ->
            val newSignInDetails = SignInDetails(
                phoneNumber = phoneNumber,
            )
            _uiState.update { it.copy(
                isValidInput = this.validateInput(newSignInDetails),
                signInDetails = newSignInDetails
            )}
        }
    }

    private fun formatPhoneNumberForBackend(phoneNumber: String): String {
        return "+55$phoneNumber"
    }

    fun initiateSignIn(subscription1: Boolean) {
        if (networkManager.isCellularAvailable(context)) {
            encryptedPreferencesManager.saveValue(uiState.value.signInDetails.phoneNumber, EncryptedPreferenceKeys.TempPhoneNumber)
            _uiState.update { it.copy(isLoading = true) }
            val formattedPhoneNumber = formatPhoneNumberForBackend(_uiState.value.signInDetails.phoneNumber)
            viewModelScope.launch {
                // R05: the client no longer probes Cognito for user existence. The server
                // resolves whether this phone number requires signup or signin during the
                // authorization code transaction, so a single signIn() call handles both the
                // new-user (signup then signin) and existing-user cases.
                val result = withContext(Dispatchers.IO) {
                    authenticationManager.signIn(
                        phoneNumber = formattedPhoneNumber,
                        subscription1 = subscription1
                    )
                }
                when (result) {
                    is SignInResult.SignInCompleted -> {
                        tipsManager.setNewSignIn()
                        tipsManager.incrementNewOperations(1)
                        _eventFlow.emit(SignInEvent.SignInCompleted)
                    }

                    is SignInResult.CellularNetworkInterfaceNotAvailable ->
                        _eventFlow.emit(SignInEvent.NavigateToCellularSettings(result.description))

                    is SignInResult.SignInError ->
                        _eventFlow.emit(
                            SignInEvent.SignInError(
                                result.title,
                                result.description
                            )
                        )
                }
                _uiState.update { it.copy(isLoading = false) }
            }
        } else {
            viewModelScope.launch {
                _eventFlow.emit(SignInEvent.NavigateToCellularSettings(context.getString(R.string.str_cellular_network_not_current_available)))
            }
        }
    }

    fun updateUiState(newSignInDetails: SignInDetails) {
        _uiState.update { currentState ->
            currentState.copy(
                signInDetails = newSignInDetails,
                isValidInput = this.validateInput(newSignInDetails)
            )
        }
    }

    private fun validateInput(signInDetails: SignInDetails): Boolean {
        return with(signInDetails) {
            val phoneRegex = Regex("^[0-9]{10,11}$")
            phoneNumber.isNotBlank() && phoneRegex.matches(phoneNumber)
        }
    }
}

data class SignInUiState(
    val signInDetails: SignInDetails,
    val isValidInput: Boolean = false,
    val isLoading: Boolean = false
)

data class SignInDetails(
    val phoneNumber: String = "",
)