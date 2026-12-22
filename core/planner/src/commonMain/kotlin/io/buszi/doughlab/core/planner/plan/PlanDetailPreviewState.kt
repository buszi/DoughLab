package io.buszi.doughlab.core.planner.plan

import io.buszi.doughlab.core.math.dough.DoughConfig
import io.buszi.doughlab.core.model.ingredient.IngredientRole
import io.buszi.doughlab.core.planner.plan.model.PlanDetailUiState
import io.buszi.doughlab.core.planner.plan.model.PlanTimer
import io.buszi.doughlab.core.planner.plan.model.TimelineStepUi
import io.buszi.doughlab.core.ui.component.PrepTimelineStatus
import kotlin.time.Instant

/** "ingredient_flour" becomes "Flour". */
private fun String.toSampleName() = substringAfter('_').replace('_', ' ').replaceFirstChar { it.uppercase() }

/** Sample plan for previews: flour is checked and the second step is running. */
internal fun previewPlan(config: DoughConfig): PlanDetailUiState.Ready {
    val timeline = config.timeline(bakeAt = Instant.parse("2026-12-26T18:00:00Z"))
    val (toppings, dough) = config.ingredients()
        .map { it.copy(isChecked = it.role == IngredientRole.FLOUR) }
        .partition { it.bakersPercentage == null }
    return PlanDetailUiState.Ready(
        title = "Friday Napoletana",
        config = config,
        dough = dough,
        names = timeline.steps.map { it.titleKey }.plus(dough.map { it.nameKey }).associateWith { it.toSampleName() },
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
