package io.buszi.kitchenlab.core.ai.usecase

import io.buszi.kitchenlab.core.ai.model.PlanDetails
import io.buszi.kitchenlab.core.ai.model.PlanStep
import io.buszi.kitchenlab.core.ai.model.PlanToppings
import io.buszi.kitchenlab.core.ai.model.rounded
import io.buszi.kitchenlab.core.ai.model.toCalculation
import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.math.dough.DoughPlanner
import io.buszi.kitchenlab.core.model.planner.PlannerRegistry
import org.koin.core.annotation.Factory

/** Tells how a saved plan's dough is made, how long each step takes and, while it is being baked, when it starts. */
@Factory
class GetSavedPlanUseCase(planRepository: PlanRepository, private val registry: PlannerRegistry) {
    private val reader = PlanChecklistReader(planRepository, registry)

    /**
     * @param planTitleOrId part of the title is enough. Among plans with the same title, the last changed one is used.
     * @throws NoSuchElementException if no plan matches, or the plan can't be read.
     * @throws IllegalArgumentException if it is empty or fits plans with different titles.
     */
    suspend operator fun invoke(planTitleOrId: String): PlanDetails {
        val plan = reader.find(planTitleOrId)
        val planner = registry.planners.find { it.id == plan.plannerId } as? DoughPlanner
        val config = planner?.readConfig(plan.configJson) ?: throw NoSuchElementException("\"${plan.title}\" can't be read")
        val bakeAt = plan.targetBakeAt
        // Without a bake time only the lengths of the steps are used, and those are always the same.
        val timeline = config.timeline(bakeAt ?: plan.createdAt)
        return PlanDetails(
            planId = plan.id,
            title = plan.title,
            summary = planner.describePlan(plan.configJson).orEmpty(),
            startAt = timeline.startAt.takeIf { bakeAt != null },
            bakeAt = bakeAt,
            dough = config.toCalculation(),
            toppings = config.toppingsFrom(plan.toppings).zip(config.toppingScales) { set, scale ->
                PlanToppings(
                    name = planner.ingredientName(set.nameKey),
                    toppings = set.scaled(scale).toppings.associate { planner.ingredientName(it.nameKey) to it.grams.rounded() },
                )
            },
            steps = timeline.steps.map { step ->
                PlanStep(
                    title = planner.stepTitle(step.titleKey),
                    startAt = timeline.startOf(step).takeIf { bakeAt != null },
                    durationMinutes = step.durationMinutes,
                    temperatureCelsius = step.temperatureCelsius,
                )
            },
        )
    }
}
