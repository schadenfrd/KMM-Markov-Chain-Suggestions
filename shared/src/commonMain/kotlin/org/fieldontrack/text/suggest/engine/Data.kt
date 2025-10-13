package org.fieldontrack.text.suggest.engine

///** Minimal data interfaces and in-memory stores. */
//interface ChecklistRepository {
//    fun items(checklistId: String?, fieldId: String, locale: String): List<String>
//}

/** MRU history store for full phrases, capped per key, with pin/delete. */
interface PhraseStats {
    /** Most-recent-first list for this key, with pinned items always first. */
    fun topRecent(key: String, limit: Int = 10): List<String>

    /** Record a phrase: move to front (pinned stays pinned), de-dupe, cap total at [max]. */
    fun recordRecent(key: String, phrase: String, max: Int = 10)

    /** Pin/unpin/delete APIs. */
    fun pin(key: String, phrase: String)
    fun unpin(key: String, phrase: String)
    fun isPinned(key: String, phrase: String): Boolean
    fun delete(key: String, phrase: String)
}

/** In-memory MRU implementation with pinned bucket; O(n) with n<=10. */
class InMemoryRecentPhrases : PhraseStats {
    private data class Buckets(
        val pinned: ArrayDeque<String> = ArrayDeque(),
        val recent: ArrayDeque<String> = ArrayDeque(),
    )
    private val map = mutableMapOf<String, Buckets>()

    private fun buckets(key: String) = map.getOrPut(key) { Buckets() }

    override fun topRecent(key: String, limit: Int): List<String> {
        val b = buckets(key)
        val out = ArrayList<String>(limit)
        for (p in b.pinned) { if (out.size < limit) out += p else break }
        if (out.size < limit) {
            for (r in b.recent) { if (out.size < limit) out += r else break }
        }
        return out
    }

    override fun recordRecent(key: String, phrase: String, max: Int) {
        val b = buckets(key)
        // If pinned, keep it pinned and refresh its position in pinned to front
        if (b.pinned.remove(phrase)) {
            b.pinned.addFirst(phrase)
        } else {
            b.recent.remove(phrase)
            b.recent.addFirst(phrase)
        }
        // Enforce cap across pinned+recent by trimming recent tail only
        while (b.pinned.size + b.recent.size > max && b.recent.isNotEmpty()) b.recent.removeLast()
    }

    override fun pin(key: String, phrase: String) {
        val b = buckets(key)
        if (b.pinned.contains(phrase)) return
        b.recent.remove(phrase)
        b.pinned.addFirst(phrase)
    }

    override fun unpin(key: String, phrase: String) {
        val b = buckets(key)
        if (b.pinned.remove(phrase)) b.recent.addFirst(phrase)
    }

    override fun isPinned(key: String, phrase: String): Boolean = buckets(key).pinned.contains(phrase)

    override fun delete(key: String, phrase: String) {
        val b = buckets(key)
        b.pinned.remove(phrase)
        b.recent.remove(phrase)
    }
}

//class InMemoryChecklistRepository(
//    private val data: MutableMap<Key, MutableList<String>> = mutableMapOf()
//) : ChecklistRepository {
//    data class Key(val checklistId: String?, val fieldId: String, val locale: String)
//
//    override fun items(checklistId: String?, fieldId: String, locale: String): List<String> {
//        // Prefer exact key, then fallbacks by locale and field.
//        val exact = data[Key(checklistId, fieldId, locale)]
//        if (exact != null) return exact
//        val anyLocale = data[Key(checklistId, fieldId, "*")]
//        if (anyLocale != null) return anyLocale
//        val fieldOnly = data[Key(null, fieldId, locale)] ?: data[Key(null, fieldId, "*")]
//        return fieldOnly ?: emptyList()
//    }
//
//    fun put(checklistId: String?, fieldId: String, locale: String, items: List<String>) {
//        data.getOrPut(Key(checklistId, fieldId, locale)) { mutableMapOf<String, MutableList<String>>() as MutableList<String> }
//    }
//}