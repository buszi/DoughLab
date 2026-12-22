package io.buszi.doughlab.feature.pizza.planner

import io.buszi.doughlab.core.model.planner.PlannerCategory
import io.buszi.doughlab.core.model.planner.PlannerDescriptor
import io.buszi.doughlab.core.pizza.config.PizzaStyle
import io.buszi.doughlab.feature.pizza.PizzaCalculatorRoute
import io.buszi.doughlab.feature.pizza.PizzaPlanRoute
import io.buszi.doughlab.feature.pizza.loadPizzaText
import io.buszi.doughlab.feature.pizza.loadShortStepTitle
import io.buszi.doughlab.feature.pizza.resources.Res
import io.buszi.doughlab.feature.pizza.resources.ic_napoletana
import io.buszi.doughlab.feature.pizza.resources.planner_napoletana_subtitle
import io.buszi.doughlab.feature.pizza.resources.planner_napoletana_tags
import io.buszi.doughlab.feature.pizza.resources.planner_napoletana_title
import org.koin.core.annotation.Single

@Single(binds = [PlannerDescriptor::class])
internal class NapoletanaPlannerDescriptor : PlannerDescriptor {
    override val id = PizzaStyle.NAPOLETANA.plannerId
    override val category = PlannerCategory.PIZZA
    override val titleRes = Res.string.planner_napoletana_title
    override val subtitleRes = Res.string.planner_napoletana_subtitle
    override val iconRes = Res.drawable.ic_napoletana
    override val searchTagsRes = listOf(Res.string.planner_napoletana_tags)
    override val route = PizzaCalculatorRoute(id)

    override fun planRoute(planId: String, showTimeline: Boolean) = PizzaPlanRoute(planId, showTimeline)

    override suspend fun stepTitle(titleKey: String) = loadPizzaText(titleKey)

    override suspend fun stepShortTitle(titleKey: String) = loadShortStepTitle(titleKey)

    override suspend fun ingredientName(nameKey: String) = loadPizzaText(nameKey)

    override suspend fun describePlan(configJson: String) = describePizzaPlan(configJson)
}
