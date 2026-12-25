package io.buszi.kitchenlab.core.database.sync.document

import kotlinx.serialization.Serializable

/** A planned recipe with its ticks. Saved on the server: never rename a field, and give new ones a default. */
@Serializable
data class PlannedRecipeDocument(
    val recipeId: String,
    val title: String,
    val contentJson: String,
    val sizeJson: String,
    val plannedForEpochMillis: Long,
    val createdAtEpochMillis: Long,
    val finishedAtEpochMillis: Long? = null,
    val rating: Int? = null,
    val note: String = "",
    val cookingStep: Int = 0,
    val checkedIngredientIds: List<String> = emptyList(),
)
