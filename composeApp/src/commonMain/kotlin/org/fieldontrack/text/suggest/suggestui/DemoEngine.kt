package org.fieldontrack.text.suggest.suggestui

import org.fieldontrack.text.suggest.engine.ChecklistProvider
import org.fieldontrack.text.suggest.engine.InMemoryChecklistRepository
import org.fieldontrack.text.suggest.engine.InMemoryPhraseStats
import org.fieldontrack.text.suggest.engine.HistoryProvider
import org.fieldontrack.text.suggest.engine.SuggestionEngine
import org.fieldontrack.text.suggest.engine.SuggestionEngineImpl

object DemoEngineProvider {
    private val checklistRepo = InMemoryChecklistRepository().apply {
        put(checklistId = "default", fieldId = "resolution", locale = "*",
            items = listOf(
                "Fixed",
                "Fixed issue",
                "Rebooted server",
                "Restarted app",
                "Cleared cache",
                "Updated firmware",
                "Reconfigured settings"
            )
        )
    }
    private val phraseStats = InMemoryPhraseStats().apply {
        record(fieldId = "resolution", phrase = "Rebooted server", userId = null)
        record(fieldId = "resolution", phrase = "Rebooted server", userId = null)
        record(fieldId = "resolution", phrase = "Cleared cache", userId = null)
    }

    private val engine: SuggestionEngine by lazy {
        SuggestionEngineImpl(
            providers = listOf(
                ChecklistProvider(checklistRepo),
                HistoryProvider(phraseStats),
            )
        )
    }

    fun demoEngine(): SuggestionEngine = engine
}