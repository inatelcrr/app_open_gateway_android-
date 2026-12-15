package br.inatel.ogwandroid.ui

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import br.inatel.ogwandroid.R
import br.inatel.ogwandroid.ui.home.HomeScreen
import br.inatel.ogwandroid.ui.navigation.AppNavSuite
import br.inatel.ogwandroid.ui.navigation.HomeNavKey
import br.inatel.ogwandroid.ui.navigation.Profile
import br.inatel.ogwandroid.ui.navigation.RideNavKey
import br.inatel.ogwandroid.ui.navigation.OperationsNavKey
import br.inatel.ogwandroid.ui.operations.OperationsScreen
import br.inatel.ogwandroid.ui.profile.ProfileScreen
import br.inatel.ogwandroid.ui.ride.RideScreen
import kotlin.collections.removeLastOrNull

@Composable
fun MainApp() {
    val modifier = Modifier.fillMaxSize()
    MainNavigation(modifier)
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class, ExperimentalSharedTransitionApi::class)
@Composable
fun MainNavigation(
    modifier: Modifier,
) {
    val backStack = rememberNavBackStack(HomeNavKey)

    AppNavSuite(
        modifier = modifier,
        backStack = backStack,
    ) {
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
                    is HomeNavKey -> NavEntry(backStackKey) {
                        HomeScreen(
                            onProfileClick = {
                                backStack.add(Profile())
                            },
                            onNavigateToOperationsClick = {
                                backStack.clear()
                                backStack.add(OperationsNavKey)
                            },
                            onNavigateToRideClick = {
                                backStack.clear()
                                backStack.add(RideNavKey)
                            },
                            onNavigateToUserInfoClick = {
                                backStack.add(Profile(initialDestination = "UserInfo"))
                            },
                            onNavigateToUserRegistrationClick = {
                                backStack.add(Profile(initialDestination = "UserRegistration"))
                            },
                        )
                    }

                    is RideNavKey -> NavEntry(backStackKey) {
                        RideScreen(
                            onProfileClick = {
                                backStack.add(Profile())
                            },
                            onNavigateToUserRegistrationClick = {
                                backStack.add(Profile(initialDestination = "UserRegistration"))
                            },
                            onNavigateToOperationsClick = {
                                backStack.clear()
                                backStack.add(OperationsNavKey)
                            },
                        )
                    }

                    is OperationsNavKey -> NavEntry(
                        backStackKey,
                    ) {
                        OperationsScreen(
                            onProfileClick = {
                                backStack.add(Profile())
                            },
                        )
                    }

                    is Profile -> NavEntry(
                        backStackKey
                    ) {
                        ProfileScreen(
                            onNavigateToOperationsClick = {
                                backStack.clear()
                                backStack.add(OperationsNavKey)
                            },
//                            onNavigateToWelcomeClick = {
//                                backStack.clear()
//                                backStack.add()
//                            },
                            onBackClick = {
                                backStack.removeLastOrNull()
                            },
                            initialDestination = backStackKey.initialDestination,
                        )
                    }

                    else -> NavEntry(backStackKey) {
                        Text(stringResource(R.string.str_unknown_destination, backStackKey))
                    }
                }
            },
        )
    }
}

