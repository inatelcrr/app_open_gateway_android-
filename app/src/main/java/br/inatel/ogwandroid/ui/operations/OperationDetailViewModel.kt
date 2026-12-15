package br.inatel.ogwandroid.ui.operations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.inatel.ogwandroid.database.entity.OpenGatewayLogData
import br.inatel.ogwandroid.database.entity.OpenGatewayLogEntity
import br.inatel.ogwandroid.database.entity.OpenGatewayOperationEntity
import br.inatel.ogwandroid.database.entity.parseData
import br.inatel.ogwandroid.services.operations.OperationsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class OperationDetailViewModel @Inject constructor(
    private val operationsManager: OperationsManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OperationDetailUiState())
    val uiState = _uiState.asStateFlow()

    fun fetchOperation(transactionId: String) {
        viewModelScope.launch {
            val operation = withContext(Dispatchers.IO) {
                operationsManager.getOperationByTransactionIdFromDb(transactionId)
            }

            val logs = withContext(Dispatchers.IO) {
                operationsManager.getAllOperationLogsFromDb(transactionId)
            }

            _uiState.update { it.copy(operation = operation.toOperationDetailUiInfo(), logs = logs.map { it.toOperationLogDetailUiInfo() }, isLoading = false) }
        }
    }
}

data class OperationDetailUiState(
    val operation: OperationDetailUiInfo? = null,
    val logs: List<OperationLogDetailUiInfo> = emptyList(),
    val isLoading: Boolean = true,
    val error: Boolean = false,
    val message: String? = null
)

data class OperationDetailUiInfo(
    val transactionId: String,
    val phoneNumber: String,
    val mobileCarrier: String,
    val createdAt: Long,
    val operationType: String,
    val status: String,
    val totalCost: Double,
)

data class OperationLogDetailUiInfo(
    val logId: String,
    val operationTransactionId: String,
    val type: String,
    val timestamp: Long,
    val cost: Double,
    val data: OpenGatewayLogData
)

fun OpenGatewayOperationEntity.toOperationDetailUiInfo(): OperationDetailUiInfo {
    return OperationDetailUiInfo(
        transactionId = this.transactionId,
        phoneNumber = this.phoneNumber,
        mobileCarrier = this.mobileCarrier,
        createdAt = this.createdAt,
        operationType = this.operationType,
        status = this.status,
        totalCost = this.totalCost,
    )
}

fun OpenGatewayLogEntity.toOperationLogDetailUiInfo(): OperationLogDetailUiInfo {
    return OperationLogDetailUiInfo(
        logId = this.logId,
        operationTransactionId = this.operationTransactionId,
        type = this.type,
        timestamp = this.timestamp,
        cost = this.cost,
        data = this.parseData()
    )
}