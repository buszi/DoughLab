package io.buszi.doughlab.core.ai.usecase

import io.buszi.doughlab.core.ai.model.PizzaDoughRequest
import io.buszi.doughlab.core.ai.model.SavedPizzaPlan
import io.buszi.doughlab.core.ai.model.toCalculation
import io.buszi.doughlab.core.database.repository.PlanRepository
import io.buszi.doughlab.core.model.time.TimeCalculator
import org.koin.core.annotation.Factory
import kotlin.time.Instant

/** Saves a plan with the dough, the default toppings and a timeline, like the calculator does. */
@Factory
class CreateAndSavePizzaPlanUseCase(
    private val planRepository: PlanRepository,
    private val timeCalculator: TimeCalculator,
) {
    /**
     * @param bakeAt null for the first dinner time that leaves enough time to prepare.
     * @throws IllegalArgumentException if the request is invalid. The message says why.
     */
    suspend operator fun invoke(title: String, request: PizzaDoughRequest, bakeAt: Instant? = null): SavedPizzaPlan {
        require(title.isNotBlank()) { "The title must not be empty" }
        require(bakeAt == null || bakeAt > timeCalculator.now()) { "The bake time must be in the future, was $bakeAt" }

        val config = request.toConfig()
        val plannedBakeAt = bakeAt ?: config.suggestedBakeAt(timeCalculator)
        val draft = config.toDraft(title, plannedBakeAt)
        return SavedPizzaPlan(
            planId = planRepository.createPlan(draft),
            title = draft.title,
            startAt = config.timeline(plannedBakeAt).startAt,
            bakeAt = plannedBakeAt,
            dough = config.toCalculation(),
        )
    }
}
