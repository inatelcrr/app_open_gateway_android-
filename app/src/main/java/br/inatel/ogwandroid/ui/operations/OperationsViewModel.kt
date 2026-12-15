package br.inatel.ogwandroid.ui.operations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.inatel.ogwandroid.database.entity.OpenGatewayOperationEntity
import br.inatel.ogwandroid.services.authentication.AuthenticationManager
import br.inatel.ogwandroid.services.operations.OperationsManager
import br.inatel.ogwandroid.services.tips.TipsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.Boolean
import kotlin.String
import kotlin.collections.List

@HiltViewModel
class OperationsViewModel @Inject constructor(
    private val operationsManager: OperationsManager,
    authenticationManager: AuthenticationManager,
    private val tipsManager: TipsManager
) : ViewModel() {
    private val _isLoading = MutableStateFlow(false)

    val uiState = combine(
        operationsManager.getAllOperationsFromDbFlow(),
        _isLoading,
        authenticationManager.isLogged
    ) { operations, isLoading, isLogged ->
        if (!isLogged) {
            tipsManager.clearNewOperations()
            OperationsUiState(
                operations = emptyList(),
                isLoading = false,
                error = false
            )
        } else {
            if (operations.isNotEmpty()) {
                tipsManager.clearNewOperations()
            }

            OperationsUiState(
                operations = operations.map { it.toOperationUiInfo() },
                isLoading = isLoading,
                error = false
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = OperationsUiState(operations = emptyList(), isLoading = true)
    )

    fun refreshOperations() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                withContext(Dispatchers.IO) {
                    val latestOperation = operationsManager.getLatestOpenGatewayOperation()
                    val from = (latestOperation?.createdAt ?: 0L) + 1
                    operationsManager.fetchOperationsWithLogsAndSave(from)
                }
            } catch (_: Exception) {
                // Do nothing
            } finally {
                _isLoading.value = false
            }
        }
    }
}

data class OperationsUiState(
    val operations: List<OperationUiInfo>,
    val isLoading: Boolean = true,
    val error: Boolean = false,
    val message: String? = null
)

data class OperationUiInfo(
    val transactionId: String,
    val phoneNumber: String,
    val mobileCarrier: String,
    val createdAt: Long,
    val operationType: String,
    val status: String,
    val totalCost: Double,
)

fun OpenGatewayOperationEntity.toOperationUiInfo(): OperationUiInfo {
    return OperationUiInfo(
        transactionId = this.transactionId,
        phoneNumber = this.phoneNumber,
        mobileCarrier = this.mobileCarrier,
        createdAt = this.createdAt,
        operationType = this.operationType,
        status = this.status,
        totalCost = this.totalCost,
    )
}