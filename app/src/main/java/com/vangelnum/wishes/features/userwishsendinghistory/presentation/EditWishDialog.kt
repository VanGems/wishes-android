package com.vangelnum.wishes.features.userwishsendinghistory.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.vangelnum.wishes.R
import com.vangelnum.wishes.features.home.getwish.data.model.Wish
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditWishDialog(
    wish: Wish,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (text: String, openDate: String, maxViewers: Int?, isBlurred: Boolean) -> Unit
) {
    var text by remember(wish.id) { mutableStateOf(wish.text) }
    var openDate by remember(wish.id) { mutableStateOf(wish.openDate) }
    var maxViewersText by remember(wish.id) { mutableStateOf(wish.maxViewers?.toString().orEmpty()) }
    var isBlurred by remember(wish.id) { mutableStateOf(wish.isBlurred) }
    var showDatePicker by remember { mutableStateOf(false) }

    val initialMillis = remember(openDate) { parseDateMillis(openDate) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialMillis
    )

    LaunchedEffect(datePickerState.selectedDateMillis) {
        datePickerState.selectedDateMillis?.let { millis ->
            openDate = Instant.ofEpochMilli(millis)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
                .format(DateTimeFormatter.ISO_LOCAL_DATE)
        }
    }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        properties = DialogProperties(dismissOnClickOutside = !isSaving),
        title = { Text(stringResource(R.string.edit_wish_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.take(5000) },
                    label = { Text(stringResource(R.string.edit_wish_text_label)) },
                    modifier = Modifier.fillMaxWidth().height(140.dp),
                    enabled = !isSaving
                )
                OutlinedTextField(
                    value = maxViewersText,
                    onValueChange = { input ->
                        maxViewersText = input.filter { it.isDigit() }.take(6)
                    },
                    label = { Text(stringResource(R.string.edit_wish_max_views_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !isSaving,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(stringResource(R.string.edit_wish_blur_label))
                    Switch(
                        checked = isBlurred,
                        onCheckedChange = { isBlurred = it },
                        enabled = !isSaving
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(stringResource(R.string.edit_wish_open_date_label))
                    TextButton(
                        onClick = { showDatePicker = true },
                        enabled = !isSaving
                    ) {
                        Text(openDate)
                    }
                }
                Spacer(modifier = Modifier.padding(4.dp))
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSaving && text.isNotBlank(),
                onClick = {
                    val mv = maxViewersText.toIntOrNull()
                    onSave(text.trim(), openDate, mv, isBlurred)
                }
            ) {
                Text(stringResource(R.string.edit_wish_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) {
                Text(stringResource(R.string.cancel))
            }
        }
    )

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

private fun parseDateMillis(isoDate: String): Long? = runCatching {
    LocalDate.parse(isoDate).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
}.getOrNull()
