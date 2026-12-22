package io.buszi.doughlab.core.model.calculation

import io.buszi.doughlab.core.model.ingredient.IngredientItem
import kotlinx.serialization.Serializable

@Serializable
data class CalculationResult(
    val plannerId: String,
    val totalDoughWeightGrams: Double,
    val effectiveHydrationPercent: Double,
    val ingredients: List<IngredientItem>,
    val steps: List<PrepStep>,
)
