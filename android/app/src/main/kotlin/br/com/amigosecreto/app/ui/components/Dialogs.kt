package br.com.amigosecreto.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import br.com.amigosecreto.app.R
import br.com.amigosecreto.app.domain.util.LocalizedMessages

@Composable
fun ManualParticipantDialog(
    initialName: String = "",
    initialPhone: String = "",
    customTitle: String? = null,
    phoneReviewNotice: String? = null,
    suggestedDdd: String? = null,
    onDismiss: () -> Unit,
    onConfirm: (name: String, phone: String) -> Boolean
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    var phone by remember(initialPhone) { mutableStateOf(initialPhone) }
    val isReviewing = phoneReviewNotice != null
    val isMissingDdd = phoneReviewNotice == LocalizedMessages.missingAreaCode()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                customTitle ?: stringResource(
                    when {
                        isMissingDdd -> R.string.dialog_missing_ddd_title
                        isReviewing -> R.string.dialog_review_phone_title
                        else -> R.string.dialog_add_participant_title
                    }
                )
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (isReviewing) {
                    val hintText = when {
                        isMissingDdd && suggestedDdd != null ->
                            stringResource(R.string.dialog_missing_ddd_suggested, suggestedDdd)
                        isMissingDdd ->
                            stringResource(R.string.dialog_missing_ddd_plain)
                        else ->
                            stringResource(R.string.dialog_review_foreign_phone, phoneReviewNotice ?: "")
                    }
                    Text(hintText)
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.dialog_name_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = {
                        Text(
                            stringResource(
                                if (isReviewing) R.string.dialog_phone_review_label
                                else R.string.dialog_phone_manual_label
                            )
                        )
                    },
                    placeholder = { Text(stringResource(R.string.dialog_phone_placeholder)) },
                    supportingText = if (!isReviewing) {
                        { Text(stringResource(R.string.dialog_phone_supporting)) }
                    } else null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (onConfirm(name, phone)) {
                        onDismiss()
                    }
                }
            ) {
                Text(
                    stringResource(
                        if (isReviewing) R.string.common_confirm_and_add else R.string.common_add
                    )
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_cancel))
            }
        }
    )
}

@Composable
fun EditParticipantNameDialog(
    currentName: String,
    phone: String?,
    onDismiss: () -> Unit,
    onConfirm: (newName: String) -> Boolean
) {
    var name by remember(currentName) { mutableStateOf(currentName) }
    val contatoInfo = if (!phone.isNullOrBlank()) " ($phone)" else ""

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_edit_name_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.dialog_edit_name_prompt, contatoInfo))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.dialog_name_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (onConfirm(name)) {
                        onDismiss()
                    }
                }
            ) {
                Text(stringResource(R.string.common_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_cancel))
            }
        }
    )
}

@Composable
fun EditEventDialog(
    currentEventName: String,
    currentBudget: String,
    currencySymbol: String,
    onEventNameChange: (String) -> Unit,
    onBudgetChange: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.setup_edit_event_dialog_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = currentEventName,
                    onValueChange = onEventNameChange,
                    label = { Text(stringResource(R.string.setup_event_name_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = currentBudget,
                    onValueChange = onBudgetChange,
                    label = { Text(stringResource(R.string.setup_budget_label)) },
                    prefix = { Text("$currencySymbol ") },
                    placeholder = { Text(stringResource(R.string.setup_budget_placeholder)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_save))
            }
        }
    )
}
