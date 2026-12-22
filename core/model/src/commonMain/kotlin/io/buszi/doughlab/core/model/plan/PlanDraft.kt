package io.buszi.doughlab.core.model.plan

import io.buszi.doughlab.core.model.ingredient.IngredientItem
import kotlin.time.Instant

/** A plan that has not been saved yet. See [SavedPlan] for the fields. */
data class PlanDraft(
    val plannerId: String,
    val title: String,
    val targetBakeAt: Instant?,
    val configJson: String,
    val ingredients: List<IngredientItem>,
)
