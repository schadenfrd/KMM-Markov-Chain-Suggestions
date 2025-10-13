package org.fieldontrack.text.suggest.navigation

import org.fieldontrack.text.suggest.engine.FieldDefinition

sealed class Route {
    data object Form : Route()

    data class EditField(
        val fieldId: String,
        val title: String,
        val definition: FieldDefinition,
        val initialText: String,
        val onCommitted: (String) -> Unit,
    ) : Route()
}
