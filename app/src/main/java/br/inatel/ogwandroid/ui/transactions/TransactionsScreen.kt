package br.inatel.ogwandroid.ui.transactions

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.layout.rememberPaneExpansionState
import androidx.compose.material3.adaptive.navigation.BackNavigationBehavior
import androidx.compose.material3.adaptive.navigation.NavigableListDetailPaneScaffold
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import br.inatel.ogwandroid.ui.navigation.TopLevelDestination
import kotlinx.coroutines.launch

private const val TAG = "TransactionsScreen"

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun TransactionsScreen(
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scaffoldNavigator = rememberListDetailPaneScaffoldNavigator<TransactionDetail>()
    val scope = rememberCoroutineScope()
    //val backNavigationBehavior = BackNavigationBehavior.PopUntilScaffoldValueChange

    val paneExpansionState = rememberPaneExpansionState()
    LaunchedEffect(Unit) {
        paneExpansionState.setFirstPaneProportion(0.25f)
    }
    val isListPaneVisible = scaffoldNavigator.scaffoldValue[ListDetailPaneScaffoldRole.List] != PaneAdaptedValue.Hidden
    val isDetailPaneVisible = scaffoldNavigator.scaffoldValue[ListDetailPaneScaffoldRole.Detail] != PaneAdaptedValue.Hidden

    Scaffold(
        modifier = modifier,
        topBar = {
            TransactionsListAppBar(
//                title = stringResource(TopLevelDestination.Transactions.label),
                title = "Transactions",
                showSearch = isListPaneVisible,
                showBack = (!isListPaneVisible && isDetailPaneVisible),
                onBackClick = {
                    scope.launch {
                        scaffoldNavigator.navigateBack(BackNavigationBehavior.PopUntilScaffoldValueChange)
                    }
                },
                onProfileClick = onProfileClick
            )
        },
    ) { contentPadding ->
        NavigableListDetailPaneScaffold(
            modifier = Modifier.padding(contentPadding),
            navigator = scaffoldNavigator,
            paneExpansionState = paneExpansionState,
            listPane = {
                AnimatedPane {
                    TransactionsListScreen(
                        onTransactionClick = { item ->
                            // Navigate to the detail pane with the passed item
                            scope.launch {
                                scaffoldNavigator.navigateTo(
                                    ListDetailPaneScaffoldRole.Detail,
                                    TransactionDetail(item)
                                )
                            }
                        },
                    )
                }
            },
            detailPane = {
                AnimatedPane {
                    // Show the detail pane content if selected item is available
                    scaffoldNavigator.currentDestination?.contentKey?.let {
                        Column {
                            // Allow users to dismiss the detail pane. Use back navigation to
                            // hide an expanded detail pane.
                            /*
                            if (scaffoldNavigator.scaffoldValue[ListDetailPaneScaffoldRole.Detail] == PaneAdaptedValue.Expanded) {
                                // Material design principles promote the usage of a right-aligned
                                // close (X) button.
                                IconButton(
                                    modifier = Modifier.align(Alignment.End).padding(16.dp),
                                    onClick = {
                                        scope.launch {
                                            scaffoldNavigator.navigateBack(backNavigationBehavior)
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Close")
                                }
                            }
                            */
                            TransactionDetailScreen(it.transactionId)
                        }
                    }
                }
            },
        )
    }
}


@Composable
private fun TransactionsListScreen(onTransactionClick: (Int) -> Unit) {
    val transactions = (1..20).toList()
    LazyColumn(modifier = Modifier
        .fillMaxSize()
    ) {
        items(transactions) { transactionId ->
            Text(
                text = "Transaction $transactionId",
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onTransactionClick(transactionId) }
                    .padding(16.dp)
            )
        }
    }
}