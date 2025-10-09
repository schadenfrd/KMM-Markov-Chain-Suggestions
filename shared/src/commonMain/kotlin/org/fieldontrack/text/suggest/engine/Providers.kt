package org.fieldontrack.text.suggest.engine

class HistoryProvider(private val repo: PhraseStats) : Provider {
    override fun suggest(q: Query): List<Suggestion> {
        val key = q.suggestionKey ?: q.fieldId
        val tail = q.tailWord()

        return repo.topRecent(key, limit = q.max)
            .asSequence()
            .filter { tail.isEmpty() || it.startsWith(tail, ignoreCase = true) }
            .mapIndexed { i, t -> Suggestion(t, Suggestion.Kind.History, 0.8 - i * 0.02) }
            .toList()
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