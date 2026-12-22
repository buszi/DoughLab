package io.buszi.kitchenlab.core.model.ingredient

import kotlinx.serialization.Serializable

/** @property nameKey localization key, or the name typed by the user for custom ingredients. */
@Serializable
data class IngredientItem(
    val id: String,
    val nameKey: String,
    val customLabel: String? = null,
    val amountGrams: Double,
    val bakersPercentage: Double? = null,
    val role: IngredientRole,
    val isChecked: Boolean = false,
)
