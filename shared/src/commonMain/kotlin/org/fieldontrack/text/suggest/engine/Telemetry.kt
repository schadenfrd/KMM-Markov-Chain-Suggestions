package org.fieldontrack.text.suggest.engine

interface Telemetry {
    fun impression(fieldId: String, suggestion: Suggestion) {}
    fun selection(fieldId: String, suggestion: Suggestion) {}
    fun keystrokesSaved(fieldId: String, saved: Int) {}
}

object NoopTelemetry : Telemetry