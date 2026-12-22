package io.buszi.doughlab.core.ai.usecase

import io.buszi.doughlab.core.ai.model.PlanChecklist
import io.buszi.doughlab.core.database.repository.PlanRepository
import io.buszi.doughlab.core.model.planner.PlannerRegistry
import org.koin.core.annotation.Factory

/** Tells what to buy for a saved plan and what is already bought or prepared. */
@Factory
class GetSavedPlanChecklistUseCase(planRepository: PlanRepository, registry: PlannerRegistry) {
    private val reader = PlanChecklistReader(planRepository, registry)

    /**
     * @param planTitleOrId part of the title is enough. Among plans with the same title, the last changed one is used.
     * @throws NoSuchElementException if no plan matches.
     * @throws IllegalArgumentException if it is empty or fits plans with different titles.
     */
    suspend operator fun invoke(planTitleOrId: String): PlanChecklist = reader.checklist(reader.find(planTitleOrId))
}
