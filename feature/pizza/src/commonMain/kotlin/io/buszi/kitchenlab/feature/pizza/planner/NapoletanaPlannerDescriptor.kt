package io.buszi.kitchenlab.feature.pizza.planner

import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.model.planner.PlannerDescriptor
import io.buszi.kitchenlab.core.pizza.config.PizzaConfig
import io.buszi.kitchenlab.core.pizza.config.PizzaStyle
import io.buszi.kitchenlab.core.planner.DoughPlannerDescriptor
import io.buszi.kitchenlab.feature.pizza.PizzaCalculatorRoute
import io.buszi.kitchenlab.feature.pizza.PizzaPlanRoute
import io.buszi.kitchenlab.feature.pizza.pizzaToppingIcons
import io.buszi.kitchenlab.feature.pizza.pizzaToppingNames
import io.buszi.kitchenlab.feature.pizza.resources.Res
import io.buszi.kitchenlab.feature.pizza.resources.ic_napoletana
import io.buszi.kitchenlab.feature.pizza.resources.planner_napoletana_subtitle
import io.buszi.kitchenlab.feature.pizza.resources.planner_napoletana_tags
import io.buszi.kitchenlab.feature.pizza.resources.planner_napoletana_title
import org.koin.core.annotation.Single

@Single(binds = [PlannerDescriptor::class])
internal class NapoletanaPlannerDescriptor : DoughPlannerDescriptor(pizzaToppingNames, pizzaToppingIcons) {
    override val id = PizzaStyle.NAPOLETANA.plannerId
    override val category = PlannerCategory.PIZZA
    override val titleRes = Res.string.planner_napoletana_title
    override val subtitleRes = Res.string.planner_napoletana_subtitle
    override val iconRes = Res.drawable.ic_napoletana
    override val searchTagsRes = listOf(Res.string.planner_napoletana_tags)
    override val route = PizzaCalculatorRoute(id)

    override fun planRoute(planId: String, showTimeline: Boolean) = PizzaPlanRoute(planId, showTimeline)

    override fun readConfig(configJson: String) = PizzaConfig.fromJson(configJson)
}
