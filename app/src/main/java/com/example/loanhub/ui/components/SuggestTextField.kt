package com.example.loanhub.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SuggestTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    suggestions: suspend (String) -> List<String>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    isError: Boolean = false,
    supportingText: @Composable (() -> Unit)? = null,
    imeAction: ImeAction = ImeAction.Next,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardType: KeyboardType = KeyboardType.Text,
    initialQueryWhenEmpty: String? = null,
    onDone: (() -> Unit)? = null,
    onFocusLost: (() -> Unit)? = null
) {
    val focusManager = LocalFocusManager.current
    var suggestionList by remember { mutableStateOf<List<String>>(emptyList()) }
    var showSuggestions by remember { mutableStateOf(false) }
    var job by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    var textFieldValue by remember { mutableStateOf(TextFieldValue(value, TextRange(value.length))) }

    LaunchedEffect(value) {
        if (textFieldValue.text != value) {
            textFieldValue = TextFieldValue(value, TextRange(value.length))
        }
    }

    LaunchedEffect(isFocused, value, initialQueryWhenEmpty) {
        if (!isFocused) {
            showSuggestions = false
            suggestionList = emptyList()
        } else if (value.isBlank() && !initialQueryWhenEmpty.isNullOrBlank()) {
            job?.cancel()
            scope.launch {
                delay(100)
                val list = suggestions(initialQueryWhenEmpty)
                suggestionList = list
                showSuggestions = list.isNotEmpty()
            }
        }
    }

    Column(modifier = modifier) {
        OutlinedTextField(
            value = textFieldValue,
            onValueChange = { newValue ->
                textFieldValue = newValue
                onValueChange(newValue.text)
                showSuggestions = newValue.text.isNotBlank() || initialQueryWhenEmpty != null
                job?.cancel()
                job = scope.launch {
                    delay(300)
                    val query = if (newValue.text.isNotBlank()) newValue.text else (initialQueryWhenEmpty ?: "")
                    suggestionList = if (query.isNotBlank()) suggestions(query) else emptyList()
                }
            },
            label = { Text(label) },
            modifier = modifier.fillMaxWidth().onFocusChanged { if (!it.isFocused) onFocusLost?.invoke() },
            interactionSource = interactionSource,
            enabled = enabled,
            singleLine = singleLine,
            isError = isError,
            supportingText = supportingText,
            visualTransformation = visualTransformation,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Next) },
                onDone = { if (onDone != null) onDone() else focusManager.clearFocus() }
            )
        )
        if (showSuggestions && suggestionList.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
            ) {
                suggestionList.take(5).forEach { item ->
                    Text(
                        text = item,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onValueChange(item)
                                textFieldValue = TextFieldValue(item, TextRange(item.length))
                                showSuggestions = false
                                suggestionList = emptyList()
                            }
                            .padding(12.dp)
                    )
                }
            }
        }
    }
}
