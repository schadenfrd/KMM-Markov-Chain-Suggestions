package org.fieldontrack.text.suggest.suggestui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import org.fieldontrack.text.suggest.engine.*

@Composable
fun SuggestingTextField(
    value: String,
    onValueChange: (String) -> Unit,
    fieldId: String,
    checklistId: String? = null,
    engine: SuggestionEngine,
    modifier: Modifier = Modifier,
    telemetry: Telemetry = NoopTelemetry,
    suggestionKey: String? = null,
    committer: HistoryCommitter = NoopHistoryCommitter,
    admin: HistoryAdmin? = null,
    definition: FieldDefinition? = null,
    onOkClick: (() -> Unit)? = null,
    showInlineOk: Boolean = true,
) {
    var suggestions by remember { mutableStateOf(emptyList<Suggestion>()) }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    var textFieldValue by remember(value) { mutableStateOf(TextFieldValue(value, selection = TextRange(value.length))) }

    // trigger refresh after admin actions
    var refreshTick by remember { mutableStateOf(0) }

    fun effectiveKey(): String = definition?.suggestionKey ?: suggestionKey ?: fieldId

    fun commit() {
        val key = effectiveKey()
        val phrase = textFieldValue.text.trim()
        if (phrase.isNotEmpty()) {
            committer.commit(key, phrase)
        }
        onOkClick?.invoke()
        suggestions = emptyList()
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
    }

    LaunchedEffect(textFieldValue, fieldId, checklistId, suggestionKey, definition, refreshTick) {
        snapshotFlow { textFieldValue }
            .debounce(150)
            .collectLatest { tfv ->
                val cursor = tfv.selection.start.coerceIn(0, tfv.text.length)
                val before = tfv.text.substring(0, cursor)
                val after = tfv.text.substring(cursor)
                val q = Query(
                    textBeforeCursor = before,
                    textAfterCursor = after,
                    fieldId = fieldId,
                    checklistId = checklistId,
                    max = definition?.maxItems ?: 10,
                    suggestionKey = effectiveKey(),
                    queryId = definition?.queryId,
                )
                engine.suggestions(q).collectLatest { list ->
                    suggestions = list
                    list.forEach { telemetry.impression(fieldId, it) }
                }
            }
    }

    Column(modifier = modifier) {
        OutlinedTextField(
            value = textFieldValue,
            onValueChange = { newV ->
                textFieldValue = newV
                onValueChange(newV.text)
            },
            label = { Text("Type here") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                onDone = { commit() },
                onGo = { commit() },
                onSearch = { commit() },
                onSend = { commit() },
            ),
            trailingIcon = if (showInlineOk) {
                {
                    Text(
                        "\u2713", // checkmark
                        modifier = Modifier
                            .clickable { commit() }
                            .padding(horizontal = 4.dp)
                    )
                }
            } else null,
            modifier = Modifier
                .fillMaxWidth()
                .onPreviewKeyEvent { event ->
                    if ((event.key == Key.Enter || event.key == Key.NumPadEnter) &&
                        event.type == KeyEventType.KeyUp
                    ) {
                        commit()
                        true
                    } else {
                        false
                    }
                }
        )
        if (suggestions.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .heightIn(max = 180.dp)
            ) {
                items(suggestions.size) { idx ->
                    val s = suggestions[idx]
                    val keyNow = effectiveKey()
                    val pinned = admin?.isPinned(keyNow, s.text) == true
                    ListItem(
                        headlineContent = {
                            Text(
                                s.text,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        trailingContent = {
                            Row {
                                Text(
                                    if (pinned) "\uD83D\uDCCC" else "\uD83D\uDCCD", // pushpin vs map pin
                                    modifier = Modifier
                                        .padding(end = 12.dp)
                                        .clickable {
                                            if (pinned) admin?.unpin(keyNow, s.text) else admin?.pin(keyNow, s.text)
                                            refreshTick++
                                        }
                                )
                                Text(
                                    "\u2715", // X
                                    modifier = Modifier.clickable {
                                        admin?.delete(keyNow, s.text)
                                        refreshTick++
                                    }
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                telemetry.selection(fieldId, s)
                                val tail = textFieldValue.text.takeLastWhile { it.isLetterOrDigit() || it == '\'' }
                                val saved = (s.text.length - tail.length).coerceAtLeast(0)
                                telemetry.keystrokesSaved(fieldId, saved)
                                val newText = applySuggestion(textFieldValue.text, s)
                                onValueChange(newText)
                                textFieldValue = TextFieldValue(newText, selection = TextRange(newText.length))
                            }
                    )
                    if (idx < suggestions.lastIndex) HorizontalDivider(
                        modifier = Modifier,
                        thickness = DividerDefaults.Thickness,
                        color = DividerDefaults.color,
                    )
                }
            }
        }
    }
}
