package br.inatel.ogwandroid.ui.user

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import br.inatel.ogwandroid.R
import br.inatel.ogwandroid.ui.docs.DocumentationType
import br.inatel.ogwandroid.ui.docs.DocumentationWebDialog
import kotlinx.coroutines.flow.collectLatest

@Composable
fun SignUpScreen(
    navigateToSignIn: () -> Unit,
    navigateToWelcome: () -> Unit,
    viewModel: SignUpViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var errorDialogDetails by remember { mutableStateOf<Pair<String, String>?>(null) }
    var settingsDialogDetails by remember { mutableStateOf<Pair<String, String>?>(null) }
    var navigateToSignInDialog by remember { mutableStateOf<Pair<String, String>?>(null) }
    var documentationTypeDialog by remember { mutableStateOf<DocumentationType?>(null) }

    val settingsDialogTitle = stringResource(R.string.str_open_network_settings)
    val settingsDialogDescription = stringResource(R.string.str_network_settings_instructions)
    val navigateToSignInTitle = stringResource(R.string.str_sign_up_completed)
    val navigateToSignInDescription = stringResource(R.string.str_to_use_the_app_proceed_to_sign_in)

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collectLatest { event ->
            when (event) {
                is SignUpEvent.NavigateToCellularSettings -> {
                    settingsDialogDetails = settingsDialogTitle to settingsDialogDescription
                }

                is SignUpEvent.SignUpCompleted -> {
                    navigateToSignInDialog = navigateToSignInTitle to navigateToSignInDescription
                }

                is SignUpEvent.SignUpError -> {
                    errorDialogDetails = event.title to event.description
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

    if (errorDialogDetails != null) {
        AlertDialog(
            onDismissRequest = { errorDialogDetails = null },
            title = { Text(text = errorDialogDetails!!.first) },
            text = { Text(text = errorDialogDetails!!.second) },
            confirmButton = {
                TextButton(onClick = { errorDialogDetails = null }) {
                    Text(stringResource(R.string.str_ok))
                }
            }
        )
    }

    if (settingsDialogDetails != null) {
        AlertDialog(
            onDismissRequest = { settingsDialogDetails = null },
            title = { Text(text = settingsDialogDetails!!.first) },
            text = { Text(text = settingsDialogDetails!!.second) },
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

    if (navigateToSignInDialog != null) {
        AlertDialog(
            onDismissRequest = { navigateToSignInDialog = null },
            title = { Text(text = navigateToSignInDialog!!.first) },
            text = { Text(text = navigateToSignInDialog!!.second) },
            confirmButton = {
                TextButton(onClick = {
                    navigateToSignInDialog = null
                    navigateToSignIn()
                }) {
                    Text(stringResource(R.string.str_go_to_sign_in))
                }
            },
            dismissButton = {
                TextButton(onClick = { settingsDialogDetails = null }) {
                    Text(stringResource(R.string.str_cancel))
                }
            }
        )
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        SignUpContent(
            uiState = uiState,
            onPhoneNumberChange = { phoneNumber ->
                viewModel.updateUiState(uiState.signUpDetails.copy(phoneNumber = phoneNumber))
            },
            onSignUpClick = {
                viewModel.initiateSignUp()
            },
            onSignInClick = navigateToSignIn,
            onWelcomeClick = navigateToWelcome,
            onDocumentationClick = { type ->
                documentationTypeDialog = type
            }
        )

        if (uiState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.width(64.dp),
                color = MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
        }
    }
}

@Composable
private fun SignUpContent(
    onSignInClick: () -> Unit,
    uiState: SignUpUiState,
    onPhoneNumberChange: (String) -> Unit,
    onSignUpClick: () -> Unit,
    onWelcomeClick: () -> Unit,
    onDocumentationClick: (type: DocumentationType) -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(vertical = 64.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.str_sign_up),
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = stringResource(R.string.str_enter_your_phone_number),
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = uiState.signUpDetails.phoneNumber,
            onValueChange = onPhoneNumberChange,
            placeholder = {
                Text(
                    text = "35999999888",
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
                )
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.str_phone_number)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                keyboardController?.hide()
                onSignUpClick()
            },
            enabled = uiState.isValidInput && !uiState.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.str_sign_up))
        }

        Spacer(modifier = Modifier.weight(.2f))

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.str_signup_process),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Column (
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 320.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { onDocumentationClick(DocumentationType.NumberVerification) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.str_number_verification))
            }
            OutlinedButton(
                onClick = { onDocumentationClick(DocumentationType.SIMSwap) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.str_sim_swap))
            }
            OutlinedButton(
                onClick = { onDocumentationClick(DocumentationType.DeviceSwap) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.str_device_swap))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.str_authorization_code_signup),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Column (
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 320.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { onDocumentationClick(DocumentationType.AuthorizationCodeFlow) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.str_authorization_code_flow))
            }
            OutlinedButton(
                onClick = { onDocumentationClick(DocumentationType.CIBAFlow) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.str_ciba_flow))
            }
        }

        Spacer(modifier = Modifier.weight(.8f))

        TextButton(onClick = onSignInClick) {
            Text(
                text = stringResource(R.string.str_already_have_an_account_sign_in),
                textDecoration = TextDecoration.Underline
            )
        }

        TextButton(onClick = onWelcomeClick) {
            Text(
                text = stringResource(R.string.str_welcome),
                textDecoration = TextDecoration.Underline
            )
        }
    }
}