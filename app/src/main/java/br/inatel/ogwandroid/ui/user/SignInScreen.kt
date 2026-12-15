package br.inatel.ogwandroid.ui.user

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import br.inatel.ogwandroid.R
import br.inatel.ogwandroid.ui.docs.DocumentationType
import br.inatel.ogwandroid.ui.docs.DocumentationWebDialog
import kotlinx.coroutines.flow.collectLatest
import androidx.core.net.toUri

@Composable
fun SignInScreen(
    navigateToWelcome: () -> Unit,
    viewModel: SignInViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var errorDialogDetails by remember { mutableStateOf<Pair<String, String>?>(null) }
    var settingsDialogDetails by remember { mutableStateOf<Pair<String, String>?>(null) }
    var documentationTypeDialog by remember { mutableStateOf<DocumentationType?>(null) }
    var showConsentDialog by remember { mutableStateOf(false) }
    var marketingSubscription by remember { mutableStateOf(false) }

    val settingsDialogTitle = stringResource(R.string.str_open_network_settings)
    val settingsDialogDescription = stringResource(R.string.str_network_settings_instructions)

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collectLatest { event ->
            when (event) {
                is SignInEvent.NavigateToCellularSettings -> {
                    settingsDialogDetails = settingsDialogTitle to settingsDialogDescription
                }

                is SignInEvent.SignInCompleted -> {
                    //Do nothing
                }

                is SignInEvent.SignInError -> {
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

    errorDialogDetails?.let {
        AlertDialog(
            onDismissRequest = { errorDialogDetails = null },
            title = { Text(text = it.first) },
            text = { Text(text = it.second) },
            confirmButton = {
                TextButton(onClick = { errorDialogDetails = null }) {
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

    if (showConsentDialog) {
        ConsentDialog(
            marketingSubscription = marketingSubscription,
            onMarketingSubscriptionChange = { marketingSubscription = it },
            onAccept = {
                showConsentDialog = false
                viewModel.initiateSignIn(subscription1 = marketingSubscription)
            },
            onCancel = {
                showConsentDialog = false
            },
            onDocClick = { type ->
                documentationTypeDialog = type
            }
        )
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        SignInContent(
            uiState = uiState,
            onPhoneNumberChange = { phoneNumber ->
                viewModel.updateUiState(uiState.signInDetails.copy(phoneNumber = phoneNumber))
            },
            onSignInClick = {
                showConsentDialog = true
            },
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
private fun SignInContent(
    uiState: SignInUiState,
    onPhoneNumberChange: (String) -> Unit,
    onSignInClick: () -> Unit,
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
            text = stringResource(R.string.str_sign_in),
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = stringResource(R.string.str_enter_your_phone_number),
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = uiState.signInDetails.phoneNumber,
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
                onSignInClick()
            },
            enabled = uiState.isValidInput && !uiState.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.str_sign_in))
        }

        Spacer(modifier = Modifier.weight(.2f))

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.str_signin_process),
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
            text = stringResource(R.string.str_authorization_code_signin),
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

        TextButton(onClick = onWelcomeClick) {
            Text(
                text = stringResource(R.string.str_welcome),
                textDecoration = TextDecoration.Underline
            )
        }

        TextButton(onClick = { onDocumentationClick(DocumentationType.MarketingSubscription) }) {
            Text(
                text = stringResource(R.string.str_marketing_unsubscribe_link),
                style = MaterialTheme.typography.labelMedium,
                textDecoration = TextDecoration.Underline
            )
        }
    }
}

@Composable
private fun ConsentDialog(
    marketingSubscription: Boolean,
    onMarketingSubscriptionChange: (Boolean) -> Unit,
    onAccept: () -> Unit,
    onCancel: () -> Unit,
    onDocClick: (DocumentationType) -> Unit
) {
    val context = LocalContext.current
    val privacyPolicyUrl = stringResource(R.string.str_consent_dialog_privacy_policy_url)
    val linkColor = MaterialTheme.colorScheme.primary

    val messageText = stringResource(R.string.str_consent_dialog_message)
    val privacyPolicyLinkText = stringResource(R.string.str_consent_dialog_privacy_policy_link_text)

    val privacyAnnotatedString = buildAnnotatedString {
        append(messageText)
        withLink(
            LinkAnnotation.Clickable(
                tag = "PRIVACY_POLICY",
                styles = TextLinkStyles(
                    style = SpanStyle(
                        color = linkColor,
                        textDecoration = TextDecoration.Underline
                    )
                ),
                linkInteractionListener = {
                    val intent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse(privacyPolicyUrl))
                    context.startActivity(intent)
                }
            )
        ) {
            append(privacyPolicyLinkText)
        }
        append(".")
    }

    val checkboxText = stringResource(R.string.str_consent_dialog_marketing_checkbox)
    val checkboxLinkText = stringResource(R.string.str_consent_dialog_marketing_checkbox_link_text)

    val checkboxAnnotatedString = buildAnnotatedString {
        append(checkboxText)
        withLink(
            LinkAnnotation.Clickable(
                tag = "SUBSCRIPTION",
                styles = TextLinkStyles(
                    style = SpanStyle(
                        color = linkColor,
                        textDecoration = TextDecoration.Underline
                    )
                ),
                linkInteractionListener = {
                    onDocClick(DocumentationType.MarketingSubscription)
                }
            )
        ) {
            append(checkboxLinkText)
        }
    }

    AlertDialog(
        onDismissRequest = { },
        title = { Text(text = stringResource(R.string.str_consent_dialog_title)) },
        text = {
            Column {
                Text(
                    text = privacyAnnotatedString,
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = marketingSubscription,
                        onCheckedChange = onMarketingSubscriptionChange
                    )
                    Text(
                        text = checkboxAnnotatedString,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text(stringResource(R.string.str_cancel))
            }
        },
        confirmButton = {
            TextButton(onClick = onAccept) {
                Text(stringResource(R.string.str_ok))
            }
        }
    )
}
