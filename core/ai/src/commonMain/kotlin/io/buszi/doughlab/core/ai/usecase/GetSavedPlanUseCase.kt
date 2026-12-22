package io.buszi.doughlab.core.ai.usecase

import io.buszi.doughlab.core.ai.model.PlanDetails
import io.buszi.doughlab.core.ai.model.PlanStep
import io.buszi.doughlab.core.ai.model.toCalculation
import io.buszi.doughlab.core.database.repository.PlanRepository
import io.buszi.doughlab.core.model.planner.PlannerRegistry
import io.buszi.doughlab.core.pizza.config.PizzaConfig
import org.koin.core.annotation.Factory

/** Tells how a saved plan's dough is made and when each step starts. */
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
        val config = PizzaConfig.fromJson(plan.configJson) ?: throw NoSuchElementException("\"${plan.title}\" can't be read")
        val planner = registry.planners.find { it.id == plan.plannerId }
        val timeline = plan.targetBakeAt?.let { config.timeline(it) }
        return PlanDetails(
            planId = plan.id,
            title = plan.title,
            summary = planner?.describePlan(plan.configJson).orEmpty(),
            startAt = timeline?.startAt,
            bakeAt = plan.targetBakeAt,
            dough = config.toCalculation(),
            steps = timeline?.run {
                steps.map { step ->
                    PlanStep(
                        title = planner?.stepTitle(step.titleKey) ?: step.titleKey,
                        startAt = startOf(step),
                        durationMinutes = step.durationMinutes,
                        temperatureCelsius = step.temperatureCelsius,
                    )
                }
            }.orEmpty(),
        )
    }
}
