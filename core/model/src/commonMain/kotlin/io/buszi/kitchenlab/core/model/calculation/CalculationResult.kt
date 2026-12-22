package io.buszi.kitchenlab.core.model.calculation

import io.buszi.kitchenlab.core.model.ingredient.IngredientItem
import kotlinx.serialization.Serializable

@Serializable
data class CalculationResult(
    val plannerId: String,
    val totalDoughWeightGrams: Double,
    val effectiveHydrationPercent: Double,
    val ingredients: List<IngredientItem>,
    val steps: List<PrepStep>,
)
