package br.inatel.ogwandroid.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.inatel.ogwandroid.services.authentication.AuthenticationManager
import br.inatel.ogwandroid.services.kycmatch.FetchKycMatchApiResult
import br.inatel.ogwandroid.services.network.core.GlobalErrorDispatcher
import br.inatel.ogwandroid.services.network.core.GlobalEvent
import br.inatel.ogwandroid.services.kycmatch.KycMatchManager
import br.inatel.ogwandroid.services.operations.OperationsManager
import br.inatel.ogwandroid.services.preferences.EncryptedPreferenceKeys
import br.inatel.ogwandroid.services.preferences.EncryptedPreferencesManager
import br.inatel.ogwandroid.services.user.FetchUserPhoneInfoApiResult
import br.inatel.ogwandroid.services.user.UserManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainActivityViewModel @Inject constructor(
    private val authenticationManager: AuthenticationManager,
    private val userPhoneInfoManager: UserManager,
    private val kycMatchManager: KycMatchManager,
    private val operationsManager: OperationsManager,
    private val encryptedPreferencesManager: EncryptedPreferencesManager,
    private val globalErrorDispatcher: GlobalErrorDispatcher
) : ViewModel() {

    private var userName: String? = null

    private val _rateLimitErrorEvent = MutableStateFlow<GlobalEvent.RateLimitExceeded?>(null)

    init {
        viewModelScope.launch {
            globalErrorDispatcher.events.collect { event ->
                if (event is GlobalEvent.RateLimitExceeded) {
                    _rateLimitErrorEvent.value = event
                }
            }
        }
    }

    val uiState = combine(
        authenticationManager.isLogged,
        _rateLimitErrorEvent
    ) { isLogged, rateLimitError ->
        viewModelScope.launch {
            if (isLogged) {
                authenticationManager.userAuthenticationInfo.phoneNumber?.let { currentPhoneNumber ->
                    val authenticatedPhoneNumber = encryptedPreferencesManager.getValue(EncryptedPreferenceKeys.AuthenticatedPhoneNumber)
                    if (authenticatedPhoneNumber == null || authenticatedPhoneNumber != currentPhoneNumber) {
                        operationsManager.deleteAllOperationsFromDb()
                        operationsManager.deleteAllOperationLogsFromDb()
                        encryptedPreferencesManager.saveValue(currentPhoneNumber, EncryptedPreferenceKeys.AuthenticatedPhoneNumber)
                    }
                }
            } else {
                userName?.let {
                    userPhoneInfoManager.deleteUserPhoneInfoFromDb(it)
                    kycMatchManager.deleteKycMatchInfoInfoFromDb(it)
                    userName = null
                }
            }
        }
        MainUiState(
            loading = false,
            isLogged = isLogged,
            rateLimitErrorEvent = rateLimitError
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = MainUiState(
            loading = true,
            isLogged = false,
            rateLimitErrorEvent = null
        )
    )

    fun onRateLimitErrorConsumed() {
        _rateLimitErrorEvent.value = null
    }
}

data class MainUiState(
    val loading: Boolean = true,
    val isLogged: Boolean = false,
    val rateLimitErrorEvent: GlobalEvent.RateLimitExceeded? = null
)
