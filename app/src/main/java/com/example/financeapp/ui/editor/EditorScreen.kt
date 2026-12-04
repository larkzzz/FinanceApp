package com.example.financeapp.ui.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.financeapp.R
import com.example.financeapp.domain.TransactionType

@Composable
@Suppress("FunctionNaming")
internal fun EditorScreen(state: EditorState, onIntent: (EditorIntent) -> Unit, onBack: () -> Unit) {
    val isSaving = state.status == EditorStatus.SAVING

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.editor_title),
            style = MaterialTheme.typography.headlineMedium,
        )
        EditorTypeSelector(
            selectedType = state.type,
            enabled = !isSaving,
            onTypeChanged = { onIntent(EditorIntent.TypeChanged(it)) },
        )
        EditorAmountField(
            value = state.amount,
            hasError = state.amountError,
            enabled = !isSaving,
            onValueChanged = { onIntent(EditorIntent.AmountChanged(it)) },
        )
        EditorDescriptionField(
            value = state.description,
            hasError = state.descriptionError,
            enabled = !isSaving,
            onValueChanged = { onIntent(EditorIntent.DescriptionChanged(it)) },
        )
        EditorSaveError(status = state.status)
        EditorSaveButton(
            isSaving = isSaving,
            enabled = !isSaving && state.status != EditorStatus.SAVED,
            onSave = { onIntent(EditorIntent.Save) },
        )
        TextButton(onClick = onBack) {
            Text(stringResource(R.string.editor_back))
        }
    }
}

@Composable
@Suppress("FunctionNaming")
private fun EditorTypeSelector(
    selectedType: TransactionType,
    enabled: Boolean,
    onTypeChanged: (TransactionType) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = selectedType == TransactionType.INCOME,
            onClick = { onTypeChanged(TransactionType.INCOME) },
            label = { Text(stringResource(R.string.editor_income)) },
            enabled = enabled,
        )
        FilterChip(
            selected = selectedType == TransactionType.EXPENSE,
            onClick = { onTypeChanged(TransactionType.EXPENSE) },
            label = { Text(stringResource(R.string.editor_expense)) },
            enabled = enabled,
        )
    }
}

@Composable
@Suppress("FunctionNaming")
private fun EditorAmountField(value: String, hasError: Boolean, enabled: Boolean, onValueChanged: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChanged,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(stringResource(R.string.editor_amount)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        isError = hasError,
        singleLine = true,
        enabled = enabled,
    )
    if (hasError) {
        Text(
            text = stringResource(R.string.editor_amount_error),
            color = MaterialTheme.colorScheme.error,
        )
    }
}

@Composable
@Suppress("FunctionNaming")
private fun EditorDescriptionField(
    value: String,
    hasError: Boolean,
    enabled: Boolean,
    onValueChanged: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChanged,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(stringResource(R.string.editor_description)) },
        isError = hasError,
        singleLine = true,
        enabled = enabled,
    )
    if (hasError) {
        Text(
            text = stringResource(R.string.editor_description_error),
            color = MaterialTheme.colorScheme.error,
        )
    }
}

@Composable
@Suppress("FunctionNaming")
private fun EditorSaveError(status: EditorStatus) {
    if (status == EditorStatus.SAVE_FAILED) {
        Text(
            text = stringResource(R.string.editor_save_error),
            color = MaterialTheme.colorScheme.error,
        )
    }
}

@Composable
@Suppress("FunctionNaming")
private fun EditorSaveButton(isSaving: Boolean, enabled: Boolean, onSave: () -> Unit) {
    Button(
        onClick = onSave,
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
    ) {
        if (isSaving) {
            CircularProgressIndicator()
        } else {
            Text(stringResource(R.string.editor_save))
        }
    }
}
