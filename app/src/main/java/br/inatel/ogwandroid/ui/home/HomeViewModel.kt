package br.inatel.ogwandroid.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.inatel.ogwandroid.services.tips.TipsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val tipsManager: TipsManager
) : ViewModel() {
    val uiState = flow {
        tipsManager.newSignIn.collect {
            emit(HomeUiState(showSignInTip = it))
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = HomeUiState(
            showSignInTip = false
        )
    )

    fun clearShowSignInTip() {
        tipsManager.clearSignIn()
    }
}

data class HomeUiState(
    val showSignInTip: Boolean = false
)
