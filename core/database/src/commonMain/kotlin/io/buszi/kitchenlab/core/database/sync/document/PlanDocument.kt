package io.buszi.kitchenlab.core.database.sync.document

import kotlinx.serialization.Serializable

/** A saved plan or a bake with its shopping list. Saved on the server: never rename a field, and give new ones a default. */
@Serializable
data class PlanDocument(
    val plannerId: String,
    val title: String,
    val targetBakeEpochMillis: Long? = null,
    val configJson: String,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    val toppingsJson: String,
    val sourcePlanId: String? = null,
    val finishedAtEpochMillis: Long? = null,
    val rating: Int? = null,
    val note: String = "",
    val ingredients: List<PlanIngredientDocument> = emptyList(),
)
