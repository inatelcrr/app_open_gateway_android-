package br.inatel.ogwandroid

import android.app.KeyguardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.inatel.ogwandroid.ui.MainActivityViewModel
import br.inatel.ogwandroid.ui.MainApp
import br.inatel.ogwandroid.ui.theme.OGWAndroidTheme
import kotlin.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import br.inatel.ogwandroid.ui.user.navigation.UserNavigation
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OGWAndroidTheme {
                val viewModel: MainActivityViewModel by viewModels()
                val splashScreen = installSplashScreen()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                splashScreen.setKeepOnScreenCondition {
                    uiState.loading
                }

                val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
                var showDeviceSecurityWarning by remember {
                    mutableStateOf(!keyguardManager.isDeviceSecure)
                }

                if (showDeviceSecurityWarning) {
                    AlertDialog(
                        onDismissRequest = { showDeviceSecurityWarning = false },
                        title = { Text(stringResource(R.string.str_device_not_secure_title)) },
                        text = { Text(stringResource(R.string.str_device_not_secure_description)) },
                        confirmButton = {
                            TextButton(onClick = { showDeviceSecurityWarning = false }) {
                                Text(stringResource(R.string.str_ok))
                            }
                        }
                    )
                }

                if (uiState.rateLimitErrorEvent != null) {
                    AlertDialog(
                        properties = DialogProperties(
                            dismissOnBackPress = false,
                            dismissOnClickOutside = false
                        ),
                        onDismissRequest = {
                            viewModel.onRateLimitErrorConsumed()
                        },
                        title = { Text(uiState.rateLimitErrorEvent!!.title) },
                        text = { Text(uiState.rateLimitErrorEvent!!.description) },
                        confirmButton = {
                            Button(onClick = {
                                viewModel.onRateLimitErrorConsumed()
                            }) {
                                Text(stringResource(R.string.str_ok))
                            }
                        }
                    )
                }

                Surface(
                    modifier = Modifier
                        .fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (uiState.isLogged) {
                        MainApp()
                    } else {
                        UserNavigation()
                    }
                }
            }
        }
    }
}