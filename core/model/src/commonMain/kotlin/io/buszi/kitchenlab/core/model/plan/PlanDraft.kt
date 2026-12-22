package io.buszi.kitchenlab.core.model.plan

import io.buszi.kitchenlab.core.model.ingredient.IngredientItem
import io.buszi.kitchenlab.core.model.topping.ToppingSet

/** A plan that has not been saved yet. See [SavedPlan] for the fields. */
data class PlanDraft(
    val plannerId: String,
    val title: String,
    val configJson: String,
    val toppings: List<ToppingSet>,
    val ingredients: List<IngredientItem>,
)
