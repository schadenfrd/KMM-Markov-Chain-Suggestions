package org.fieldontrack.text.suggest.engine

import kotlinx.coroutines.flow.Flow

/** Core API as specified in the spec (lines 55–77). */
interface SuggestionEngine {
    fun suggestions(query: Query): Flow<List<Suggestion>>
}

data class Query(
    val textBeforeCursor: String,
    val textAfterCursor: String = "",
    val fieldId: String,
    val checklistId: String? = null,
    val locale: String = "en",
    val max: Int = 5,
    // Optional grouping key for history lists; if null, providers may fallback to fieldId.
    val suggestionKey: String? = null,
    // An optional query identifier sourced from the field definition for analytics/routing.
    val queryId: String? = null,
)

data class Suggestion(
    val text: String,
    val kind: Kind,
    val score: Double,
    val applyMode: ApplyMode = ApplyMode.ReplaceTail,
) {
    enum class Kind { Checklist, History, NGram, Spell }
    enum class ApplyMode { Insert, ReplaceTail }
}

/** Provider & ranker contracts */
interface Provider { fun suggest(q: Query): List<Suggestion> }
interface Ranker { fun rank(q: Query, items: List<Suggestion>): List<Suggestion> }

// Utility helpers (lines 273–282)
fun Query.tailWord(): String =
    textBeforeCursor.takeLastWhile { it.isLetterOrDigit() || it == '\'' }

fun Query.prevTokens(n: Int): List<String> =
    textBeforeCursor
        .split(" ", "\n", "\t", limit = 0)
        .filter { it.isNotBlank() }
        .takeLast(n)

/** True if the cursor is at the start of a line (no token before it or previous char is newline). */
fun Query.isStartOfLine(): Boolean {
    if (textBeforeCursor.isEmpty()) return true
    val last = textBeforeCursor.last()
    // No non-whitespace token before cursor or directly after a newline
    if (last == '\n') return true
    val tokenBefore = textBeforeCursor.takeLastWhile { !it.isWhitespace() }
    return tokenBefore.isEmpty()
}
