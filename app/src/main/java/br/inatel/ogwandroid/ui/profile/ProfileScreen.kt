package br.inatel.ogwandroid.ui.profile

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.rememberPaneExpansionState
import androidx.compose.material3.adaptive.navigation.BackNavigationBehavior
import androidx.compose.material3.adaptive.navigation.NavigableListDetailPaneScaffold
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import br.inatel.ogwandroid.R
import br.inatel.ogwandroid.services.authentication.SignOutResult
import br.inatel.ogwandroid.services.deleteuser.DeleteUserResult
import br.inatel.ogwandroid.ui.docs.DocumentationType
import br.inatel.ogwandroid.ui.docs.DocumentationWebDialog
import br.inatel.ogwandroid.utils.AppInfo
import kotlinx.coroutines.launch


enum class ProfileDetailPaneDestination {
    UserInfo,
    UserRegistration
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun ProfileScreen(
    onNavigateToOperationsClick: () -> Unit,
    onBackClick: () -> Unit,
    initialDestination: String? = null,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val userRegistrationViewModel: UserRegistrationViewModel = hiltViewModel()
    val coroutineScope = rememberCoroutineScope()
    val scaffoldNavigator = rememberListDetailPaneScaffoldNavigator<ProfileDetailPaneDestination>()
    var enableSignOut by rememberSaveable { mutableStateOf(true) }
    var enableDeleteAccount by rememberSaveable { mutableStateOf(true) }
    var errorDialogDetails by remember { mutableStateOf<Pair<String, String>?>(null) }
    var documentationTypeDialog by remember { mutableStateOf<DocumentationType?>(null) }
    var deleteAccountQuestionDialog by remember { mutableStateOf<Pair<String, String>?>(null) }
    var deleteAccountResultDialog by remember { mutableStateOf<Pair<Boolean, Pair<String, String>>?>(null) }

    val userRegistrationUiState by userRegistrationViewModel.uiState.collectAsState()

    val paneExpansionState = rememberPaneExpansionState()
    LaunchedEffect(Unit) {
        paneExpansionState.setFirstPaneProportion(0.25f)
        initialDestination?.let { dest ->
            val target = when (dest) {
                "UserInfo" -> ProfileDetailPaneDestination.UserInfo
                "UserRegistration" -> ProfileDetailPaneDestination.UserRegistration
                else -> null
            }
            target?.let {
                scaffoldNavigator.navigateTo(
                    ListDetailPaneScaffoldRole.Detail,
                    it
                )
            }
        }
    }

    Scaffold(
        modifier = modifier
        ,
        topBar = {
            val title = when (scaffoldNavigator.currentDestination?.contentKey) {
                ProfileDetailPaneDestination.UserInfo -> stringResource(R.string.user_info_title)
                ProfileDetailPaneDestination.UserRegistration -> stringResource(R.string.user_registration_title)
                else -> stringResource(R.string.profile_title)
            }
            ProfileAppBar(
                title = title,
                showValidateKycInfo = scaffoldNavigator.currentDestination?.contentKey == ProfileDetailPaneDestination.UserRegistration,
                enableValidateKycInfoButton = !userRegistrationUiState.isValidating,
                onValidateKycInfoClick = {
                    keyboardController?.hide()
                    userRegistrationViewModel.validateKycMatchInfo()
                },
                onBackClick = {
                    if (scaffoldNavigator.canNavigateBack()) {
                        coroutineScope.launch {
                            scaffoldNavigator.navigateBack(BackNavigationBehavior.PopUntilScaffoldValueChange)
                        }
                    } else {
                        onBackClick()
                    }
                }
            )
        },
    ) { contentPadding ->
        Box(
            modifier = Modifier
                .padding(contentPadding)
                .padding(horizontal = 16.dp)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val deleteAccountQuestionDialogTitle = stringResource(R.string.str_delete_account)
            val deleteAccountQuestionDialogDescription =
                stringResource(R.string.str_all_your_data_you_be_erased_delete_account)

            NavigableListDetailPaneScaffold(
                navigator = scaffoldNavigator,
                paneExpansionState = paneExpansionState,
                listPane = {
                    AnimatedPane {
                        ProfileContent(
                            enableSignOut = enableSignOut,
                            enableDeleteAccount = enableDeleteAccount,
                            onUserInfoClick = {
                                coroutineScope.launch {
                                    scaffoldNavigator.navigateTo(
                                        ListDetailPaneScaffoldRole.Detail,
                                        ProfileDetailPaneDestination.UserInfo
                                    )
                                }
                            },
                            onUserRegistrationClick = {
                                coroutineScope.launch {
                                    scaffoldNavigator.navigateTo(
                                        ListDetailPaneScaffoldRole.Detail,
                                        ProfileDetailPaneDestination.UserRegistration
                                    )
                                }
                            },
                            onDocClick = {
                                documentationTypeDialog = it
                            },
                            onSignOutClick = {
                                coroutineScope.launch {
                                    enableSignOut = false
                                    val signOutResult = viewModel.signOut()
                                    enableSignOut = true
                                    when (signOutResult) {
                                        is SignOutResult.SignOutSucceed -> {
                                            //Do nothing
                                        }

                                        is SignOutResult.SignOutError -> {
                                            errorDialogDetails =
                                                signOutResult.title to signOutResult.description
                                        }
                                    }
                                }
                            },
                            onDeleteAccountClick = {
                                deleteAccountQuestionDialog = deleteAccountQuestionDialogTitle to deleteAccountQuestionDialogDescription
                            }
                        )
                    }
                },
                detailPane = {
                    AnimatedPane {
                        scaffoldNavigator.currentDestination?.contentKey?.let { destination ->
                            when (destination) {
                                ProfileDetailPaneDestination.UserInfo -> UserInfoScreen()
                                ProfileDetailPaneDestination.UserRegistration -> UserRegistrationScreen(
                                    onNavigateToOperationsClick = onNavigateToOperationsClick,
                                    viewModel = userRegistrationViewModel
                                )
                            }
                        }
                    }
                },
            )

            documentationTypeDialog?.let {
                DocumentationWebDialog(
                    type = it,
                    onCloseDialog = { documentationTypeDialog = null }
                )
            }

            if (!enableSignOut || !enableDeleteAccount) {
                CircularProgressIndicator(
                    modifier = Modifier.width(64.dp),
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
            }

            if (deleteAccountQuestionDialog != null) {
                val strUserDeleted = stringResource(R.string.str_user_deleted)
                val strProceedToWelcomePage =
                    stringResource(R.string.str_proceed_to_the_welcome_page)
                val strError = stringResource(R.string.str_error)
                val strUserDeletionNotAllowed =
                    stringResource(R.string.str_user_deletion_not_allowed)
                val strUserDeletionFailed = stringResource(R.string.str_user_deletion_failed)

                AlertDialog(
                    onDismissRequest = { deleteAccountQuestionDialog = null },
                    title = { Text(text = deleteAccountQuestionDialog!!.first) },
                    text = { Text(text = deleteAccountQuestionDialog!!.second) },
                    dismissButton = {
                        TextButton(onClick = { deleteAccountQuestionDialog = null }) {
                            Text(stringResource(R.string.str_cancel))
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            deleteAccountQuestionDialog = null
                            coroutineScope.launch {
                                enableDeleteAccount = false
                                val result = viewModel.deleteUser()
                                enableDeleteAccount = true
                                deleteAccountResultDialog = when (result) {
                                    is DeleteUserResult.UserDeletionCompleted -> {
                                        true to (strUserDeleted to strProceedToWelcomePage)
                                    }
                                    is DeleteUserResult.UserDeletionNotAllowed -> {
                                        false to (strError to strUserDeletionNotAllowed)
                                    }
                                    is DeleteUserResult.UserDeletionFailed -> {
                                        false to (strError to strUserDeletionFailed)
                                    }
                                }
                            }
                        }) {
                            Text(stringResource(R.string.str_delete))
                        }
                    }
                )
            }

            if (deleteAccountResultDialog != null) {
                AlertDialog(
                    onDismissRequest = {
                        if (deleteAccountResultDialog!!.first) {
                            coroutineScope.launch {
                                enableSignOut = false
                                viewModel.signOut()
                            }
                        }
                        deleteAccountResultDialog = null
                    },
                    title = { Text(text = deleteAccountResultDialog!!.second.first) },
                    text = { Text(text = deleteAccountResultDialog!!.second.second) },
                    confirmButton = {
                        if (deleteAccountResultDialog!!.first) {
                            TextButton(onClick = {
                                deleteAccountResultDialog = null
                                coroutineScope.launch {
                                    enableSignOut = false
                                    viewModel.signOut()
                                }
                            }) {
                                Text(stringResource(R.string.str_go_to_welcome_page))
                            }
                        }
                    },
                    dismissButton = {
                        if (!deleteAccountResultDialog!!.first) {
                            TextButton(onClick = { deleteAccountResultDialog = null }) {
                                Text(stringResource(R.string.str_ok))
                            }
                        }
                    }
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
        }
    }
}

@Composable
private fun ProfileContent(
    enableSignOut: Boolean,
    enableDeleteAccount: Boolean,
    onSignOutClick: () -> Unit,
    onDeleteAccountClick: () -> Unit,
    onUserInfoClick: () -> Unit,
    onUserRegistrationClick: () -> Unit,
    onDocClick: (DocumentationType) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
        ,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Button(
            onClick = onUserInfoClick,
            modifier = Modifier
                .fillMaxWidth()
            ,
        ) {
            Text(stringResource(R.string.str_user_info))
        }

        Spacer(modifier = Modifier.padding(8.dp))

        Button(
            onClick = onUserRegistrationClick,
            modifier = Modifier
                .fillMaxWidth()
            ,
        ) {
            Text(stringResource(R.string.str_user_registration))
        }

        Spacer(modifier = Modifier.weight(1f))

        TextButton(onClick = { onDocClick(DocumentationType.About) }) {
            Text(
                text = stringResource(R.string.str_about),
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
            val intent = android.content.Intent(
                android.content.Intent.ACTION_VIEW,
                android.net.Uri.parse(AppInfo.PRIVACY_POLICY_URL)
            )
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

        Button(
            onClick = onSignOutClick,
            enabled = enableSignOut,
            shape = MaterialTheme.shapes.small,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFD32F2F),
                contentColor = Color.White
            ),
            modifier = Modifier
                .padding(top = 16.dp, bottom = 32.dp)
                .widthIn(max = 320.dp),
        ) {
            Text(text = stringResource(R.string.str_sign_out))
        }

        Button(
            onClick = onDeleteAccountClick,
            enabled = enableDeleteAccount,
            shape = MaterialTheme.shapes.small,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFD32F2F),
                contentColor = Color.White
            ),
            modifier = Modifier
                .padding(top = 16.dp, bottom = 32.dp)
                .widthIn(max = 320.dp),
        ) {
            Text(text = stringResource(R.string.str_delete_this_account))
        }
    }
}