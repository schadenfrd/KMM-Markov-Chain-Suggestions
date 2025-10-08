package org.fieldontrack.text.suggest.engine

/** Apply a suggestion to the current text. Assumes cursor at end for now. */
fun applySuggestion(current: String, s: Suggestion): String = when (s.applyMode) {
    Suggestion.ApplyMode.ReplaceTail -> replaceTail(current, s.text)
    Suggestion.ApplyMode.Insert -> insertNext(current, s.text)
}

fun replaceTail(current: String, replacement: String): String {
    val tail = current.takeLastWhile { it.isLetterOrDigit() || it == '\'' }
    val head = current.dropLast(tail.length)
    return head + replacement
}

fun insertNext(current: String, word: String): String {
    val needsSpace = current.isNotEmpty() && !current.last().isWhitespace()
    val sep = if (needsSpace) " " else ""
    return current + sep + word
}
