package io.buszi.kitchenlab.core.ai.usecase

import io.buszi.kitchenlab.core.ai.model.PlanChecklist
import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.model.planner.PlannerRegistry
import org.koin.core.annotation.Factory

/** Checks an ingredient of a bake off, or back on, and returns the updated list. Saved plans are templates without ticks. */
@Factory
class UpdateIngredientCheckedUseCase(private val planRepository: PlanRepository, registry: PlannerRegistry) {
    private val reader = PlanChecklistReader(planRepository, registry)

    /**
     * @param ingredientName part of the name is enough. If it is listed twice, both change.
     * @throws NoSuchElementException if the plan or the ingredient doesn't exist.
     * @throws IllegalArgumentException if the plan isn't being baked, or the name is empty or fits several ingredients.
     */
    suspend operator fun invoke(planId: String, ingredientName: String, checked: Boolean): PlanChecklist {
        val plan = reader.plan(planId)
        require(plan.targetBakeAt != null) {
            "\"${plan.title}\" is a saved plan, so nothing on it can be ticked. The user first has to tap \"Start baking\"."
        }
        val matches = reader.namedIngredients(plan).matching(ingredientName) { (name, _) -> name }
        if (matches.isEmpty()) throw NoSuchElementException("\"${plan.title}\" has no ingredient called \"$ingredientName\"")
        matches.forEach { (_, item) -> planRepository.setIngredientChecked(item.id, checked) }
        return reader.checklist(reader.plan(planId))
    }
}
