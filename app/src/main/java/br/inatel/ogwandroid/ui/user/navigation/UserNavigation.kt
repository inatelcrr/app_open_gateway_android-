package br.inatel.ogwandroid.ui.user.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import br.inatel.ogwandroid.R
import br.inatel.ogwandroid.ui.user.SignInScreen
import br.inatel.ogwandroid.ui.user.SignUpScreen
import br.inatel.ogwandroid.ui.user.WelcomeScreen
import kotlinx.serialization.Serializable

@Serializable
data object WelcomeNavKey : NavKey

@Serializable
data object SignInNavKey : NavKey

@Serializable
data object SignUpNavKey : NavKey

@OptIn(ExperimentalMaterial3AdaptiveApi::class, ExperimentalSharedTransitionApi::class)
@Composable
fun UserNavigation(
    modifier: Modifier = Modifier,
) {
    val backStack = rememberNavBackStack(WelcomeNavKey)

    NavDisplay(
        modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing),
        backStack = backStack,
        sceneStrategies = listOf(rememberListDetailSceneStrategy()),
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = { backStackKey ->
            when (backStackKey) {
                is WelcomeNavKey -> NavEntry(backStackKey) {
                    WelcomeScreen(
                        navigateToSignIn = {
                            backStack.clear()
                            backStack.add(SignInNavKey)
                        },
                        navigateToSignUp = {
                            backStack.clear()
                            backStack.add(SignUpNavKey)
                        }
                    )
                }

                is SignInNavKey -> NavEntry(backStackKey) {
                    SignInScreen(
                        navigateToWelcome = {
                            backStack.clear()
                            backStack.add(WelcomeNavKey)
                        }
                    )
                }

                is SignUpNavKey -> NavEntry(backStackKey) {
                    SignUpScreen(
                        navigateToSignIn = {
                            backStack.clear()
                            backStack.add(SignInNavKey)
                        },
                        navigateToWelcome = {
                            backStack.clear()
                            backStack.add(WelcomeNavKey)
                        }
                    )
                }

                else -> NavEntry(backStackKey) {
                    Text(stringResource(R.string.str_unknown_destination, backStackKey))
                }
            }
        }
    )
}