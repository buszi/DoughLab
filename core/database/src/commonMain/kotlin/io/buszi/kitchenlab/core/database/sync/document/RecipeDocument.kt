package io.buszi.kitchenlab.core.database.sync.document

import kotlinx.serialization.Serializable

/**
 * Saved on the server: never rename a field, and give new ones a default.
 *
 * @property tagIds of built-in and own tags.
 */
@Serializable
data class RecipeDocument(
    val title: String,
    val contentJson: String,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    val tagIds: List<String> = emptyList(),
)
