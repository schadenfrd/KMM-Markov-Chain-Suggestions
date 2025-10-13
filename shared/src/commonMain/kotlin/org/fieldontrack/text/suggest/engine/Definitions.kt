package org.fieldontrack.text.suggest.engine

/** Per-field configuration coming from your domain definitions. */
data class FieldDefinition(
    val fieldId: String,
    val suggestionKey: String?, // if null, fallback to fieldId
    val maxItems: Int,          // how many items to show (and practical cap)
    val queryId: String? = null // optional analytics id
)

interface DefinitionRepo {
    fun forField(fieldId: String): FieldDefinition
}

class InMemoryDefinitionRepo(private val defs: Map<String, FieldDefinition>) : DefinitionRepo {
    override fun forField(fieldId: String): FieldDefinition =
        defs[fieldId] ?: FieldDefinition(fieldId, suggestionKey = fieldId, maxItems = 10, queryId = null)
}
