package br.inatel.ogwandroid.ui.profile

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.inatel.ogwandroid.R
import br.inatel.ogwandroid.database.entity.UserPhoneInfoEntity
import br.inatel.ogwandroid.services.authentication.AuthenticationManager
import br.inatel.ogwandroid.services.user.FetchUserPhoneInfoApiResult
import br.inatel.ogwandroid.services.user.UserManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserInfoViewModel @Inject constructor(
    private val authenticationManager: AuthenticationManager,
    private val userManager: UserManager,
    @param:ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserInfoUiState())
    val uiState: StateFlow<UserInfoUiState> = _uiState.asStateFlow()

    init {
        observeLoginStatus()
        fetchUserPhoneInfo()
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

    private fun clearState() {
        _uiState.update {
            UserInfoUiState(
                isLoading = false,
                userPhoneInfo = null,
                errorMessage = null
            )
        }
    }

    fun fetchUserPhoneInfo() {
        _uiState.update {
            it.copy(
                isLoading = true,
                errorMessage = null,
            )
        }

        val userName = authenticationManager.userAuthenticationInfo.userName

        if (userName == null) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = context.getString(R.string.str_user_not_logged_in)
                )
            }
            return
        }

        viewModelScope.launch {
            try {
                when (val userPhoneInfoResult = userManager.fetchUserPhoneInfo()) {
                    is FetchUserPhoneInfoApiResult.FetchUserPhoneInfoCompleted -> {
                        val userPhoneInfo = userManager.persistUserPhoneInfo(userPhoneInfoResult.userPhoneInfoApiResponse)
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                userPhoneInfo = userPhoneInfo
                            )
                        }
                    }
                    else -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = context.getString(R.string.str_failed_to_load_user_information)
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = context.getString(R.string.str_failed_to_load_user_information)
                    )
                }
            }
        }
    }
}

data class UserInfoUiState(
    val isLoading: Boolean = true,
    val userPhoneInfo: UserPhoneInfoEntity? = null,
    val errorMessage: String? = null
)
