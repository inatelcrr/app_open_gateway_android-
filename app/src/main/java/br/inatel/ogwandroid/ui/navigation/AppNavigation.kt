package br.inatel.ogwandroid.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable
import androidx.navigation3.runtime.NavKey
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.outlined.CarRental
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.inatel.ogwandroid.R
import br.inatel.ogwandroid.ui.navigation.TopLevelDestination.Companion.isTopLevel
import kotlin.collections.any
import kotlin.collections.find
import kotlin.collections.forEach
import kotlin.collections.lastOrNull
import kotlin.collections.mapNotNull

@Serializable
data object HomeNavKey : NavKey

@Serializable
data object RideNavKey : NavKey

@Serializable
data object OperationsNavKey : NavKey

@Serializable
data class Profile(val initialDestination: String? = null) : NavKey

enum class TopLevelDestination(
    val navKey: NavKey,
    @param:StringRes val label: Int,
    val imageVector: ImageVector,
) {
    Home(
        navKey = HomeNavKey,
        label = R.string.home,
        imageVector = Icons.Outlined.Home,
    ),
    Ride(
        navKey = RideNavKey,
        label = R.string.ride,
        imageVector = Icons.Outlined.DirectionsCar,
    ),

    Operations(
        navKey = OperationsNavKey,
        label = R.string.operations,
        imageVector = Icons.AutoMirrored.Outlined.List,
    ),

    ;

    companion object {
        val START_DESTINATION = Home

        /*
        fun fromNavKey(navKey: NavKey?): TopLevelDestination {
            return entries.find { it.navKey::class == navKey?.let { r -> r::class } }
                ?: START_DESTINATION
        }
        */

        fun NavKey.isTopLevel(): Boolean {
            return TopLevelDestination.entries.any { it.navKey::class == this::class }
        }
    }
}

private fun calculateNavigationLayoutType(
    navKey: NavKey?,
    defaultLayoutType: NavigationSuiteType,
): NavigationSuiteType {
    return when {
        navKey == null -> defaultLayoutType
        navKey.isTopLevel() -> defaultLayoutType
        //defaultLayoutType == NavigationSuiteType.NavigationBar -> NavigationSuiteType.None
        else -> defaultLayoutType
    }
}

@Composable
fun AppNavSuite(
    backStack: MutableList<NavKey>,
    modifier: Modifier = Modifier,
    viewModel: AppNavigationViewModel = hiltViewModel(),
    content: @Composable () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val currentNavKey = backStack.lastOrNull()
    val currentTopLevelDestination = backStack
        .mapNotNull { key ->
            TopLevelDestination.entries.find { it.navKey::class == key::class }
        }
        .lastOrNull {
            it.navKey !is Profile
        } ?: TopLevelDestination.START_DESTINATION

    val defaultLayoutType = NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(
        currentWindowAdaptiveInfo(),
    )
    val layoutType = calculateNavigationLayoutType(currentNavKey, defaultLayoutType)

    NavigationSuiteScaffold(
        modifier = modifier,
        layoutType = layoutType,
        navigationSuiteItems = {
            TopLevelDestination.entries.forEach {
                val isSelected = it == currentTopLevelDestination
                item(
                    selected = isSelected,
                    onClick = {
                        if (!isSelected) {
                            backStack.add(it.navKey)
                        }
                    },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (it == TopLevelDestination.Operations && uiState.newOperations > 0) {
                                    val badgeNumber = if (uiState.newOperations > 9) "9+" else uiState.newOperations.toString()
                                    Badge() {
                                        Text(badgeNumber)
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = it.imageVector,
                                contentDescription = stringResource(it.label),
                            )
                        }
                        /*
                        Icon(
                            imageVector = it.imageVector,
                            contentDescription = stringResource(it.label),
                        )
                         */
                    },
                    label = {
                        Text(text = stringResource(it.label))
                    },
                    alwaysShowLabel = false,
                )
            }
        },
    ) {
        content()
    }
}