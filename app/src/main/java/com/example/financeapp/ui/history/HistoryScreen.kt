package com.example.financeapp.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.financeapp.R
import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionType

@Composable
@Suppress("FunctionNaming")
internal fun HistoryScreen(state: HistoryState, onIntent: (HistoryIntent) -> Unit, onAddClick: () -> Unit) {
    when (state) {
        HistoryState.Loading -> LoadingContent()

        HistoryState.LoadFailed -> ErrorContent(
            onRetry = {
                onIntent(HistoryIntent.Retry)
            },
        )

        is HistoryState.Ready -> ReadyContent(
            state = state,
            onAddClick = onAddClick,
        )
    }
}

@Composable
@Suppress("FunctionNaming")
private fun LoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
@Suppress("FunctionNaming")
private fun ErrorContent(onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(stringResource(R.string.history_load_error))
        Button(onClick = onRetry) {
            Text(stringResource(R.string.history_retry))
        }
    }
}

@Composable
@Suppress("FunctionNaming")
private fun ReadyContent(state: HistoryState.Ready, onAddClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.history_title),
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = stringResource(R.string.history_balance, state.balance),
            style = MaterialTheme.typography.headlineSmall,
        )
        Button(
            onClick = onAddClick,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.history_add))
        }

        if (state.transactions.isEmpty()) {
            Text(stringResource(R.string.history_empty))
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(
                items = state.transactions,
                key = Transaction::id,
            ) { transaction ->
                TransactionRow(transaction)
            }
        }
    }
}

@Composable
@Suppress("FunctionNaming")
private fun TransactionRow(transaction: Transaction) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = transaction.description,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = when (transaction.type) {
                    TransactionType.INCOME -> stringResource(
                        R.string.history_income_amount,
                        transaction.amount,
                    )

                    TransactionType.EXPENSE -> stringResource(
                        R.string.history_expense_amount,
                        transaction.amount,
                    )
                },
            )
        }
    }
}
