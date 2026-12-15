package br.inatel.ogwandroid.ui.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.inatel.ogwandroid.services.tips.TipsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AppNavigationViewModel @Inject constructor(
    private val tipsManager: TipsManager
) : ViewModel() {
    val uiState = flow {
        tipsManager.newOperations.collect {
            emit(AppNavigationUiState(newOperations = it))
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = AppNavigationUiState(
            newOperations = 0
        )
    )
}

data class AppNavigationUiState(
    val newOperations: Int = 0,
)