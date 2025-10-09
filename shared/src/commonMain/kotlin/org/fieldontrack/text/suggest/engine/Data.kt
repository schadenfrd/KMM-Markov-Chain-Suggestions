package org.fieldontrack.text.suggest.engine

/** Minimal data interfaces and in-memory stores. */
interface ChecklistRepository {
    fun items(checklistId: String?, fieldId: String, locale: String): List<String>
}

/** MRU history store for full phrases, capped per key. */
interface PhraseStats {
    /** Most-recent-first list for this key. */
    fun topRecent(key: String, limit: Int = 10): List<String>

    /** Record a phrase: move to front, de-dupe, cap at [max]. */
    fun recordRecent(key: String, phrase: String, max: Int = 10)
}

/** In-memory MRU implementation with O(n) operations; n<=10 so trivial cost. */
class InMemoryRecentPhrases : PhraseStats {
    private val lists = mutableMapOf<String, ArrayDeque<String>>()

    override fun topRecent(key: String, limit: Int): List<String> =
        lists[key]?.take(limit) ?: emptyList()

    override fun recordRecent(key: String, phrase: String, max: Int) {
        val dq = lists.getOrPut(key) { ArrayDeque() }
        // Case-sensitive de-dupe to preserve literal variants; switch to ignoreCase if desired.
        dq.removeAll { it == phrase }
        dq.addFirst(phrase)
        while (dq.size > max) dq.removeLast()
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
//        data.getOrPut(Key(checklistId, fieldId, locale)) { mutableListOf() }.apply {
//            clear(); addAll(items)
//        }
//    }
//}