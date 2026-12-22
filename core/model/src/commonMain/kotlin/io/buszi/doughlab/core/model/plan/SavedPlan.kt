package io.buszi.doughlab.core.model.plan

import io.buszi.doughlab.core.model.ingredient.IngredientItem
import kotlin.time.Instant

/** @property configJson the planner's own inputs, serialized by the planner that created the plan. */
data class SavedPlan(
    val id: String,
    val plannerId: String,
    val title: String,
    val targetBakeAt: Instant?,
    val configJson: String,
    val ingredients: List<IngredientItem>,
    val createdAt: Instant,
    val updatedAt: Instant,
)
