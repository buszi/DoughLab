package io.buszi.doughlab.feature.pizza.plan

import io.buszi.doughlab.core.model.ingredient.IngredientRole
import io.buszi.doughlab.core.ui.component.PrepTimelineStatus
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaConfig
import io.buszi.doughlab.feature.pizza.plan.model.PlanDetailUiState
import io.buszi.doughlab.feature.pizza.plan.model.PlanTimer
import io.buszi.doughlab.feature.pizza.plan.model.TimelineStepUi
import kotlin.time.Instant

/** Sample plan for previews: flour is checked and the second step is running. */
internal fun previewPlan(config: PizzaConfig): PlanDetailUiState.Ready {
    val timeline = config.timeline(bakeAt = Instant.parse("2026-12-26T18:00:00Z"))
    val (toppings, dough) = config.ingredients()
        .map { it.copy(isChecked = it.role == IngredientRole.FLOUR) }
        .partition { it.bakersPercentage == null }
    return PlanDetailUiState.Ready(
        title = "Friday Napoletana",
        config = config,
        dough = dough,
        toppings = toppings,
        timer = PlanTimer.READY,
        steps = timeline.steps.mapIndexed { index, step ->
            TimelineStepUi(
                titleKey = step.titleKey,
                startAt = timeline.startOf(step),
                durationMinutes = step.durationMinutes,
                temperatureCelsius = step.temperatureCelsius,
                status = when (index) {
                    0 -> PrepTimelineStatus.COMPLETED
                    1 -> PrepTimelineStatus.ACTIVE
                    else -> PrepTimelineStatus.UPCOMING
                },
            )
        },
    )
}
