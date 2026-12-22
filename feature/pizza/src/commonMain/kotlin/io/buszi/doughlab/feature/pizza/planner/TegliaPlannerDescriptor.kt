package io.buszi.doughlab.feature.pizza.planner

import io.buszi.doughlab.core.model.planner.PlannerCategory
import io.buszi.doughlab.core.model.planner.PlannerDescriptor
import io.buszi.doughlab.core.pizza.config.PizzaConfig
import io.buszi.doughlab.core.pizza.config.PizzaStyle
import io.buszi.doughlab.core.planner.DoughPlannerDescriptor
import io.buszi.doughlab.feature.pizza.PizzaCalculatorRoute
import io.buszi.doughlab.feature.pizza.PizzaPlanRoute
import io.buszi.doughlab.feature.pizza.pizzaToppingNames
import io.buszi.doughlab.feature.pizza.resources.Res
import io.buszi.doughlab.feature.pizza.resources.ic_teglia
import io.buszi.doughlab.feature.pizza.resources.planner_teglia_subtitle
import io.buszi.doughlab.feature.pizza.resources.planner_teglia_tags
import io.buszi.doughlab.feature.pizza.resources.planner_teglia_title
import org.koin.core.annotation.Single

@Single(binds = [PlannerDescriptor::class])
internal class TegliaPlannerDescriptor : DoughPlannerDescriptor(pizzaToppingNames) {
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
