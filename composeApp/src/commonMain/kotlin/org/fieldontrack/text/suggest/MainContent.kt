package org.fieldontrack.text.suggest

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.MaterialTheme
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
    var text1 by remember { mutableStateOf("") }
    var text2 by remember { mutableStateOf("") }
    var text3 by remember { mutableStateOf("") }
    var text4 by remember { mutableStateOf("") }

    val engine = remember { DemoEngineProvider.demoEngine() }
    val committer = remember { DemoEngineProvider.committer }

    Column(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.primaryContainer)
            .safeContentPadding()
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Fields sharing def-A", style = MaterialTheme.typography.titleMedium)
        SuggestingTextField(
            value = text1,
            onValueChange = { text1 = it },
            fieldId = "field1",
            engine = engine,
            modifier = Modifier.fillMaxWidth(),
            telemetry = DemoTelemetry,
            suggestionKey = "def-A",
            committer = committer,
            onOkClick = {}
        )
        Spacer(Modifier.height(12.dp))
        SuggestingTextField(
            value = text2,
            onValueChange = { text2 = it },
            fieldId = "field2",
            engine = engine,
            modifier = Modifier.fillMaxWidth(),
            telemetry = DemoTelemetry,
            suggestionKey = "def-A",
            committer = committer,
            onOkClick = {}
        )

        Spacer(Modifier.height(16.dp))
        Text("Different definition def-B", style = MaterialTheme.typography.titleMedium)
        SuggestingTextField(
            value = text3,
            onValueChange = { text3 = it },
            fieldId = "field3",
            engine = engine,
            modifier = Modifier.fillMaxWidth(),
            telemetry = DemoTelemetry,
            suggestionKey = "def-B",
            committer = committer,
            onOkClick = {}
        )

        Spacer(Modifier.height(16.dp))
        Text("Custom key custom-X", style = MaterialTheme.typography.titleMedium)
        SuggestingTextField(
            value = text4,
            onValueChange = { text4 = it },
            fieldId = "field4",
            engine = engine,
            modifier = Modifier.fillMaxWidth(),
            telemetry = DemoTelemetry,
            suggestionKey = "custom-X",
            committer = committer,
            onOkClick = {}
        )
    }
}

@Preview
@Composable
fun MainContentPreview() {
    MaterialTheme {
        MainContent()
    }
}