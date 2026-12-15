package br.inatel.ogwandroid.ui.operations

import android.content.Context
import android.os.Build
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

import kotlinx.parcelize.Parcelize
import android.os.Parcelable
import android.telephony.TelephonyManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import br.inatel.ogwandroid.R
import br.inatel.ogwandroid.database.entity.OpenGatewayAgeVerificationData
import br.inatel.ogwandroid.database.entity.OpenGatewayDeviceLocationCheckData
import br.inatel.ogwandroid.database.entity.OpenGatewayDeviceRoamingStatusData
import br.inatel.ogwandroid.database.entity.OpenGatewayDeviceSwapCheckData
import br.inatel.ogwandroid.database.entity.OpenGatewayDeviceSwapData
import br.inatel.ogwandroid.database.entity.OpenGatewayKycMatchData
import br.inatel.ogwandroid.database.entity.OpenGatewayLogData
import br.inatel.ogwandroid.database.entity.OpenGatewayMostFrequentLocationData
import br.inatel.ogwandroid.database.entity.OpenGatewayNumberVerificationData
import br.inatel.ogwandroid.database.entity.OpenGatewayScamSignalData
import br.inatel.ogwandroid.database.entity.OpenGatewaySimSwapCheckData
import br.inatel.ogwandroid.database.entity.OpenGatewaySimSwapData
import br.inatel.ogwandroid.database.entity.OpenGatewaySms2faData
import br.inatel.ogwandroid.database.entity.OpenGatewayTelcoIndexData
import br.inatel.ogwandroid.database.entity.OpenGatewayTenureData
import br.inatel.ogwandroid.ui.docs.DocumentationType
import br.inatel.ogwandroid.ui.docs.DocumentationWebDialog
import br.inatel.ogwandroid.ui.profile.formatDate
import java.util.Locale

@Parcelize
data class OperationDetail(val transactionId: String) : Parcelable

@Composable
fun OperationDetailScreen(
    transactionId: String,
    viewModel: OperationDetailViewModel = hiltViewModel()
) {
    var documentationTypeDialog by remember { mutableStateOf<DocumentationType?>(null) }
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(transactionId) {
        viewModel.fetchOperation(transactionId)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
        ,
        contentAlignment = Alignment.Center
    ) {
        when {
            uiState.isLoading -> {
                CircularProgressIndicator()
            }

            uiState.message != null -> {
                Text(
                    text = uiState.message!!,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }
            uiState.operation != null -> {
                OperationDetailContent(
                    operation = uiState.operation!!,
                    logs = uiState.logs,
                    onDocClick = {
                        documentationTypeDialog = it
                    }
                )
            }
            else -> {
                Text(stringResource(R.string.str_there_is_no_operation_available))
            }
        }
    }

    documentationTypeDialog?.let {
        DocumentationWebDialog(
            type = it,
            onCloseDialog = { documentationTypeDialog = null }
        )
    }
}

@Composable
private fun OperationDetailContent(
    operation: OperationDetailUiInfo,
    logs: List<OperationLogDetailUiInfo>,
    onDocClick: (DocumentationType) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.str_details),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val status = if (operation.status.uppercase() == "SUCCEED") stringResource(R.string.str_succeed) else if (operation.status.uppercase() == "RESTRICTED") stringResource(
                    R.string.str_restricted
                ) else if (operation.status.uppercase() == "FAILED") stringResource(R.string.str_failed) else stringResource(
                    R.string.str_unknown
                )
                DetailRow(label = stringResource(R.string.str_type), value = friendlyOperationType(operation.operationType))
                DetailRow(label = stringResource(R.string.str_status), value = status)
                DetailRow(label = stringResource(R.string.str_transaction_id), value = operation.transactionId)
                DetailRow(label = stringResource(R.string.str_total_cost), value = formatCurrency(operation.totalCost))
                DetailRow(label = stringResource(R.string.str_date), value = formatDate(operation.createdAt))
                DetailRow(label = stringResource(R.string.str_mobile_carrier), value = operation.mobileCarrier)
                DetailRow(label = stringResource(R.string.str_phone_number), value = operation.phoneNumber)

                Text(
                    text = stringResource(R.string.str_operation_logs),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )

                logs.forEach { log ->
                    LogRow(
                        log = log,
                        onDocClick = onDocClick
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        HorizontalDivider(
            modifier = Modifier.padding(top = 8.dp),
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
    }
}

@Composable
private fun LogRow(
    log: OperationLogDetailUiInfo,
    onDocClick: (DocumentationType) -> Unit
) {
    val context = LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = friendlyLogType(log.type),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                TextButton(onClick = { onDocClick(getDocType(log.type)) }) {
                    Text(
                        text = stringResource(R.string.str_documentation),
                        style = MaterialTheme.typography.labelMedium,
                        textDecoration = TextDecoration.Underline
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = formatLogData(log.data, context),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = formatDate(log.timestamp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = stringResource(R.string.str_cost, formatCurrency(log.cost)),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

private fun formatLogData(data: OpenGatewayLogData, context: Context): String {
    return when (data) {
        is OpenGatewayNumberVerificationData ->
            context.getString(
                R.string.str_number_verification_is,
                if (data.isValid) context.getString(R.string.str_valid) else context.getString(R.string.str_invalid)
            )

        is OpenGatewaySimSwapData ->
            context.getString(
                R.string.str_sim_swap_status_is,
                if (data.isValid) context.getString(R.string.str_valid) else context.getString(R.string.str_invalid),
                formatDate(data.latestChange)
            )

        is OpenGatewaySimSwapCheckData ->
            context.getString(
                R.string.str_sim_swap_check_is,
                if (data.swapped) context.getString(R.string.str_yes) else context.getString(R.string.str_no_answer)
            )

        is OpenGatewayDeviceSwapData ->
            context.getString(
                R.string.str_device_swap_status_is,
                if (data.isValid) context.getString(R.string.str_valid) else context.getString(R.string.str_invalid),
                formatDate(data.latestChange)
            )

        is OpenGatewayDeviceSwapCheckData ->
            context.getString(
                R.string.str_device_swap_check_is,
                if (data.swapped) context.getString(R.string.str_yes) else context.getString(R.string.str_no_answer)
            )

        is OpenGatewayKycMatchData ->
            context.getString(
                R.string.str_kyc_name_match_score_is,
                data.nameMatchScore,
                if (data.isIdDocumentValid) context.getString(R.string.str_valido) else context.getString(
                    R.string.str_invalido
                )
            )

        is OpenGatewayDeviceLocationCheckData ->
            context.getString(
                R.string.str_device_location_is_the_expected_location,
                if (data.verificationResult) context.getString(R.string.str_within) else context.getString(R.string.str_outside)
            )

        is OpenGatewaySms2faData ->
            context.getString(
                R.string.sms_2fa_is_valid,
                if (data.isValid) context.getString(R.string.str_valid) else context.getString(R.string.str_invalid)
            )

        is OpenGatewayTenureData -> {
            val contractType = if (data.contractType.uppercase() == "PAYM") {
                context.getString(R.string.str_contract)
            } else if (data.contractType.uppercase() == "PAYG") {
                context.getString(R.string.str_pay_as_you_go)
            } else if (data.contractType.uppercase() == "BUSINESS") {
                context.getString(R.string.str_business)
            } else {
                context.getString(R.string.str_unknown)
            }

            return "${context.getString(if (data.isValid) R.string.str_contract_new else R.string.str_contract_old)}. ${context.getString(R.string.str_contract_type, contractType)}"
        }

        is OpenGatewayMostFrequentLocationData ->
            context.getString(R.string.str_most_frequent_location_score, data.score)

        is OpenGatewayDeviceRoamingStatusData ->
            context.getString(
                R.string.str_roaming_status_is,
                if (data.roaming) context.getString(R.string.str_roaming) else context.getString(R.string.str_not_roaming),
                data.countryCode
            )

        is OpenGatewayAgeVerificationData ->
            context.getString(
                R.string.str_age_verification_is,
                if (data.ageCheck) context.getString(R.string.str_verified) else context.getString(R.string.str_not_verified)
            )

        is OpenGatewayScamSignalData -> {
            if (!data.callInProgress) {
                context.getString(R.string.str_scam_signal_no_call)
            } else {
                val inbound = data.inboundCall?.let {
                    if (it) context.getString(R.string.str_yes) else context.getString(R.string.str_no_answer)
                } ?: context.getString(R.string.str_unknown)
                context.getString(R.string.str_scam_signal_status, inbound)
            }
        }

        is OpenGatewayTelcoIndexData ->
            context.getString(R.string.str_telco_index_score, data.scoringValue)
    }
}

private fun getDocType(type: String): DocumentationType {
    return when (type) {
        "NUMBER_VERIFICATION" -> DocumentationType.NumberVerification
        "SIM_SWAP" -> DocumentationType.SIMSwap
        "SIM_SWAP_CHECK" -> DocumentationType.SIMSwap
        "DEVICE_SWAP" -> DocumentationType.DeviceSwap
        "DEVICE_SWAP_CHECK" -> DocumentationType.DeviceSwap
        "KYC_MATCH" -> DocumentationType.KycMatch
        "DEVICE_LOCATION_CHECK" -> DocumentationType.DeviceLocationVerification
        "TENURE" -> DocumentationType.Tenure
        "SCAM_SIGNAL" -> DocumentationType.ScamSignal
        "TELCO_INDEX" -> DocumentationType.TelcoIndex
        "MOST_FREQUENT_LOCATION" -> DocumentationType.MostFrequentLocation
        "DEVICE_CONNECTIVITY_STATUS" -> DocumentationType.DeviceConnectivityStatus
        "DEVICE_ROAMING_STATUS" -> DocumentationType.DeviceRoamingStatus
        "SMS_2FA" -> DocumentationType.SMS2FA
        "SMS_2FA_SEND" -> DocumentationType.SMS2FA
        "SMS_2FA_VALIDATE" -> DocumentationType.SMS2FA
        "AGE_VERIFICATION" -> DocumentationType.AgeVerification
        else -> DocumentationType.NumberVerification
    }
}

