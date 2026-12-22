package io.buszi.doughlab.core.model.plan

import io.buszi.doughlab.core.model.ingredient.IngredientItem
import kotlin.time.Instant

/**
 * A plan kept for later, or one bake of it. A bake is a separate copy, so nothing done to it changes the plan.
 *
 * @property targetBakeAt when to bake, or null if this is a saved plan and not a bake.
 * @property configJson the planner's own inputs, serialized by the planner that created the plan.
 */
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
