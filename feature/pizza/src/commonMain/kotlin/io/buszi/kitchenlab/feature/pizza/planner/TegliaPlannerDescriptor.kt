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
import io.buszi.kitchenlab.feature.pizza.resources.ic_teglia
import io.buszi.kitchenlab.feature.pizza.resources.planner_teglia_subtitle
import io.buszi.kitchenlab.feature.pizza.resources.planner_teglia_tags
import io.buszi.kitchenlab.feature.pizza.resources.planner_teglia_title
import org.koin.core.annotation.Single

@Single(binds = [PlannerDescriptor::class])
internal class TegliaPlannerDescriptor : DoughPlannerDescriptor(pizzaToppingNames, pizzaToppingIcons) {
    override val id = PizzaStyle.TEGLIA.plannerId
    override val category = PlannerCategory.PIZZA
    override val titleRes = Res.string.planner_teglia_title
    override val subtitleRes = Res.string.planner_teglia_subtitle
    override val iconRes = Res.drawable.ic_teglia
    override val searchTagsRes = listOf(Res.string.planner_teglia_tags)
    override val route = PizzaCalculatorRoute(id)

    override fun planRoute(planId: String, showTimeline: Boolean) = PizzaPlanRoute(planId, showTimeline)

    override fun readConfig(configJson: String) = PizzaConfig.fromJson(configJson)
}
