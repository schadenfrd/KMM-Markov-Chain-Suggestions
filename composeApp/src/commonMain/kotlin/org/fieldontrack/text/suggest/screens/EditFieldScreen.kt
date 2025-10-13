package org.fieldontrack.text.suggest.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import org.fieldontrack.text.suggest.engine.FieldDefinition
import org.fieldontrack.text.suggest.engine.HistoryAdmin
import org.fieldontrack.text.suggest.engine.HistoryCommitter
import org.fieldontrack.text.suggest.engine.SuggestionEngine
import org.fieldontrack.text.suggest.engine.Telemetry
import org.fieldontrack.text.suggest.suggestui.SuggestingTextField

@Composable
fun EditFieldScreen(
    title: String,
    fieldId: String,
    definition: FieldDefinition,
    initialText: String,
    engine: SuggestionEngine,
    telemetry: Telemetry,
    committer: HistoryCommitter,
    admin: HistoryAdmin,
    onCommitAndClose: (finalText: String) -> Unit,
    onBack: () -> Unit,
) {
    var text by remember { mutableStateOf(initialText) }

    Column(Modifier.padding(16.dp)) {
        Row(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
            TextButton(onClick = onBack) { Text("Back") }
            Spacer(Modifier.width(8.dp))
            Text(title, style = MaterialTheme.typography.titleLarge)
        }

        val focusManager = LocalFocusManager.current
        val keyboardController = LocalSoftwareKeyboardController.current

        SuggestingTextField(
            value = text,
            onValueChange = { text = it },
            fieldId = fieldId,
            engine = engine,
            telemetry = telemetry,
            suggestionKey = definition.suggestionKey,
            committer = committer,
            admin = admin,
            definition = definition,
            onOkClick = { onCommitAndClose(text) },
            showInlineOk = false,
            modifier = Modifier.fillMaxWidth()
        )

        // Action buttons below the text field
        Row(Modifier.fillMaxWidth().padding(top = 12.dp)) {
            Button(
                onClick = {
                    // Cancel: discard, hide keyboard, and go back
                    keyboardController?.hide()
                    focusManager.clearFocus(force = true)
                    onBack()
                },
                modifier = Modifier.weight(1f)
            ) { Text("Cancel") }

            Spacer(Modifier.width(12.dp))

            Button(
                onClick = {
                    // Accept: commit phrase to history and close
                    val key = definition.suggestionKey ?: fieldId
                    val phrase = text.trim()
                    if (phrase.isNotEmpty()) {
                        committer.commit(key, phrase)
                    }
                    keyboardController?.hide()
                    focusManager.clearFocus(force = true)
                    onCommitAndClose(text)
                },
                modifier = Modifier.weight(1f)
            ) { Text("Accept") }
        }
    }
}
