package br.inatel.ogwandroid.ui.docs

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import android.graphics.Bitmap
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import br.inatel.ogwandroid.R

sealed class DocumentationType(val uri: String) {
    data object AuthorizationCodeFlow : DocumentationType("/pages/docs/authorization-code-flow")
    data object CIBAFlow : DocumentationType("/pages/docs/ciba-flow")
    data object NumberVerification : DocumentationType("/pages/docs/number-verification")
    data object SIMSwap : DocumentationType("/pages/docs/sim-swap")
    data object DeviceSwap : DocumentationType("/pages/docs/device-swap")
    data object KycMatch : DocumentationType("/pages/docs/know-your-customer-match")
    data object DeviceConnectivityStatus : DocumentationType("/pages/docs/device-connectivity-status")
    data object DeviceLocationVerification : DocumentationType("/pages/docs/device-location-verification")
    data object SMS2FA : DocumentationType("/pages/docs/sms-2fa")
    data object DeviceRoamingStatus : DocumentationType("/pages/docs/device-roaming-status")
    data object MostFrequentLocation : DocumentationType("/pages/docs/most-frequent-location")
    data object TelcoIndex: DocumentationType("/pages/docs/telco-index")
    data object ScamSignal : DocumentationType("/pages/docs/scam-signal")
    data object Tenure : DocumentationType("/pages/docs/tenure")
    data object AgeVerification : DocumentationType("/pages/docs/age-verification")
    data object About : DocumentationType("/pages/policies/about")
    data object Contact : DocumentationType("/pages/policies/contact")
    data object AccountDeletion : DocumentationType("/pages/policies/account-deletion/android")
    data object MarketingSubscription : DocumentationType("/pages/demo/subscription")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentationWebDialog(
    type: DocumentationType,
    onCloseDialog: () -> Unit,
    viewModel: DocumentationWebViewModel = hiltViewModel()
) {
    var showMenu by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val url = viewModel.documentationBaseUrl + type.uri
    Dialog(
        onDismissRequest = onCloseDialog,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(R.string.str_documentation)) },
                    navigationIcon = {
                        IconButton(onClick = onCloseDialog) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.str_close)
                            )
                        }
                    },
                    actions = {
                        Box {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = stringResource(R.string.str_menu)
                                )
                            }
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.str_open_in_chrome)) },
                                    onClick = {
                                        showMenu = false
                                        openInBrowser(context, url)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.str_share)) },
                                    onClick = {
                                        showMenu = false
                                        shareUrl(context, url)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.str_close)) },
                                    onClick = {
                                        showMenu = false
                                        onCloseDialog()
                                    }
                                )
                            }
                        }
                    }
                )
            }
        ) { paddingValues ->
            WebViewComposable(
                url = url,
                allowedBaseUrl = viewModel.documentationBaseUrl,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun WebViewComposable(url: String, allowedBaseUrl: String, modifier: Modifier = Modifier) {
    var isLoading by remember { mutableStateOf(true) }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: android.webkit.WebResourceRequest?
                        ): Boolean {
                            val requestUrl = request?.url?.toString() ?: return true
                            if (requestUrl.startsWith(allowedBaseUrl)) {
                                return false
                            }
                            val intent = Intent(Intent.ACTION_VIEW, request.url)
                            context.startActivity(intent)
                            return true
                        }

                        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                            super.onPageStarted(view, url, favicon)
                            isLoading = true
                        }

                        override fun onPageFinished(view: WebView, url: String) {
                            super.onPageFinished(view, url)
                            isLoading = false
                        }
                    }
                    loadUrl(url)
                }
            },
            update = { webView ->
                webView.loadUrl(url)
            }
        )

        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
    }
}

private fun openInBrowser(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, url.toUri()).apply {
        setPackage("com.android.chrome")
    }
    try {
        context.startActivity(intent)
    } catch (e: android.content.ActivityNotFoundException) {
        val genericIntent = Intent(Intent.ACTION_VIEW, url.toUri())
        context.startActivity(genericIntent)
    }
}

private fun shareUrl(context: Context, url: String) {
    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, url)
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, null)
    context.startActivity(shareIntent)
}