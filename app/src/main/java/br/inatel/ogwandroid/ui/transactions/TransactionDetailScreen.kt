package br.inatel.ogwandroid.ui.transactions

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

import kotlinx.parcelize.Parcelize
import android.os.Parcelable
import androidx.compose.ui.res.stringResource
import br.inatel.ogwandroid.R

@Parcelize
data class TransactionDetail(val transactionId: Int) : Parcelable

@Composable
fun TransactionDetailScreen(
    itemId: Int,
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = stringResource(R.string.str_details_for_transaction, itemId))
    }
}