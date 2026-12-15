package br.inatel.ogwandroid.ui.operations

import android.icu.text.NumberFormat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.layout.rememberPaneExpansionState
import androidx.compose.material3.adaptive.navigation.BackNavigationBehavior
import androidx.compose.material3.adaptive.navigation.NavigableListDetailPaneScaffold
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import br.inatel.ogwandroid.ui.navigation.TopLevelDestination
import kotlinx.coroutines.launch
import java.util.Locale
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material3.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import br.inatel.ogwandroid.ui.profile.formatDate
import br.inatel.ogwandroid.R

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun OperationsScreen(
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OperationsViewModel = hiltViewModel(),
) {
    val scaffoldNavigator = rememberListDetailPaneScaffoldNavigator<OperationDetail>()
    val scope = rememberCoroutineScope()

    val uiState by viewModel.uiState.collectAsState()

    val paneExpansionState = rememberPaneExpansionState()
    LaunchedEffect(Unit) {
        paneExpansionState.setFirstPaneProportion(0.40f)
    }
    val isListPaneVisible = scaffoldNavigator.scaffoldValue[ListDetailPaneScaffoldRole.List] != PaneAdaptedValue.Hidden
    val isDetailPaneVisible = scaffoldNavigator.scaffoldValue[ListDetailPaneScaffoldRole.Detail] != PaneAdaptedValue.Hidden

    Scaffold(
        modifier = modifier,
        topBar = {
            OperationsListAppBar(
                title = stringResource(TopLevelDestination.Operations.label),
                showSearch = isListPaneVisible,
                showBack = (!isListPaneVisible && isDetailPaneVisible),
                showRefresh = isListPaneVisible,
                onBackClick = {
                    scope.launch {
                        scaffoldNavigator.navigateBack(BackNavigationBehavior.PopUntilScaffoldValueChange)
                    }
                },
                onProfileClick = onProfileClick,
                onRefreshClick = viewModel::refreshOperations
            )
        },
    ) { contentPadding ->
        NavigableListDetailPaneScaffold(
            modifier = Modifier.padding(contentPadding),
            navigator = scaffoldNavigator,
            paneExpansionState = paneExpansionState,
            listPane = {
                AnimatedPane {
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
                            uiState.operations.isNotEmpty() -> {
                                val selectedId = scaffoldNavigator.currentDestination?.contentKey?.transactionId
                                OperationsListScreen(
                                    operations = uiState.operations,
                                    selectedId = selectedId,
                                    onOperationClick = { transactionId ->
                                        scope.launch {
                                            scaffoldNavigator.navigateTo(
                                                ListDetailPaneScaffoldRole.Detail,
                                                OperationDetail(transactionId)
                                            )
                                        }
                                    },
                                )
                            }
                            else -> {
                                stringResource(R.string.str_there_is_no_operation_available)
                            }
                        }
                    }
                }
            },
            detailPane = {
                AnimatedPane {
                    scaffoldNavigator.currentDestination?.contentKey?.let {
                        Column {
                            OperationDetailScreen(it.transactionId)
                        }
                    }
                }
            },
        )
    }
}


@Composable
private fun OperationsListScreen(operations: List<OperationUiInfo>, selectedId: String?, onOperationClick: (String) -> Unit) {
    LazyColumn(modifier = Modifier
        .fillMaxSize()
    ) {
        items(operations) { operation ->
            OperationCard(
                operation = operation,
                isSelected = operation.transactionId == selectedId,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOperationClick(operation.transactionId) }
                    .padding(horizontal = 8.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
fun OperationCard(
    operation: OperationUiInfo,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false
) {
    OutlinedCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 0.dp),
        colors = CardDefaults.outlinedCardColors(
            // Use a darker surface color or primaryContainer when selected
            containerColor = if (isSelected)
                MaterialTheme.colorScheme.surfaceVariant
            else
                MaterialTheme.colorScheme.surface
        ),
        // Optional: Highlight the border if selected
        border = if (isSelected)
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        else
            CardDefaults.outlinedCardBorder()
    ) {
        Column(
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = friendlyOperationType(operation.operationType),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (operation.status.uppercase() == "SUCCEED") stringResource(R.string.str_succeed) else if (operation.status.uppercase() == "RESTRICTED") stringResource(
                            R.string.str_restricted
                        ) else if (operation.status.uppercase() == "FAILED") stringResource(R.string.str_failed) else stringResource(
                            R.string.str_unknown
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (operation.status.uppercase() == "SUCCEED")
                            MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.secondary
                    )
                }

                Text(
                    text = formatCurrency(operation.totalCost),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.tertiary,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AccessTime,
                    contentDescription = stringResource(R.string.str_date),
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = formatDate(operation.createdAt),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = "ID: ${operation.transactionId}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

fun formatCurrency(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.getDefault())
    return formatter.format(amount)
}

@Composable
fun friendlyOperationType(operationType: String): String {
    return when (operationType.uppercase()) {
        "SIGNIN" -> stringResource(R.string.str_operation_type_signin)
        "SIGNIN_CD" -> stringResource(R.string.str_operation_type_signin_cd)
        "SIGNUP" -> stringResource(R.string.str_operation_type_signup)
        "SIGNUP_CD" -> stringResource(R.string.str_operation_type_signup_cd)
        "PHONE_NUMBER_VERIFICATION" -> stringResource(R.string.str_operation_type_phone_verification)
        "PHONE_NUMBER_ASSOCIATION" -> stringResource(R.string.str_operation_type_phone_association)
        "PIX_TRANSFER" -> stringResource(R.string.str_operation_type_pix_transfer)
        "KYC_MATCH" -> stringResource(R.string.str_operation_type_kyc_match)
        "RIDE_SHARING" -> stringResource(R.string.str_operation_type_ride_sharing)
        "DEMO1" -> stringResource(R.string.str_operation_type_demo)
        "OTHER" -> stringResource(R.string.str_operation_type_other)
        else -> operationType
    }
}

@Composable
fun friendlyLogType(logType: String): String {
    return when (logType.uppercase()) {
        "NUMBER_VERIFICATION" -> stringResource(R.string.str_log_type_number_verification)
        "SIM_SWAP" -> stringResource(R.string.str_log_type_sim_swap)
        "SIM_SWAP_CHECK" -> stringResource(R.string.str_log_type_sim_swap)
        "DEVICE_SWAP" -> stringResource(R.string.str_log_type_device_swap)
        "DEVICE_SWAP_CHECK" -> stringResource(R.string.str_log_type_device_swap)
        "KYC_MATCH" -> stringResource(R.string.str_log_type_kyc_match)
        "DEVICE_LOCATION_CHECK" -> stringResource(R.string.str_log_type_device_location)
        "SMS_2FA" -> stringResource(R.string.str_log_type_sms_2fa)
        "SMS_2FA_SEND" -> stringResource(R.string.str_log_type_sms_2fa_send)
        "SMS_2FA_VALIDATE" -> stringResource(R.string.str_log_type_sms_2fa_validate)
        "SCAM_SIGNAL" -> stringResource(R.string.str_log_type_scam_signal)
        "TENURE" -> stringResource(R.string.str_log_type_tenure)
        "MOST_FREQUENT_LOCATION" -> stringResource(R.string.str_log_type_most_frequent_location)
        "DEVICE_CONNECTIVITY_STATUS" -> stringResource(R.string.str_log_type_device_connectivity)
        "DEVICE_ROAMING_STATUS" -> stringResource(R.string.str_log_type_device_roaming)
        "TELCO_INDEX" -> stringResource(R.string.str_log_type_telco_index)
        "AGE_VERIFICATION" -> stringResource(R.string.str_log_type_age_verification)
        else -> logType
    }
}