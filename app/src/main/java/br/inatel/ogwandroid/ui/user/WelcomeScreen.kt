package br.inatel.ogwandroid.ui.user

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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import br.inatel.ogwandroid.R
import br.inatel.ogwandroid.ui.docs.DocumentationType
import br.inatel.ogwandroid.ui.docs.DocumentationWebDialog
import br.inatel.ogwandroid.utils.AppInfo

@Composable
fun WelcomeScreen(
    navigateToSignIn: () -> Unit,
    navigateToSignUp: () -> Unit
) {
    var documentationTypeDialog by remember { mutableStateOf<DocumentationType?>(null) }

    documentationTypeDialog?.let {
        DocumentationWebDialog(
            type = it,
            onCloseDialog = { documentationTypeDialog = null }
        )
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        WelcomeContent(
            onSignInClick = navigateToSignIn,
            onSignUpClick = navigateToSignUp,
            onDocClick = { type ->
                documentationTypeDialog = type
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WelcomeContent(
    onSignInClick: () -> Unit,
    onSignUpClick: () -> Unit,
    onDocClick: (DocumentationType) -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(vertical = 32.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = stringResource(R.string.str_welcome_title),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.str_welcome_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.str_welcome_sign_in_invitation),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onSignInClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.str_sign_in))
        }

        Spacer(modifier = Modifier.height(16.dp))

        FeatureCard(
            icon = Icons.Filled.PhoneAndroid,
            title = stringResource(R.string.str_welcome_feature_signin_title),
            description = stringResource(R.string.str_welcome_feature_signin_description),
            docLinks = listOf(
                stringResource(R.string.str_number_verification) to DocumentationType.NumberVerification,
                stringResource(R.string.str_sim_swap) to DocumentationType.SIMSwap,
                stringResource(R.string.str_device_swap) to DocumentationType.DeviceSwap,
            ),
            onDocClick = onDocClick
        )

        Spacer(modifier = Modifier.height(12.dp))

        FeatureCard(
            icon = Icons.Filled.HowToReg,
            title = stringResource(R.string.str_welcome_feature_registration_title),
            description = stringResource(R.string.str_welcome_feature_registration_description),
            docLinks = listOf(
                stringResource(R.string.str_kyc_match) to DocumentationType.KycMatch,
            ),
            onDocClick = onDocClick
        )

        Spacer(modifier = Modifier.height(12.dp))

        FeatureCard(
            icon = Icons.Filled.DirectionsCar,
            title = stringResource(R.string.str_welcome_feature_ridesharing_title),
            description = stringResource(R.string.str_welcome_feature_ridesharing_description),
            docLinks = listOf(
                stringResource(R.string.str_number_verification) to DocumentationType.NumberVerification,
                stringResource(R.string.str_sim_swap) to DocumentationType.SIMSwap,
                stringResource(R.string.str_device_swap) to DocumentationType.DeviceSwap,
                stringResource(R.string.str_welcome_feature_sms_2fa) to DocumentationType.SMS2FA,
                stringResource(R.string.str_welcome_feature_scam_signal) to DocumentationType.ScamSignal,
            ),
            onDocClick = onDocClick
        )

        Spacer(modifier = Modifier.weight(1f))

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

        Spacer(modifier = Modifier.height(24.dp))

        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = stringResource(R.string.app_name),
            modifier = Modifier.size(160.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FeatureCard(
    icon: ImageVector,
    title: String,
    description: String,
    docLinks: List<Pair<String, DocumentationType>>,
    onDocClick: (DocumentationType) -> Unit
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
        }
    }
}
