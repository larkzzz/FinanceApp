package com.example.financeapp.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

sealed interface HistoryState {
    data object Loading : HistoryState

    data class Ready(
        val transactions: List<Transaction>,
        val balance: Long,
    ) : HistoryState

    data object LoadFailed : HistoryState
}

sealed interface HistoryIntent {
    data object Retry : HistoryIntent
}

internal class HistoryViewModel(
    private val repository: TransactionRepository,
) : ViewModel() {

    private val mutableState = MutableStateFlow<HistoryState>(HistoryState.Loading)
    val state: StateFlow<HistoryState> = mutableState.asStateFlow()

    private var observeJob: Job? = null

    init {
        observeHistory()
    }

    fun onIntent(intent: HistoryIntent) {
        when (intent) {
            HistoryIntent.Retry -> observeHistory()
        }
    }

    private fun observeHistory() {
        observeJob?.cancel()
        mutableState.value = HistoryState.Loading

        observeJob = repository.observeTransactions()
            .onEach { transactions ->
                mutableState.value = HistoryState.Ready(
                    transactions = transactions,
                    balance = transactions.sumOf(Transaction::signedAmount),
                )
            }
            .catch {
                mutableState.value = HistoryState.LoadFailed
            }
            .launchIn(viewModelScope)
    }

    companion object {
        fun factory(repository: TransactionRepository) = viewModelFactory {
            initializer {
                HistoryViewModel(repository)
            }
        }
    }
}
