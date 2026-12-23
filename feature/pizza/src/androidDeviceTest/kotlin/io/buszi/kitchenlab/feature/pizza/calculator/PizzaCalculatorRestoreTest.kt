package io.buszi.kitchenlab.feature.pizza.calculator

import androidx.lifecycle.SavedStateHandle
import androidx.savedstate.serialization.encodeToSavedState
import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.math.pan.RectangularPan
import io.buszi.kitchenlab.core.math.pan.RoundPan
import io.buszi.kitchenlab.core.model.ingredient.IngredientItem
import io.buszi.kitchenlab.core.model.plan.PlanDraft
import io.buszi.kitchenlab.core.model.plan.SavedPlan
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.planner.calculator.CalculatorEvent
import io.buszi.respawn.RespawnDefaults
import kotlin.test.assertEquals
import kotlin.time.Instant
import org.junit.Test

/** Runs on a device because saved state is an Android `Bundle`, which JVM tests don't have. */
class PizzaCalculatorRestoreTest {

    private fun viewModel(savedState: SavedStateHandle) = PizzaCalculatorViewModel(
        plannerId = "pizza_teglia",
        savedStateHandle = savedState,
        planRepository = UnusedPlanRepository,
    )

    @Test
    fun restoresTheInputsAfterProcessDeath() {
        val before = viewModel(SavedStateHandle())
        before.update { config -> config.copy(teglia = config.teglia.copy(pans = listOf(RectangularPan(35.0, 25.0), RoundPan(28.0)), hydrationPercent = 85.0)) }
        before.onEvent(CalculatorEvent.IncreaseYeast)

        val saved = encodeToSavedState(before.uiState.value.config)
        val after = viewModel(SavedStateHandle(mapOf(RespawnDefaults.DEFAULT_KEY to saved)))

        assertEquals(before.uiState.value, after.uiState.value)
    }
}

private object UnusedPlanRepository : PlanRepository {
    override fun observePlans() = error("Not used")
    override fun observeFinishedBakes() = error("Not used")
    override fun observeLastBakeWithResult(planId: String) = error("Not used")
    override fun observePlan(planId: String) = error("Not used")
    override suspend fun createPlan(draft: PlanDraft) = error("Not used")
    override suspend fun updatePlan(plan: SavedPlan) = error("Not used")
    override suspend fun startBake(planId: String, bakeAt: Instant) = error("Not used")
    override suspend fun finishBake(bakeId: String) = error("Not used")
    override suspend fun setBakeResult(bakeId: String, result: CookingResult) = error("Not used")
    override suspend fun addIngredient(planId: String, ingredient: IngredientItem) = error("Not used")
    override suspend fun setIngredientChecked(ingredientId: String, checked: Boolean) = error("Not used")
    override suspend fun deleteIngredient(ingredientId: String) = error("Not used")
    override suspend fun deletePlan(planId: String) = error("Not used")
}
