package com.example.financeapp.ui.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionRepository
import com.example.financeapp.domain.TransactionType
import com.example.financeapp.domain.TransactionWriteException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import android.util.Log
private const val EDITOR_LOG_TAG = "EditorViewModel"
enum class EditorStatus {
    EDITING,
    SAVING,
    SAVED,
    SAVE_FAILED,
}

data class EditorState(
    val amount: String = "",
    val description: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val status: EditorStatus = EditorStatus.EDITING,
    val amountError: Boolean = false,
    val descriptionError: Boolean = false,
)

sealed interface EditorIntent {
    data class AmountChanged(val value: String) : EditorIntent
    data class DescriptionChanged(val value: String) : EditorIntent
    data class TypeChanged(val value: TransactionType) : EditorIntent
    data object Save : EditorIntent
}

internal class EditorViewModel(
    private val repository: TransactionRepository,
) : ViewModel() {

    private val mutableState = MutableStateFlow(EditorState())
    val state: StateFlow<EditorState> = mutableState.asStateFlow()

    fun onIntent(intent: EditorIntent) {
        when (intent) {
            is EditorIntent.AmountChanged -> mutableState.update {
                it.copy(
                    amount = intent.value,
                    amountError = false,
                    status = EditorStatus.EDITING,
                )
            }

            is EditorIntent.DescriptionChanged -> mutableState.update {
                it.copy(
                    description = intent.value,
                    descriptionError = false,
                    status = EditorStatus.EDITING,
                )
            }

            is EditorIntent.TypeChanged -> mutableState.update {
                it.copy(type = intent.value)
            }

            EditorIntent.Save -> save()
        }
    }

    private fun save() {
        val current = state.value

        if (current.status == EditorStatus.SAVING ||
            current.status == EditorStatus.SAVED
        ) {
            return
        }

        val amount = current.amount.trim().toIntOrNull()
        val description = current.description.trim()

        if (amount == null || amount <= 0 || description.isEmpty()) {
            mutableState.update {
                it.copy(
                    status = EditorStatus.EDITING,
                    amountError = amount == null || amount <= 0,
                    descriptionError = description.isEmpty(),
                )
            }
            return
        }

        mutableState.value = current.copy(
            status = EditorStatus.SAVING,
            amountError = false,
            descriptionError = false,
        )

        viewModelScope.launch {
            try {
                repository.add(
                    Transaction(
                        amount = amount,
                        type = current.type,
                        description = description,
                    ),
                )
                mutableState.update {
                    it.copy(status = EditorStatus.SAVED)
                }
            } catch (error: TransactionWriteException) {
                Log.e(
                    EDITOR_LOG_TAG,
                    "Could not save transaction",
                    error,
                )
                mutableState.update {
                    it.copy(status = EditorStatus.SAVE_FAILED)
                }
            }
        }
    }

    companion object {
        fun factory(repository: TransactionRepository) = viewModelFactory {
            initializer {
                EditorViewModel(repository)
            }
        }
    }
}
