package org.fieldontrack.text.suggest

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.fieldontrack.text.suggest.suggestui.DemoEngineProvider
import org.fieldontrack.text.suggest.suggestui.DemoTelemetry
import org.fieldontrack.text.suggest.suggestui.SuggestingTextField
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun MainContent() {
    var input by remember { mutableStateOf("") }
    var okCount by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.primaryContainer)
            .safeContentPadding()
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val engine = remember { DemoEngineProvider.demoEngine() }

        SuggestingTextField(
            value = input,
            onValueChange = { input = it },
            fieldId = "resolution",
            checklistId = "default",
            engine = engine,
            modifier = Modifier.fillMaxWidth(),
            telemetry = DemoTelemetry
        )
        Spacer(Modifier.height(12.dp))
        Button(onClick = { okCount += 1 }) {
            Text("OK")
        }
        Spacer(Modifier.height(12.dp))
        Text("OK pressed $okCount times")
    }
}

@Preview
@Composable
fun MainContentPreview() {
    MaterialTheme {
        MainContent()
    }
}