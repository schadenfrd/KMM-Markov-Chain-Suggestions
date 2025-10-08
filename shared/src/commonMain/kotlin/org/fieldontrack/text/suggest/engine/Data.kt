package org.fieldontrack.text.suggest.engine

/** Minimal data interfaces and in-memory stores. */
interface ChecklistRepository {
    fun items(checklistId: String?, fieldId: String, locale: String): List<String>
}

interface PhraseStats {
    fun topPhrases(fieldId: String, locale: String, limit: Int = 20): List<String>
    fun record(fieldId: String, phrase: String, userId: String?, timestampMs: Long = 0L)
}

class InMemoryChecklistRepository(
    private val data: MutableMap<Key, MutableList<String>> = mutableMapOf()
) : ChecklistRepository {
    data class Key(val checklistId: String?, val fieldId: String, val locale: String)

    override fun items(checklistId: String?, fieldId: String, locale: String): List<String> {
        // Prefer exact key, then fallbacks by locale and field.
        val exact = data[Key(checklistId, fieldId, locale)]
        if (exact != null) return exact
        val anyLocale = data[Key(checklistId, fieldId, "*")]
        if (anyLocale != null) return anyLocale
        val fieldOnly = data[Key(null, fieldId, locale)] ?: data[Key(null, fieldId, "*")]
        return fieldOnly ?: emptyList()
    }

    fun put(checklistId: String?, fieldId: String, locale: String, items: List<String>) {
        data.getOrPut(Key(checklistId, fieldId, locale)) { mutableListOf() }.apply {
            clear(); addAll(items)
        }
    }
}

class InMemoryPhraseStats : PhraseStats {
    // key: fieldId|locale -> phrase -> count
    private val counts = mutableMapOf<String, MutableMap<String, Int>>()

    override fun topPhrases(fieldId: String, locale: String, limit: Int): List<String> =
        counts[key(fieldId, locale)]
            ?.entries
            ?.sortedByDescending { it.value }
            ?.map { it.key }
            ?.take(limit)
            ?: emptyList()

    override fun record(fieldId: String, phrase: String, userId: String?, timestampMs: Long) {
        val map = counts.getOrPut(key(fieldId, locale = "*")) { mutableMapOf() }
        map[phrase] = (map[phrase] ?: 0) + 1
    }

    private fun key(fieldId: String, locale: String) = "$fieldId|$locale"
}