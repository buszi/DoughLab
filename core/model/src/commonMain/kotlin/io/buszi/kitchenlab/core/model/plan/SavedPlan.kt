package io.buszi.kitchenlab.core.model.plan

import io.buszi.kitchenlab.core.model.ingredient.IngredientItem
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.model.result.cookedAt
import io.buszi.kitchenlab.core.model.topping.ToppingSet
import kotlin.time.Instant

/**
 * A plan kept for later, or one bake of it. A bake is a separate copy, so nothing done to it changes the plan.
 *
 * @property targetBakeAt when to bake, or null if this is a saved plan and not a bake.
 * @property configJson the planner's own inputs, serialized by the planner that created the plan.
 * @property toppings what goes on each pizza or pan, before scaling to its size. Plans saved before toppings
 * could be chosen have none.
 * @property ingredients the shopping list. The dough isn't in it.
 * @property sourcePlanId the plan a bake was copied from, which may have been changed or deleted since. Null for a saved
 * plan, and for bakes started before the app kept it.
 * @property finishedAt when a bake was finished and archived, or null.
 * @property result how a bake turned out.
 */
data class SavedPlan(
    val id: String,
    val plannerId: String,
    val title: String,
    val targetBakeAt: Instant?,
    val configJson: String,
    val toppings: List<ToppingSet>,
    val ingredients: List<IngredientItem>,
    val createdAt: Instant,
    val updatedAt: Instant,
    val sourcePlanId: String? = null,
    val finishedAt: Instant? = null,
    val result: CookingResult = CookingResult(),
) {
    /** The date of a finished bake, or null for anything else. */
    val bakedAt: Instant? get() = finishedAt?.let { cookedAt(targetBakeAt ?: it, it) }
}
