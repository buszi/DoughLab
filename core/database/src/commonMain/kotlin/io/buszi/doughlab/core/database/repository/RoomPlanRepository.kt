package io.buszi.doughlab.core.database.repository

import io.buszi.doughlab.core.database.dao.PlanDao
import io.buszi.doughlab.core.model.ingredient.IngredientItem
import io.buszi.doughlab.core.model.plan.PlanDraft
import io.buszi.doughlab.core.model.plan.SavedPlan
import io.buszi.doughlab.core.model.plan.SavedPlanSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Single
import kotlin.time.Clock
import kotlin.uuid.Uuid

@Single(binds = [PlanRepository::class])
internal class RoomPlanRepository(
    private val planDao: PlanDao,
    private val clock: Clock,
) : PlanRepository {

    override fun observePlans(): Flow<List<SavedPlanSummary>> =
        planDao.observePlans().map { plans -> plans.map { it.toSummary() } }

    override fun observePlan(planId: String): Flow<SavedPlan?> =
        planDao.observePlan(planId).map { it?.toSavedPlan() }

    override suspend fun createPlan(draft: PlanDraft): String {
        val now = clock.now()
        val plan = SavedPlan(
            id = newId(),
            plannerId = draft.plannerId,
            title = draft.title,
            targetBakeAt = draft.targetBakeAt,
            configJson = draft.configJson,
            ingredients = draft.ingredients.map { it.copy(id = newId()) },
            createdAt = now,
            updatedAt = now,
        )
        save(plan)
        return plan.id
    }

    override suspend fun updatePlan(plan: SavedPlan) = save(plan.copy(updatedAt = clock.now()))

    override suspend fun addIngredient(planId: String, ingredient: IngredientItem) =
        planDao.appendIngredient(ingredient.copy(id = newId()).toEntity(planId, sortOrder = 0))

    override suspend fun setIngredientChecked(ingredientId: String, checked: Boolean) =
        planDao.setIngredientChecked(ingredientId, checked)

    override suspend fun deleteIngredient(ingredientId: String) = planDao.deleteIngredient(ingredientId)

    override suspend fun deletePlan(planId: String) = planDao.deletePlan(planId)

    private suspend fun save(plan: SavedPlan) = planDao.savePlan(
        plan = plan.toEntity(),
        ingredients = plan.ingredients.mapIndexed { index, item -> item.toEntity(plan.id, sortOrder = index) },
    )

    private fun newId(): String = Uuid.random().toString()
}
