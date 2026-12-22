package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.database.dao.PlanDao
import io.buszi.kitchenlab.core.model.ingredient.IngredientItem
import io.buszi.kitchenlab.core.model.plan.PlanDraft
import io.buszi.kitchenlab.core.model.plan.SavedPlan
import io.buszi.kitchenlab.core.model.plan.SavedPlanSummary
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Single

@Single(binds = [PlanRepository::class])
internal class RoomPlanRepository(
    private val planDao: PlanDao,
    private val clock: Clock,
) : PlanRepository {

    override fun observePlans(): Flow<List<SavedPlanSummary>> =
        planDao.observePlans().map { plans -> plans.map { it.toSummary() } }

    override fun observePlan(planId: String): Flow<SavedPlan?> =
        planDao.observePlan(planId).map { it?.toSavedPlan() }

    override suspend fun createPlan(draft: PlanDraft): String = create(draft, bakeAt = null)

    override suspend fun startBake(planId: String, bakeAt: Instant): String? {
        val plan = observePlan(planId).first() ?: return null
        val ingredients = plan.ingredients.map { it.copy(isChecked = false) }
        return create(PlanDraft(plan.plannerId, plan.title, plan.configJson, plan.toppings, ingredients), bakeAt)
    }

    private suspend fun create(draft: PlanDraft, bakeAt: Instant?): String {
        val now = clock.now()
        val plan = SavedPlan(
            id = newId(),
            plannerId = draft.plannerId,
            title = draft.title,
            targetBakeAt = bakeAt,
            configJson = draft.configJson,
            toppings = draft.toppings,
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
        ingredients = plan.ingredients.mapIndexed { index, item ->
            item.copy(id = item.id.ifEmpty { newId() }).toEntity(plan.id, sortOrder = index)
        },
    )

    private fun newId(): String = Uuid.random().toString()
}
