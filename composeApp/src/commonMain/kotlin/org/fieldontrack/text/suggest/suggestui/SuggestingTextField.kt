package org.fieldontrack.text.suggest.suggestui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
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
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import org.fieldontrack.text.suggest.engine.HistoryCommitter
import org.fieldontrack.text.suggest.engine.NoopHistoryCommitter
import org.fieldontrack.text.suggest.engine.NoopTelemetry
import org.fieldontrack.text.suggest.engine.Query
import org.fieldontrack.text.suggest.engine.Suggestion
import org.fieldontrack.text.suggest.engine.SuggestionEngine
import org.fieldontrack.text.suggest.engine.Telemetry
import org.fieldontrack.text.suggest.engine.applySuggestion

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
    onOkClick: (() -> Unit)? = null,
) {
    var suggestions by remember { mutableStateOf(emptyList<Suggestion>()) }
//    val scope = rememberCoroutineScope() // kept for future cancellation control

    LaunchedEffect(value, fieldId, checklistId, suggestionKey) {
        snapshotFlow { value }
            .debounce(150)
            .collectLatest { v ->
                val q = Query(
                    textBeforeCursor = v,
                    fieldId = fieldId,
                    checklistId = checklistId,
                    max = 10,
                    suggestionKey = suggestionKey,
                )
                engine.suggestions(q).collectLatest { list ->
                    suggestions = list
                    list.forEach { telemetry.impression(fieldId, it) }
                }
            }
    }

    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text("Type here") },
            modifier = Modifier.fillMaxWidth()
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
                    ListItem(
                        headlineContent = { Text(s.text) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                telemetry.selection(fieldId, s)
                                val tail =
                                    value.takeLastWhile { it.isLetterOrDigit() || it == '\'' }
                                val saved = (s.text.length - tail.length).coerceAtLeast(0)
                                telemetry.keystrokesSaved(fieldId, saved)
                                onValueChange(applySuggestion(value, s))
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
        Button(
            onClick = {
                val key = suggestionKey ?: fieldId
                val phrase = value.trim()
                if (phrase.isNotEmpty()) {
                    committer.commit(key, phrase)
                }
                onOkClick?.invoke()
            },
            modifier = Modifier.padding(top = 8.dp)
        ) { Text("OK") }
    }
}
