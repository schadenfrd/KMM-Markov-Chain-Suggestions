package org.fieldontrack.text.suggest.suggestui

import org.fieldontrack.text.suggest.engine.HistoryProvider
import org.fieldontrack.text.suggest.engine.InMemoryRecentPhrases
import org.fieldontrack.text.suggest.engine.SuggestionEngine
import org.fieldontrack.text.suggest.engine.SuggestionEngineImpl
import org.fieldontrack.text.suggest.engine.HistoryCommitter

object DemoEngineProvider {
    private val recent = InMemoryRecentPhrases()

    val committer: HistoryCommitter = object : HistoryCommitter {
        override fun commit(key: String, phrase: String) {
            recent.recordRecent(key, phrase, max = 10)
        }
    }

    private val engine: SuggestionEngine by lazy {
        SuggestionEngineImpl(
            providers = listOf(
                HistoryProvider(recent), // history-only suggestions for this phase
            )
        )
    }

    fun demoEngine(): SuggestionEngine = engine
}