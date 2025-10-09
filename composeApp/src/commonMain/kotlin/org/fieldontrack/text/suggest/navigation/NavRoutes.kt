package org.fieldontrack.text.suggest.navigation

sealed class Route {
    data object Form : Route()

    data class EditField(
        val fieldId: String,
        val title: String,
        val suggestionKey: String?,
        val initialText: String,
        val onCommitted: (String) -> Unit,
    ) : Route()
}
