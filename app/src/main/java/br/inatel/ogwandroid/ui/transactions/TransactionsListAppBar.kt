package br.inatel.ogwandroid.ui.transactions

import android.util.Log
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import br.inatel.ogwandroid.R

private const val TAG = "TransactionsListAppBar"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsListAppBar(
    title: String,
    modifier: Modifier = Modifier,
    showSearch: Boolean = true,
    showBack: Boolean = false,
    onBackClick: () -> Unit,
    onProfileClick: () -> Unit,
) {
    CenterAlignedTopAppBar(
        modifier = modifier,
        title = {
            Text(text = title)
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
        ),
        navigationIcon = {
            if (showSearch) {
                IconButton(onClick = { Log.d(TAG, "Transaction button clicked") }) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = stringResource(R.string.str_search)
                    )
                }
            }

            if (showBack) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.str_back)
                    )
                }
            }
        },
        actions = {
            IconButton(
                onClick = {
                    Log.d(TAG, "Transaction button clicked")
                },
            ) {
                Icon(
                    imageVector = Icons.Default.MonetizationOn,
                    contentDescription = stringResource(R.string.str_transactions_action),
                )
            }
            IconButton(
                onClick = onProfileClick,
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = stringResource(R.string.str_profile),
                )
            }
        }
    )
}
