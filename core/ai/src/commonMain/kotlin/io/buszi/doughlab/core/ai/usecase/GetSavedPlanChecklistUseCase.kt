package io.buszi.doughlab.core.ai.usecase

import io.buszi.doughlab.core.ai.model.PlanChecklist
import io.buszi.doughlab.core.database.repository.PlanRepository
import io.buszi.doughlab.core.model.planner.PlannerRegistry
import kotlinx.coroutines.flow.first
import org.koin.core.annotation.Factory

/** Tells what a saved plan needs and what is already bought or prepared. */
@Factory
class GetSavedPlanChecklistUseCase(private val planRepository: PlanRepository, registry: PlannerRegistry) {
    private val reader = PlanChecklistReader(planRepository, registry)

    /**
     * @param planTitleOrId part of the title is enough. Among plans with the same title, the last changed one is used.
     * @throws NoSuchElementException if no plan matches.
     * @throws IllegalArgumentException if it is empty or fits plans with different titles.
     */
    suspend operator fun invoke(planTitleOrId: String): PlanChecklist {
        val plans = planRepository.observePlans().first()
        val summary = plans.find { it.id == planTitleOrId }
            ?: plans.matching(planTitleOrId) { it.title }.firstOrNull()
            ?: throw NoSuchElementException("No saved plan is called \"$planTitleOrId\"")
        return reader.checklist(reader.plan(summary.id))
    }
}
