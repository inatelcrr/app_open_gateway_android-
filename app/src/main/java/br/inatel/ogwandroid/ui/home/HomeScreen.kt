package br.inatel.ogwandroid.ui.home

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import br.inatel.ogwandroid.R
import br.inatel.ogwandroid.ui.docs.DocumentationType
import br.inatel.ogwandroid.ui.docs.DocumentationWebDialog
import br.inatel.ogwandroid.ui.navigation.TopLevelDestination
import br.inatel.ogwandroid.utils.AppInfo

@Composable
fun HomeScreen(
    onProfileClick: () -> Unit,
    onNavigateToOperationsClick: () -> Unit,
    onNavigateToRideClick: () -> Unit,
    onNavigateToUserInfoClick: () -> Unit = onProfileClick,
    onNavigateToUserRegistrationClick: () -> Unit = onProfileClick,
    viewModel: HomeViewModel = hiltViewModel(),
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    var documentationTypeDialog by remember { mutableStateOf<DocumentationType?>(null) }

    if (uiState.showSignInTip) {
        AlertDialog(
            onDismissRequest = { viewModel.clearShowSignInTip() },
            title = { Text(text = stringResource(R.string.str_sign_in_process_was_successful)) },
            text = { Text(text = stringResource(R.string.str_sign_in_go_to_operations)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearShowSignInTip()
                    onNavigateToOperationsClick()
                }) {
                    Text(stringResource(R.string.str_go_to_the_operations))
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.clearShowSignInTip() }) {
                    Text(stringResource(R.string.str_ok))
                }
            }
        )
    }

    documentationTypeDialog?.let {
        DocumentationWebDialog(
            type = it,
            onCloseDialog = { documentationTypeDialog = null }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            HomeAppBar(
                title = stringResource(TopLevelDestination.Home.label),
                onProfileClick = onProfileClick,
            )
        },
    ) { contentPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            HomeContent(
                onNavigateToOperationsClick = onNavigateToOperationsClick,
                onNavigateToProfileClick = onNavigateToUserInfoClick,
                onNavigateToRegistrationClick = onNavigateToUserRegistrationClick,
                onNavigateToRideClick = onNavigateToRideClick,
                onDocClick = { documentationTypeDialog = it }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HomeContent(
    onNavigateToOperationsClick: () -> Unit,
    onNavigateToProfileClick: () -> Unit,
    onNavigateToRegistrationClick: () -> Unit,
    onNavigateToRideClick: () -> Unit,
    onDocClick: (DocumentationType) -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(vertical = 16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = stringResource(R.string.str_home_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.str_home_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.str_home_features_header),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        HomeFeatureCard(
            icon = Icons.Filled.PhoneAndroid,
            title = stringResource(R.string.str_home_feature_signin_title),
            description = stringResource(R.string.str_home_feature_signin_description),
            docLinks = listOf(
                stringResource(R.string.str_number_verification) to DocumentationType.NumberVerification,
                stringResource(R.string.str_sim_swap) to DocumentationType.SIMSwap,
                stringResource(R.string.str_device_swap) to DocumentationType.DeviceSwap,
            ),
            onDocClick = onDocClick
        )

        Spacer(modifier = Modifier.height(12.dp))

        HomeFeatureCard(
            icon = Icons.Filled.VerifiedUser,
            title = stringResource(R.string.str_home_feature_signin_status_title),
            description = stringResource(R.string.str_home_feature_signin_status_description),
            docLinks = listOf(
                stringResource(R.string.str_number_verification) to DocumentationType.NumberVerification,
                stringResource(R.string.str_sim_swap) to DocumentationType.SIMSwap,
                stringResource(R.string.str_device_swap) to DocumentationType.DeviceSwap,
            ),
            onDocClick = onDocClick,
            actionLabel = stringResource(R.string.str_home_go_to_profile),
            onActionClick = onNavigateToProfileClick
        )

        Spacer(modifier = Modifier.height(12.dp))

        HomeFeatureCard(
            icon = Icons.Filled.HowToReg,
            title = stringResource(R.string.str_home_feature_registration_title),
            description = stringResource(R.string.str_home_feature_registration_description),
            docLinks = listOf(
                stringResource(R.string.str_kyc_match) to DocumentationType.KycMatch,
            ),
            onDocClick = onDocClick,
            actionLabel = stringResource(R.string.str_home_go_to_registration),
            onActionClick = onNavigateToRegistrationClick
        )

        Spacer(modifier = Modifier.height(12.dp))

        HomeFeatureCard(
            icon = Icons.Filled.DirectionsCar,
            title = stringResource(R.string.str_home_feature_ridesharing_title),
            description = stringResource(R.string.str_home_feature_ridesharing_description),
            docLinks = listOf(
                stringResource(R.string.str_number_verification) to DocumentationType.NumberVerification,
                stringResource(R.string.str_sim_swap) to DocumentationType.SIMSwap,
                stringResource(R.string.str_device_swap) to DocumentationType.DeviceSwap,
                stringResource(R.string.str_welcome_feature_sms_2fa) to DocumentationType.SMS2FA,
                stringResource(R.string.str_welcome_feature_scam_signal) to DocumentationType.ScamSignal,
            ),
            onDocClick = onDocClick,
            actionLabel = stringResource(R.string.str_home_go_to_ride),
            onActionClick = onNavigateToRideClick
        )

        Spacer(modifier = Modifier.height(12.dp))

        HomeFeatureCard(
            icon = Icons.Filled.ReceiptLong,
            title = stringResource(R.string.str_home_feature_operations_title),
            description = stringResource(R.string.str_home_feature_operations_description),
            docLinks = emptyList(),
            onDocClick = onDocClick,
            actionLabel = stringResource(R.string.str_go_to_the_operations),
            onActionClick = onNavigateToOperationsClick
        )

        Spacer(modifier = Modifier.height(24.dp))

        TextButton(onClick = { onDocClick(DocumentationType.About) }) {
            Text(
                text = stringResource(R.string.str_about),
                style = MaterialTheme.typography.labelMedium,
                textDecoration = TextDecoration.Underline
            )
        }

        TextButton(onClick = { onDocClick(DocumentationType.AccountDeletion) }) {
            Text(
                text = stringResource(R.string.str_welcome_account_deletion),
                style = MaterialTheme.typography.labelMedium,
                textDecoration = TextDecoration.Underline
            )
        }

        TextButton(onClick = { onDocClick(DocumentationType.Contact) }) {
            Text(
                text = stringResource(R.string.str_contact),
                style = MaterialTheme.typography.labelMedium,
                textDecoration = TextDecoration.Underline
            )
        }

        TextButton(onClick = {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(AppInfo.PRIVACY_POLICY_URL))
            context.startActivity(intent)
        }) {
            Text(
                text = stringResource(R.string.str_welcome_privacy_policy),
                style = MaterialTheme.typography.labelMedium,
                textDecoration = TextDecoration.Underline
            )
        }

        TextButton(onClick = { onDocClick(DocumentationType.MarketingSubscription) }) {
            Text(
                text = stringResource(R.string.str_marketing_unsubscribe_link),
                style = MaterialTheme.typography.labelMedium,
                textDecoration = TextDecoration.Underline
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = stringResource(R.string.app_name),
            modifier = Modifier.size(160.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HomeFeatureCard(
    icon: ImageVector,
    title: String,
    description: String,
    docLinks: List<Pair<String, DocumentationType>>,
    onDocClick: (DocumentationType) -> Unit,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .semantics(mergeDescendants = true) {},
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (docLinks.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        docLinks.forEach { (label, type) ->
                            TextButton(
                                onClick = { onDocClick(type) },
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    textDecoration = TextDecoration.Underline
                                )
                            }
                        }
                    }
                }

                if (actionLabel != null && onActionClick != null) {
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = onActionClick,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(actionLabel)
                    }
                }
            }
        }
    }
}
