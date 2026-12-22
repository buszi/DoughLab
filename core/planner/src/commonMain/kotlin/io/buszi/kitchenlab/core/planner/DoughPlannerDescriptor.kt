package io.buszi.kitchenlab.core.planner

import io.buszi.kitchenlab.core.math.dough.DoughPlanner
import io.buszi.kitchenlab.core.planner.text.loadDoughText
import io.buszi.kitchenlab.core.planner.text.loadPlanDescription
import io.buszi.kitchenlab.core.planner.text.loadShortStepTitle
import org.jetbrains.compose.resources.StringResource

/**
 * The texts all dough planners share.
 *
 * @param toppingNames names of the planner's own ingredients and topping sets by their keys.
 */
abstract class DoughPlannerDescriptor(private val toppingNames: Map<String, StringResource>) : DoughPlanner {
    override suspend fun stepTitle(titleKey: String) = loadDoughText(titleKey)

    override suspend fun stepShortTitle(titleKey: String) = loadShortStepTitle(titleKey)

    override suspend fun ingredientName(nameKey: String) = loadDoughText(nameKey, toppingNames)

    override suspend fun describePlan(configJson: String) = readConfig(configJson)?.let { loadPlanDescription(it) }
}
