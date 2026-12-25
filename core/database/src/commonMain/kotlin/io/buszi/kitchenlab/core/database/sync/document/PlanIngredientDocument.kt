package io.buszi.kitchenlab.core.database.sync.document

import kotlinx.serialization.Serializable

/** Part of a [PlanDocument]. */
@Serializable
data class PlanIngredientDocument(
    val id: String,
    val name: String,
    val customLabel: String? = null,
    val amountGrams: Double,
    val bakersPercentage: Double? = null,
    val role: String,
    val isChecked: Boolean = false,
    val sortOrder: Int,
)
