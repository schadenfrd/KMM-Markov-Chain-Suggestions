package org.fieldontrack.text.suggest.suggestui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import org.fieldontrack.text.suggest.engine.Query
import org.fieldontrack.text.suggest.engine.Suggestion
import org.fieldontrack.text.suggest.engine.SuggestionEngine
import org.fieldontrack.text.suggest.engine.applySuggestion

@Composable
fun SuggestingTextField(
    value: String,
    onValueChange: (String) -> Unit,
    fieldId: String,
    checklistId: String? = null,
    engine: SuggestionEngine,
    modifier: Modifier = Modifier,
    telemetry: org.fieldontrack.text.suggest.engine.Telemetry = org.fieldontrack.text.suggest.engine.NoopTelemetry,
) {
    var suggestions by remember { mutableStateOf(emptyList<Suggestion>()) }
    val scope = rememberCoroutineScope() // kept for future cancellation control

    LaunchedEffect(value, fieldId, checklistId) {
        snapshotFlow { value }
            .debounce(150)
            .collectLatest { v ->
                val q = Query(textBeforeCursor = v, fieldId = fieldId, checklistId = checklistId, max = 5)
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                suggestions.forEach { s ->
                    AssistChip(
                        onClick = {
                            telemetry.selection(fieldId, s)
                            val tail = value.takeLastWhile { it.isLetterOrDigit() || it == '\'' }
                            val saved = (s.text.length - tail.length).coerceAtLeast(0)
                            telemetry.keystrokesSaved(fieldId, saved)
                            onValueChange(applySuggestion(value, s))
                        },
                        label = { Text(s.text) },
                        colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    )
                }
            }
        }
    }
}
