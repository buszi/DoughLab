package io.buszi.kitchenlab.core.ai.usecase

import io.buszi.kitchenlab.core.ai.model.PizzaDoughRequest
import io.buszi.kitchenlab.core.ai.model.SavedPizzaPlan
import io.buszi.kitchenlab.core.ai.model.toCalculation
import io.buszi.kitchenlab.core.database.repository.PlanRepository
import org.koin.core.annotation.Factory

/** Saves a plan with the dough and the default toppings, like the calculator does. */
@Factory
class CreateAndSavePizzaPlanUseCase(private val planRepository: PlanRepository) {
    /** @throws IllegalArgumentException if the request is invalid. The message says why. */
    suspend operator fun invoke(title: String, request: PizzaDoughRequest): SavedPizzaPlan {
        require(title.isNotBlank()) { "The title must not be empty" }

        val config = request.toConfig()
        val draft = config.toDraft(title)
        return SavedPizzaPlan(planId = planRepository.createPlan(draft), title = draft.title, dough = config.toCalculation())
    }
}
