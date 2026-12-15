package br.inatel.ogwandroid.ui.ride

import android.content.Intent
import android.os.Build
import android.os.Parcelable
import android.provider.Settings
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.inatel.ogwandroid.R
import br.inatel.ogwandroid.services.network.ridesharing.dto.DriverVerifications
import br.inatel.ogwandroid.services.network.ridesharing.dto.PassengerVerifications
import br.inatel.ogwandroid.services.network.ridesharing.dto.RideSharingErrorStatus
import br.inatel.ogwandroid.ui.docs.DocumentationType
import br.inatel.ogwandroid.ui.docs.DocumentationWebDialog
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.parcelize.Parcelize

@Parcelize
data class RideDetail(
    val rideId: String,
    val origin: String,
    val destination: String,
    val car: String,
    val driver: String
) : Parcelable

@Composable
fun RideDetailScreen(
    ride: RideDetail,
    onNavigateToUserRegistrationClick: () -> Unit = {},
    onNavigateToOperationsClick: () -> Unit = {},
    viewModel: RideDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var documentationTypeDialog by remember { mutableStateOf<DocumentationType?>(null) }
    var settingsDialogDetails by remember { mutableStateOf<Pair<String, String>?>(null) }

    val settingsDialogTitle = stringResource(R.string.str_open_network_settings)
    val settingsDialogDescription = stringResource(R.string.str_network_settings_instructions)

    LaunchedEffect(ride) {
        viewModel.clearState()
    }

    LaunchedEffect(Unit) {
        viewModel.cellularSettingsEvent.collectLatest {
            settingsDialogDetails = settingsDialogTitle to settingsDialogDescription
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        RideInfoCard(ride)
        SimulationInfoCard()
        OpenGatewayApisCard(onDocClick = { documentationTypeDialog = it })

        when (uiState.currentStep) {
            RideVerificationStep.IDLE -> {
                Button(
                    onClick = { viewModel.startVerification(ride.rideId) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = stringResource(R.string.str_ride_start_verification))
                }
            }

            RideVerificationStep.STEP1_RUNNING -> {
                CircularProgressIndicator()
                Text(
                    text = stringResource(R.string.str_ride_verifying_passenger),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }

            RideVerificationStep.STEP2_WAITING_PHONE_NUMBER -> {
                uiState.passengerVerifications?.let {
                    PassengerVerificationsCard(it, onNavigateToUserRegistrationClick)
                }
                DriverPhoneNumberInput(
                    rideId = ride.rideId,
                    onSend = { driverPhoneNumber ->
                        viewModel.sendDriverSmsCode(ride.rideId, driverPhoneNumber)
                    }
                )
            }

            RideVerificationStep.STEP2_RUNNING -> {
                uiState.passengerVerifications?.let {
                    PassengerVerificationsCard(it, onNavigateToUserRegistrationClick)
                }
                uiState.driverPhoneNumber?.let { DriverPhoneNumberLabel(it) }
                CircularProgressIndicator()
                Text(
                    text = stringResource(R.string.str_ride_sending_sms_code),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }

            RideVerificationStep.STEP3_WAITING_SMS_CODE -> {
                uiState.passengerVerifications?.let {
                    PassengerVerificationsCard(it, onNavigateToUserRegistrationClick)
                }
                uiState.driverPhoneNumber?.let { DriverPhoneNumberLabel(it) }
                SmsCodeInput(
                    rideId = ride.rideId,
                    onValidate = { smsCode ->
                        viewModel.validateDriverSmsCode(ride.rideId, smsCode)
                    }
                )
            }

            RideVerificationStep.STEP3_RUNNING -> {
                uiState.passengerVerifications?.let {
                    PassengerVerificationsCard(it, onNavigateToUserRegistrationClick)
                }
                uiState.driverPhoneNumber?.let { DriverPhoneNumberLabel(it) }
                CircularProgressIndicator()
                Text(
                    text = stringResource(R.string.str_ride_validating_driver),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }

            RideVerificationStep.COMPLETED -> {
                uiState.passengerVerifications?.let {
                    PassengerVerificationsCard(it, onNavigateToUserRegistrationClick)
                }
                uiState.driverPhoneNumber?.let { DriverPhoneNumberLabel(it) }
                uiState.driverVerifications?.let {
                    DriverVerificationsCard(it)
                }
                Text(
                    text = stringResource(R.string.str_ride_verification_completed),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = { viewModel.clearState() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = stringResource(R.string.str_ride_try_again))
                }
            }

            RideVerificationStep.FAILED -> {
                uiState.passengerVerifications?.let {
                    PassengerVerificationsCard(it, onNavigateToUserRegistrationClick)
                }
                if (uiState.errorStatus != RideSharingErrorStatus.NONE) {
                    ErrorStatusCard(uiState.errorStatus)
                }
                uiState.message?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
                Button(
                    onClick = { viewModel.clearState() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = stringResource(R.string.str_ride_try_again))
                }
            }
        }

        if (uiState.currentStep != RideVerificationStep.IDLE) {
            OutlinedButton(
                onClick = onNavigateToOperationsClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.str_ride_go_to_operations))
            }
        }
    }

    documentationTypeDialog?.let {
        DocumentationWebDialog(
            type = it,
            onCloseDialog = { documentationTypeDialog = null }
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

@Composable
private fun SimulationInfoCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.str_ride_simulation_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.str_ride_simulation_description),
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = stringResource(R.string.str_ride_simulation_driver_phone_info),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun OpenGatewayApisCard(onDocClick: (DocumentationType) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.str_ride_apis_used_title),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = stringResource(R.string.str_ride_apis_used_description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(
                onClick = { onDocClick(DocumentationType.NumberVerification) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.str_ride_api_number_verification))
            }
            OutlinedButton(
                onClick = { onDocClick(DocumentationType.SIMSwap) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.str_ride_api_sim_swap))
            }
            OutlinedButton(
                onClick = { onDocClick(DocumentationType.DeviceSwap) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.str_ride_api_device_swap))
            }
            OutlinedButton(
                onClick = { onDocClick(DocumentationType.SMS2FA) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.str_ride_api_sms_2fa))
            }
            OutlinedButton(
                onClick = { onDocClick(DocumentationType.ScamSignal) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.str_ride_api_scam_signal))
            }
            OutlinedButton(
                onClick = { onDocClick(DocumentationType.AuthorizationCodeFlow) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.str_ride_api_authorization_code_flow))
            }
            OutlinedButton(
                onClick = { onDocClick(DocumentationType.CIBAFlow) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.str_ride_api_ciba_flow))
            }
        }
    }
}

@Composable
private fun RideInfoCard(ride: RideDetail) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.str_ride_details),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            HorizontalDivider(thickness = 0.5.dp)
            Text(text = stringResource(R.string.str_ride_car, ride.car), style = MaterialTheme.typography.bodyLarge)
            Text(text = stringResource(R.string.str_ride_driver, ride.driver), style = MaterialTheme.typography.bodyMedium)
            Text(text = stringResource(R.string.str_ride_origin, ride.origin), style = MaterialTheme.typography.bodyMedium)
            Text(text = stringResource(R.string.str_ride_destination, ride.destination), style = MaterialTheme.typography.bodyMedium)
            Text(
                text = stringResource(R.string.str_ride_id, ride.rideId),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}

@Composable
private fun DriverPhoneNumberInput(
    rideId: String,
    onSend: (String) -> Unit
) {
    var driverPhoneNumber by rememberSaveable { mutableStateOf("") }
    var remainingSeconds by rememberSaveable { mutableIntStateOf(120) }

    LaunchedEffect(Unit) {
        while (remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.str_ride_driver_phone_title),
                style = MaterialTheme.typography.titleMedium
            )
            StepCountdownTimer(remainingSeconds)
            Text(
                text = stringResource(R.string.str_ride_driver_phone_description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(R.string.str_ride_driver_phone_warning),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
            OutlinedTextField(
                value = driverPhoneNumber,
                onValueChange = { driverPhoneNumber = it },
                label = { Text(stringResource(R.string.str_ride_driver_phone_hint)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
            )
            Button(
                onClick = { onSend(driverPhoneNumber) },
                enabled = driverPhoneNumber.isNotBlank() && remainingSeconds > 0,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.str_ride_send_sms_code))
            }
        }
    }
}

@Composable
private fun SmsCodeInput(
    rideId: String,
    onValidate: (String) -> Unit
) {
    var smsCode by rememberSaveable { mutableStateOf("") }
    var remainingSeconds by rememberSaveable { mutableIntStateOf(120) }

    LaunchedEffect(Unit) {
        while (remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.str_ride_sms_code_title),
                style = MaterialTheme.typography.titleMedium
            )
            StepCountdownTimer(remainingSeconds)
            Text(
                text = stringResource(R.string.str_ride_sms_code_description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = smsCode,
                onValueChange = { newValue ->
                    if (newValue.all { it.isDigit() }) {
                        smsCode = newValue
                    }
                },
                label = { Text(stringResource(R.string.str_ride_sms_code_hint)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Button(
                onClick = { onValidate(smsCode) },
                enabled = smsCode.isNotBlank() && remainingSeconds > 0,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.str_ride_validate_code))
            }
        }
    }
}

@Composable
private fun PassengerVerificationsCard(
    verifications: PassengerVerifications,
    onNavigateToUserRegistrationClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.str_ride_passenger_verifications),
                style = MaterialTheme.typography.titleMedium
            )
            verifications.phoneNumberVerified?.let {
                Text(text = stringResource(R.string.str_ride_phone_verified, it.toYesNo()))
            }
            verifications.simSwapValid?.let {
                Text(text = stringResource(R.string.str_ride_sim_swap_valid, it.toVerificationStatus()))
            }
            verifications.deviceSwapValid?.let {
                Text(text = stringResource(R.string.str_ride_device_swap_valid, it.toVerificationStatus()))
            }
            verifications.userRegistrationValid?.let {
                Text(text = stringResource(R.string.str_ride_registration_valid, it.toYesNo()))
            }
            verifications.approved?.let {
                Text(
                    text = stringResource(R.string.str_ride_passenger_approved, it.toYesNo()),
                    fontWeight = FontWeight.Bold,
                    color = if (it) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
            }
            verifications.userRegistrationValid?.let {
                if (!it && onNavigateToUserRegistrationClick != null) {
                    Button(
                        onClick = onNavigateToUserRegistrationClick,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = stringResource(R.string.str_ride_go_to_registration))
                    }
                }
            }
        }
    }
}

@Composable
private fun DriverVerificationsCard(verifications: DriverVerifications) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.str_ride_driver_verifications),
                style = MaterialTheme.typography.titleMedium
            )
            verifications.simSwaped?.let {
                Text(text = stringResource(R.string.str_ride_driver_sim_swapped, it.toYesNo()))
            }
            verifications.deviceSwaped?.let {
                Text(text = stringResource(R.string.str_ride_driver_device_swapped, it.toYesNo()))
            }
            verifications.callInProgress?.let {
                Text(text = stringResource(R.string.str_ride_driver_call_in_progress, it.toYesNo()))
            }
            verifications.inboundCall?.let {
                Text(text = stringResource(R.string.str_ride_driver_inbound_call, it.toYesNo()))
            }
            verifications.callDuration?.let {
                val hours = it / 3600
                val minutes = (it % 3600) / 60
                val seconds = it % 60
                val formatted = String.format("%02d:%02d:%02d", hours, minutes, seconds)
                Text(text = stringResource(R.string.str_ride_driver_call_duration, formatted))
            }
            verifications.callStartTime?.let {
                val instant = java.time.Instant.ofEpochMilli(it)
                val localTime = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    java.time.LocalTime.ofInstant(instant, java.time.ZoneId.systemDefault())
                } else {
                    TODO("VERSION.SDK_INT < S")
                }
                val formatted = localTime.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"))
                Text(text = stringResource(R.string.str_ride_driver_call_start_time, formatted))
            }
        }
    }
}

@Composable
private fun ErrorStatusCard(errorStatus: RideSharingErrorStatus) {
    val errorStr = when (errorStatus) {
        RideSharingErrorStatus.NONE -> ""
        RideSharingErrorStatus.TRANSACTION_NOT_FOUND -> stringResource(R.string.str_ride_error_transaction_not_found)
        RideSharingErrorStatus.WRONG_FLOW_TYPE -> stringResource(R.string.str_ride_error_wrong_flow)
        RideSharingErrorStatus.WRONG_PHONE_NUMBER -> stringResource(R.string.str_ride_error_wrong_phone)
        RideSharingErrorStatus.NO_AUTHORIZATION_CODE -> stringResource(R.string.str_ride_error_no_auth_code)
        RideSharingErrorStatus.RIDE_NOT_FOUND -> stringResource(R.string.str_ride_error_not_found)
        RideSharingErrorStatus.PASSENGER_REGISTRATION_NOT_FOUND -> stringResource(R.string.str_ride_error_registration_not_found)
        RideSharingErrorStatus.PASSENGER_NAME_NOT_MATCH -> stringResource(R.string.str_ride_error_name_not_match)
        RideSharingErrorStatus.PASSENGER_DOCUMENT_NOT_MATCH -> stringResource(R.string.str_ride_error_document_not_match)
        RideSharingErrorStatus.PASSENGER_VERIFICATIONS_FAILED -> stringResource(R.string.str_ride_error_verifications_failed)
        RideSharingErrorStatus.MISSING_DRIVER_PHONE_NUMBER -> stringResource(R.string.str_ride_error_missing_driver_phone)
        RideSharingErrorStatus.FAILED_TO_SEND_SMS_CODE_VERIFICATION -> stringResource(R.string.str_ride_error_sms_send_failed)
        RideSharingErrorStatus.DRIVER_PHONE_NUMBER_SMS_CODE_VERIFICATION_FAILED -> stringResource(R.string.str_ride_error_sms_validation_failed)
        RideSharingErrorStatus.INVALID_REQUEST_BODY -> stringResource(R.string.str_ride_error_invalid_request)
        RideSharingErrorStatus.USER_BLOCKED -> stringResource(R.string.str_ride_error_user_blocked)
        RideSharingErrorStatus.FAILED_RESOLVING_DRIVER_CARRIER -> stringResource(R.string.str_ride_error_carrier_resolve_failed)
        RideSharingErrorStatus.MISSING_SMS_VERIFICATION_CODE -> stringResource(R.string.str_ride_error_missing_sms_code)
    }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.str_ride_error_status),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.error
            )
            Text(text = errorStr)
        }
    }
}

@Composable
private fun DriverPhoneNumberLabel(phoneNumber: String) {
    Text(
        text = stringResource(R.string.str_ride_driver_phone_label, phoneNumber),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun StepCountdownTimer(remainingSeconds: Int) {
    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    val timeText = String.format("%02d:%02d", minutes, seconds)
    val color = if (remainingSeconds <= 30) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant

    Text(
        text = stringResource(R.string.str_ride_step_timer, timeText),
        style = MaterialTheme.typography.bodySmall,
        color = color,
        fontWeight = if (remainingSeconds <= 30) FontWeight.Bold else FontWeight.Normal
    )
}

@Composable
private fun Boolean.toVerificationStatus(): String {
    return if (this) stringResource(R.string.str_valid) else stringResource(R.string.str_invalid)
}

@Composable
private fun Boolean.toYesNo(): String {
    return if (this) stringResource(R.string.str_ride_yes) else stringResource(R.string.str_ride_no)
}
