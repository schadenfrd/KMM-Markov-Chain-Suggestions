package org.fieldontrack.text.suggest.suggestui

import org.fieldontrack.text.suggest.engine.Suggestion
import org.fieldontrack.text.suggest.engine.Telemetry

object DemoTelemetry : Telemetry {
    override fun impression(fieldId: String, suggestion: Suggestion) {
        println("[telemetry] impression field=$fieldId kind=${suggestion.kind} text='${suggestion.text}' score=${suggestion.score}")
    }

    override fun selection(fieldId: String, suggestion: Suggestion) {
        println("[telemetry] selection field=$fieldId kind=${suggestion.kind} text='${suggestion.text}' score=${suggestion.score}")
    }

    override fun keystrokesSaved(fieldId: String, saved: Int) {
        println("[telemetry] keystrokesSaved field=$fieldId saved=$saved")
    }
}