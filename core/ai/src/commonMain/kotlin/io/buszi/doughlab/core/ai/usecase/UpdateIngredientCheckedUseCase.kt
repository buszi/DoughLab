package io.buszi.doughlab.core.ai.usecase

import io.buszi.doughlab.core.ai.model.PlanChecklist
import io.buszi.doughlab.core.database.repository.PlanRepository
import io.buszi.doughlab.core.model.planner.PlannerRegistry
import org.koin.core.annotation.Factory

/** Checks an ingredient off, or back on, and returns the updated list. */
@Factory
class UpdateIngredientCheckedUseCase(private val planRepository: PlanRepository, registry: PlannerRegistry) {
    private val reader = PlanChecklistReader(planRepository, registry)

    /**
     * @param ingredientName part of the name is enough. If it is listed twice, like the oil for the dough
     * and for the topping, both change.
     * @throws NoSuchElementException if the plan or the ingredient doesn't exist.
     * @throws IllegalArgumentException if the name is empty or fits several ingredients.
     */
    suspend operator fun invoke(planId: String, ingredientName: String, checked: Boolean): PlanChecklist {
        val plan = reader.plan(planId)
        val matches = reader.namedIngredients(plan).matching(ingredientName) { (name, _) -> name }
        if (matches.isEmpty()) throw NoSuchElementException("\"${plan.title}\" has no ingredient called \"$ingredientName\"")
        matches.forEach { (_, item) -> planRepository.setIngredientChecked(item.id, checked) }
        return reader.checklist(reader.plan(planId))
    }
}
