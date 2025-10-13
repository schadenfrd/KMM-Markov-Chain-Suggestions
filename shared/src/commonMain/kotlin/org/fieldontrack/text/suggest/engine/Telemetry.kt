package org.fieldontrack.text.suggest.engine

interface Telemetry {
    fun impression(fieldId: String, suggestion: Suggestion) {}
    fun selection(fieldId: String, suggestion: Suggestion) {}
    fun keystrokesSaved(fieldId: String, saved: Int) {}
}

object NoopTelemetry : Telemetry

/** Commit hook for saving full phrases to MRU history on OK. */
interface HistoryCommitter {
    fun commit(key: String, phrase: String)
}

object NoopHistoryCommitter : HistoryCommitter {
    override fun commit(key: String, phrase: String) { /* no-op */ }
}

/** Admin operations for history suggestions (pin/unpin/delete). */
interface HistoryAdmin {
    fun pin(key: String, phrase: String)
    fun unpin(key: String, phrase: String)
    fun isPinned(key: String, phrase: String): Boolean
    fun delete(key: String, phrase: String)
}