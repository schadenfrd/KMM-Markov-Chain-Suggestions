package org.fieldontrack.text.suggest.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.fieldontrack.text.suggest.engine.FieldDefinition
import org.fieldontrack.text.suggest.engine.InMemoryDefinitionRepo
import org.fieldontrack.text.suggest.screens.EditFieldScreen
import org.fieldontrack.text.suggest.screens.PlainFieldsScreen
import org.fieldontrack.text.suggest.suggestui.DemoEngineProvider
import org.fieldontrack.text.suggest.suggestui.DemoTelemetry

@Composable
fun AppNavHost() {
    // Shared suggestion engine and committer
    val engine = remember { DemoEngineProvider.demoEngine() }
    val committer = remember { DemoEngineProvider.committer }
    val admin = remember { DemoEngineProvider.admin }

    // Demo field definitions (two share def-A)
    val defs = remember {
        InMemoryDefinitionRepo(
            mapOf(
                "field1" to FieldDefinition("field1", suggestionKey = "def-A", maxItems = 10, queryId = "q_defA"),
                "field2" to FieldDefinition("field2", suggestionKey = "def-A", maxItems = 10, queryId = "q_defA"),
                "field3" to FieldDefinition("field3", suggestionKey = "def-B", maxItems = 10, queryId = "q_defB"),
                "field4" to FieldDefinition("field4", suggestionKey = "custom-X", maxItems = 10, queryId = "q_customX"),
            )
        )
    }

    // Form state for the 4 fields (lives at the NavHost level)
    var f1 by remember { mutableStateOf("") }
    var f2 by remember { mutableStateOf("") }
    var f3 by remember { mutableStateOf("") }
    var f4 by remember { mutableStateOf("") }

    val nav = remember { Navigator(Route.Form) }

    when (val route = nav.current) {
        is Route.Form -> PlainFieldsScreen(
            values = listOf(f1, f2, f3, f4),
            onFieldClick = { index ->
                when (index) {
                    0 -> nav.push(
                        Route.EditField(
                            fieldId = "field1",
                            title = "Field 1 (def-A)",
                            definition = defs.forField("field1"),
                            initialText = f1,
                            onCommitted = { v -> f1 = v }
                        )
                    )

                    1 -> nav.push(
                        Route.EditField(
                            fieldId = "field2",
                            title = "Field 2 (def-A)",
                            definition = defs.forField("field2"),
                            initialText = f2,
                            onCommitted = { v -> f2 = v }
                        )
                    )

                    2 -> nav.push(
                        Route.EditField(
                            fieldId = "field3",
                            title = "Field 3 (def-B)",
                            definition = defs.forField("field3"),
                            initialText = f3,
                            onCommitted = { v -> f3 = v }
                        )
                    )

                    3 -> nav.push(
                        Route.EditField(
                            fieldId = "field4",
                            title = "Field 4 (custom-X)",
                            definition = defs.forField("field4"),
                            initialText = f4,
                            onCommitted = { v -> f4 = v }
                        )
                    )
                }
            }
        )

        is Route.EditField -> EditFieldScreen(
            title = route.title,
            fieldId = route.fieldId,
            definition = route.definition,
            initialText = route.initialText,
            engine = engine,
            telemetry = DemoTelemetry,
            committer = committer,
            admin = admin,
            onCommitAndClose = { finalText ->
                route.onCommitted(finalText)
                nav.pop()
            },
            onBack = { nav.pop() }
        )
    }
}
