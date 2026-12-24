package io.buszi.kitchenlab.core.planner

import io.buszi.kitchenlab.core.math.dough.DoughPlanner
import io.buszi.kitchenlab.core.planner.icon.doughIngredientIcons
import io.buszi.kitchenlab.core.planner.icon.doughStepIcons
import io.buszi.kitchenlab.core.planner.text.loadDoughText
import io.buszi.kitchenlab.core.planner.text.loadPlanDescription
import io.buszi.kitchenlab.core.planner.text.loadShortStepTitle
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

/**
 * The texts and icons all dough planners share.
 *
 * @param toppingNames names of the planner's own ingredients and topping sets by their keys.
 * @param toppingIcons icons of the planner's own ingredients by their keys. Those without one get a common icon.
 */
abstract class DoughPlannerDescriptor(
    private val toppingNames: Map<String, StringResource>,
    private val toppingIcons: Map<String, DrawableResource>,
) : DoughPlanner {
    override suspend fun stepTitle(titleKey: String) = loadDoughText(titleKey)

    override suspend fun stepShortTitle(titleKey: String) = loadShortStepTitle(titleKey)

    override suspend fun ingredientName(nameKey: String) = loadDoughText(nameKey, toppingNames)

    override fun stepIcon(titleKey: String) = doughStepIcons[titleKey]

    override fun ingredientIcon(nameKey: String) = doughIngredientIcons[nameKey] ?: toppingIcons[nameKey]

    override suspend fun describePlan(configJson: String) = readConfig(configJson)?.let { loadPlanDescription(it) }
}
