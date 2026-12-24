package io.buszi.kitchenlab.feature.focaccia.planner

import io.buszi.kitchenlab.core.focaccia.FocacciaConfig
import io.buszi.kitchenlab.core.focaccia.FocacciaIngredientKeys
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.model.planner.PlannerDescriptor
import io.buszi.kitchenlab.core.planner.DoughPlannerDescriptor
import io.buszi.kitchenlab.core.ui.resources.ic_herb
import io.buszi.kitchenlab.core.ui.resources.ic_salt
import io.buszi.kitchenlab.feature.focaccia.FocacciaCalculatorRoute
import io.buszi.kitchenlab.feature.focaccia.FocacciaPlanRoute
import io.buszi.kitchenlab.feature.focaccia.resources.Res
import io.buszi.kitchenlab.feature.focaccia.resources.ic_focaccia
import io.buszi.kitchenlab.feature.focaccia.resources.planner_focaccia_subtitle
import io.buszi.kitchenlab.feature.focaccia.resources.planner_focaccia_tags
import io.buszi.kitchenlab.feature.focaccia.resources.planner_focaccia_title
import io.buszi.kitchenlab.feature.focaccia.resources.topping_coarse_salt
import io.buszi.kitchenlab.feature.focaccia.resources.topping_rosemary
import io.buszi.kitchenlab.feature.focaccia.resources.topping_set_classic
import org.koin.core.annotation.Single
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

private val toppingNames = mapOf(
    FocacciaIngredientKeys.ROSEMARY to Res.string.topping_rosemary,
    FocacciaIngredientKeys.COARSE_SALT to Res.string.topping_coarse_salt,
    FocacciaIngredientKeys.CLASSIC to Res.string.topping_set_classic,
)

private val toppingIcons = mapOf(
    FocacciaIngredientKeys.ROSEMARY to CoreRes.drawable.ic_herb,
    FocacciaIngredientKeys.COARSE_SALT to CoreRes.drawable.ic_salt,
)

@Single(binds = [PlannerDescriptor::class])
internal class FocacciaPlannerDescriptor : DoughPlannerDescriptor(toppingNames, toppingIcons) {
    override val id = FocacciaConfig.PLANNER_ID
    override val category = PlannerCategory.FOCACCIA
    override val titleRes = Res.string.planner_focaccia_title
    override val subtitleRes = Res.string.planner_focaccia_subtitle
    override val iconRes = Res.drawable.ic_focaccia
    override val searchTagsRes = listOf(Res.string.planner_focaccia_tags)
    override val route = FocacciaCalculatorRoute

    override fun planRoute(planId: String, showTimeline: Boolean) = FocacciaPlanRoute(planId, showTimeline)

    override fun readConfig(configJson: String) = FocacciaConfig.fromJson(configJson)
}
