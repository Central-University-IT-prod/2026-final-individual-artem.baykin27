@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.example.loanhub.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.SelectableDates
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val DISPLAY_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy")

private object PastOrPresentSelectableDates : SelectableDates {
    override fun isSelectableDate(utcTimeMillis: Long): Boolean =
        utcTimeMillis <= System.currentTimeMillis()

    override fun isSelectableYear(year: Int): Boolean =
        year <= LocalDate.now().year
}

/**
 * Converts raw digits (up to 8) to DD.MM.YYYY format.
 */
fun formatDateDigits(digits: String): String {
    val d = digits.filter { it.isDigit() }.take(8)
    return when (d.length) {
        0 -> ""
        1, 2 -> d
        3, 4 -> "${d.take(2)}.${d.drop(2)}"
        else -> "${d.take(2)}.${d.take(4).drop(2)}.${d.drop(4)}"
    }
}

/** @deprecated Use formatDateDigits */
fun formatDateInput(input: String): String = formatDateDigits(input)

fun millisToDateString(millis: Long): String {
    val date = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
    return date.format(DISPLAY_FORMAT)
}

fun dateStringToMillis(value: String): Long? {
    if (value.length != 10 || value[2] != '.' || value[5] != '.') return null
    return try {
        val date = LocalDate.parse(value, DISPLAY_FORMAT)
        date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    } catch (_: Exception) {
        null
    }
}

@Composable
fun DateTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    supportingText: @Composable (() -> Unit)? = null,
    imeAction: ImeAction = ImeAction.Next,
    onFocusLost: (() -> Unit)? = null
) {
    val focusManager = LocalFocusManager.current
    var showPicker by remember { mutableStateOf(false) }

    val digits = value.filter { it.isDigit() }
    OutlinedTextField(
        value = digits,
        onValueChange = { newValue: String ->
            val filtered = newValue.filter { c -> c.isDigit() }.take(8)
            onValueChange(filtered)
        },
        label = { Text(label) },
        modifier = modifier.onFocusChanged { if (!it.isFocused) onFocusLost?.invoke() },
        visualTransformation = DateVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = imeAction),
        isError = isError,
        supportingText = supportingText,
        singleLine = true,
        keyboardActions = KeyboardActions(
            onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Next) },
            onDone = { focusManager.clearFocus() }
        ),
        trailingIcon = {
            IconButton(onClick = { showPicker = true }) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = "Выбрать дату"
                )
            }
        }
    )

    if (showPicker) {
        val parsed = dateStringToMillis(formatDateDigits(digits))
        val nowMillis = System.currentTimeMillis()
        val initialMillis = when {
            parsed != null && parsed <= nowMillis -> parsed
            else -> nowMillis
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis,
            initialDisplayMode = androidx.compose.material3.DisplayMode.Picker,
            selectableDates = PastOrPresentSelectableDates
        )
        androidx.compose.material3.DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            onValueChange(millisToDateString(millis).filter { it.isDigit() })
                        }
                        showPicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text("Отмена")
                }
            }
        ) {
            androidx.compose.material3.DatePicker(state = datePickerState)
        }
    }
}
