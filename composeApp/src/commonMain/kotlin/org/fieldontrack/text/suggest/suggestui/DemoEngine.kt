package org.fieldontrack.text.suggest.suggestui

import org.fieldontrack.text.suggest.engine.*

object DemoEngineProvider {
    private val recent = InMemoryRecentPhrases()

    val committer: HistoryCommitter = object : HistoryCommitter {
        override fun commit(key: String, phrase: String) {
            recent.recordRecent(key, phrase, max = 10)
        }
    }

    val admin: HistoryAdmin = object : HistoryAdmin {
        override fun pin(key: String, phrase: String) = recent.pin(key, phrase)
        override fun unpin(key: String, phrase: String) = recent.unpin(key, phrase)
        override fun isPinned(key: String, phrase: String): Boolean = recent.isPinned(key, phrase)
        override fun delete(key: String, phrase: String) = recent.delete(key, phrase)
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