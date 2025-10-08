package org.fieldontrack.text.suggest.engine

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext

class SuggestionEngineImpl(
    private val providers: List<Provider>,
    private val ranker: Ranker = DefaultRanker(),
) : SuggestionEngine {
    override fun suggestions(query: Query): Flow<List<Suggestion>> = flow {
        // Run provider work on Default dispatcher to be cooperative with UI.
        val items = withContext(Dispatchers.Default) {
            providers.flatMap { it.suggest(query) }
        }
        val ranked = ranker.rank(query, items)
        emit(ranked.take(query.max))
    }
}
