package br.inatel.ogwandroid.ui.profile

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import br.inatel.ogwandroid.R
import br.inatel.ogwandroid.ui.docs.DocumentationType
import br.inatel.ogwandroid.ui.docs.DocumentationWebDialog
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserRegistrationScreen(
    onNavigateToOperationsClick: () -> Unit,
    viewModel: UserRegistrationViewModel = hiltViewModel()
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val uiDetailsState by viewModel.uiDetailsState.collectAsState()

    var dialogDetails by remember { mutableStateOf<Pair<Boolean, Pair<String, String>>?>(null) }
    var settingsDialogDetails by remember { mutableStateOf<Pair<String, String>?>(null) }
    var documentationTypeDialog by remember { mutableStateOf<DocumentationType?>(null) }

    val settingsDialogTitle = stringResource(R.string.str_open_network_settings)
    val settingsDialogDescription = stringResource(R.string.str_network_settings_instructions)
    val validationCompletedText = stringResource(R.string.str_validation_completed)
    val personalRecordsVerifiedText = stringResource(R.string.str_personal_records_verified)

    LaunchedEffect(Unit) {
        viewModel.fetchKycMatchInfo()
        viewModel.kycValidationEventFlow.collectLatest { event ->
            dialogDetails = when (event) {
                is ValidateKycMatchResult.Succeed -> {
                    true to (validationCompletedText to personalRecordsVerifiedText)
                }
                is ValidateKycMatchResult.Error -> {
                    false to (event.title to event.description)
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.cellularSettingsEvent.collectLatest {
            settingsDialogDetails = settingsDialogTitle to settingsDialogDescription
        }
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
            uiState.error && uiState.message != null -> {
                Text(
                    text = uiState.message!!,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                    ,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Column (
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 320.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = stringResource(R.string.str_kyc_match_process),
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedButton(
                                onClick = { documentationTypeDialog = DocumentationType.KycMatch },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(stringResource(R.string.str_kyc_match))
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = stringResource(R.string.str_kyc_match_authorization_code_flow),
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedButton(
                                onClick = { documentationTypeDialog = DocumentationType.AuthorizationCodeFlow },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(stringResource(R.string.str_authorization_code_flow))
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    item {
                        Section(title = stringResource(R.string.str_personal_information)) {
                            KycFieldRow(
                                title = stringResource(R.string.str_full_name),
                                value = uiState.userRegistrationContent.name,
                                onValueChange = { viewModel.updateUiState(uiState.userRegistrationContent.copy(name = it)) },
                                info = uiDetailsState.name
                            )
                            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            KycFieldRow(
                                title = stringResource(R.string.str_id_document),
                                value = uiState.userRegistrationContent.idDocument,
                                onValueChange = { viewModel.updateUiState(uiState.userRegistrationContent.copy(idDocument = it)) },
                                info = uiDetailsState.idDocument
                            )
                        }
                    }

                    item {
                        Section(title = stringResource(R.string.str_address)) {
                            KycFieldRow(
                                title = stringResource(R.string.str_street_name),
                                value = uiState.userRegistrationContent.streetName,
                                onValueChange = { viewModel.updateUiState(uiState.userRegistrationContent.copy(streetName = it)) },
                                info = uiDetailsState.streetName,
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                            )
                            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            KycFieldRow(
                                title = stringResource(R.string.str_street_number),
                                value = uiState.userRegistrationContent.streetNumber,
                                onValueChange = { viewModel.updateUiState(uiState.userRegistrationContent.copy(streetNumber = it)) },
                                info = uiDetailsState.streetNumber
                            )
                            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            KycFieldRow(
                                title = stringResource(R.string.str_postal_code),
                                value = uiState.userRegistrationContent.postalCode,
                                onValueChange = { viewModel.updateUiState(uiState.userRegistrationContent.copy(postalCode = it)) },
                                info = uiDetailsState.postalCode
                            )
                            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            KycFieldRow(
                                title = stringResource(R.string.str_locality),
                                value = uiState.userRegistrationContent.locality,
                                onValueChange = { viewModel.updateUiState(uiState.userRegistrationContent.copy(locality = it)) },
                                info = uiDetailsState.locality,
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                            )
                        }
                    }

                    item {
                        InfoSection {
                            InfoRow(stringResource(R.string.validated_at_label), formatDate(uiDetailsState.validatedAt))
                        }
                    }

                    item {
                        Button(
                            onClick = {
                                keyboardController?.hide()
                                viewModel.validateKycMatchInfo()
                            },
                            enabled = !uiState.isValidating,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp)
                        ) {
                            Text(stringResource(R.string.str_validate))
                        }
                    }
                }
            }
        }

        documentationTypeDialog?.let {
            DocumentationWebDialog(
                type = it,
                onCloseDialog = { documentationTypeDialog = null }
            )
        }

        if (uiState.isValidating) {
            CircularProgressIndicator(
                modifier = Modifier.width(64.dp),
                color = MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
        }

        if (dialogDetails != null) {
            AlertDialog(
                onDismissRequest = { dialogDetails = null },
                title = { Text(text = dialogDetails!!.second.first) },
                text = { Text(text = dialogDetails!!.second.second) },
                confirmButton = {
                    if (dialogDetails!!.first) {
                        TextButton(onClick = {
                            dialogDetails = null
                            onNavigateToOperationsClick()
                        }) {
                            Text(stringResource(R.string.str_go_to_the_operations))
                        }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { dialogDetails = null }) {
                        Text(stringResource(R.string.str_ok))
                    }
                }
            )
        }

        settingsDialogDetails?.let {
            AlertDialog(
                onDismissRequest = { settingsDialogDetails = null },
                title = { Text(text = it.first) },
                text = { Text(text = it.second) },
                confirmButton = {
                    TextButton(onClick = {
                        settingsDialogDetails = null
                        val intent = Intent(Settings.ACTION_WIFI_SETTINGS)
                        context.startActivity(intent)
                    }) {
                        Text(stringResource(R.string.str_open_settings))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { settingsDialogDetails = null }) {
                        Text(stringResource(R.string.str_cancel))
                    }
                }
            )
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Card(
            shape = MaterialTheme.shapes.medium,
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
private fun KycFieldRow(
    title: String,
    value: String,
    onValueChange: (String) -> Unit,
    info: UserRegistrationInfo,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            val scoreColor = if (info.match) Color(0xFF388E3C) else MaterialTheme.colorScheme.error
            Text(
                text = stringResource(R.string.str_score, info.matchScore),
                color = scoreColor,
                style = MaterialTheme.typography.labelSmall
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.str_enter, title.lowercase())) },
            singleLine = true,
            keyboardOptions = keyboardOptions
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            StatusIndicator(title = stringResource(R.string.str_match), isOn = info.match, color = Color(0xFF388E3C))
            StatusIndicator(title = stringResource(R.string.str_approved), isOn = info.isApproved, color = Color(0xFF1976D2))
            StatusIndicator(title = stringResource(R.string.str_checked), isOn = info.isChecked, color = Color(0xFFE65100))
            StatusIndicator(title = stringResource(R.string.str_available), isOn = info.isAvailable, color = Color(0xFF7B1FA2))
        }
    }
}

@Composable
private fun StatusIndicator(title: String, isOn: Boolean, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = if (isOn) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
            contentDescription = title,
            tint = if (isOn) color else Color(0xFF616161),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = title, style = MaterialTheme.typography.labelSmall, fontSize = 12.sp)
    }
}