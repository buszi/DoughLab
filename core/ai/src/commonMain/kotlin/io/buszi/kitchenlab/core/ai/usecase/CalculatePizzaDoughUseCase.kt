package io.buszi.kitchenlab.core.ai.usecase

import io.buszi.kitchenlab.core.ai.model.DoughCalculation
import io.buszi.kitchenlab.core.ai.model.PizzaDoughRequest
import io.buszi.kitchenlab.core.ai.model.toCalculation
import org.koin.core.annotation.Factory

/** Calculates a dough without saving anything. */
@Factory
class CalculatePizzaDoughUseCase {
    /** @throws IllegalArgumentException if the request is invalid. The message says why. */
    operator fun invoke(request: PizzaDoughRequest): DoughCalculation = request.toConfig().toCalculation()
}
