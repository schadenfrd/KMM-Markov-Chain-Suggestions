package org.fieldontrack.text.suggest.engine

class HistoryProvider(private val repo: PhraseStats) : Provider {

    override fun suggest(q: Query): List<Suggestion> {
        // Only show suggestions at the start of a line (or beginning of input)
        if (!q.isStartOfLine()) return emptyList()

        val key = q.suggestionKey ?: q.fieldId
        val tail = q.tailWord()

        val base = repo.topRecent(key, limit = q.max)
        val scored = base.mapIndexed { i, t ->
            val starts = tail.isEmpty() || t.startsWith(tail, ignoreCase = true)
            val contains = !starts && tail.isNotEmpty() && t.contains(tail, ignoreCase = true)
            val bias = when {
                starts -> 1.3 // favor start-of-phrase matches
                contains -> 1.05 // allow contains-anywhere but weaker
                else -> 1.0
            }
            val score = (1.0 - i * 0.02) * bias
            Suggestion(t, Suggestion.Kind.History, score)
        }
        return scored.sortedByDescending { it.score }.take(q.max)
    }
}

//class ChecklistProvider(private val data: ChecklistRepository) : Provider {
//    override fun suggest(q: Query): List<Suggestion> =
//        data.items(q.checklistId, q.fieldId, q.locale)
//            .asSequence()
//            .filter { it.startsWith(q.tailWord(), ignoreCase = true) }
//            .map { Suggestion(it, Suggestion.Kind.Checklist, score = 1.0) }
//            .toList()
//}