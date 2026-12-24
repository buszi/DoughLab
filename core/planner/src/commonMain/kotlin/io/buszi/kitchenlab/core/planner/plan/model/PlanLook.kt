package io.buszi.kitchenlab.core.planner.plan.model

import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_basket
import org.jetbrains.compose.resources.DrawableResource

/**
 * How the plan's planner looks.
 *
 * @property category decides the colours.
 * @property icon the planner's own, or null if it is no longer in the app.
 * @property icons those of steps and ingredients by their keys.
 */
data class PlanLook(
    val category: PlannerCategory = PlannerCategory.OTHER,
    val icon: DrawableResource? = null,
    val icons: Map<String, DrawableResource> = emptyMap(),
) {
    fun iconOf(key: String): DrawableResource = icons[key] ?: Res.drawable.ic_basket
}
