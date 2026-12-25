package io.buszi.kitchenlab.core.database.sync.document

import kotlinx.serialization.Serializable

/** What a photo belongs to. Its file goes separately. Saved on the server: never rename a field, and give new ones a default. */
@Serializable
data class PhotoDocument(
    val bakeId: String? = null,
    val plannedRecipeId: String? = null,
    val sortOrder: Int,
    val isMain: Boolean = false,
    val isPicture: Boolean = false,
)
