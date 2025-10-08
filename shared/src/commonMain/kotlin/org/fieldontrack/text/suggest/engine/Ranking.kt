package org.fieldontrack.text.suggest.engine

class DefaultRanker : Ranker {
    override fun rank(q: Query, items: List<Suggestion>): List<Suggestion> {
        val seen = LinkedHashMap<String, Suggestion>()
        items.forEach { s ->
            val key = s.text.trim().lowercase()
            val mult = contextMultiplier(q, s)
            val newScore = s.score * mult
            val best = seen[key]
            if (best == null || newScore > best.score) {
                seen[key] = s.copy(score = newScore)
            }
        }
        return seen.values.sortedByDescending { it.score }
    }

    private fun contextMultiplier(q: Query, s: Suggestion): Double {
        var m = 1.0
        if (s.text.startsWith(q.tailWord(), ignoreCase = true)) m *= 1.1
        // Future: template match, recency, user personalization.
        return m
    }
}