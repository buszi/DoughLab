package io.buszi.doughlab.feature.pizza.calculator

import androidx.lifecycle.SavedStateHandle
import androidx.savedstate.serialization.encodeToSavedState
import io.buszi.doughlab.core.math.pan.RectangularPan
import io.buszi.doughlab.core.math.pan.RoundPan
import io.buszi.doughlab.core.model.time.TimeCalculator
import io.buszi.doughlab.feature.pizza.calculator.PizzaCalculatorEvent.UpdateTeglia
import io.buszi.doughlab.core.database.repository.PlanRepository
import io.buszi.doughlab.core.model.ingredient.IngredientItem
import io.buszi.doughlab.core.model.plan.PlanDraft
import io.buszi.doughlab.core.model.plan.SavedPlan
import io.buszi.respawn.RespawnDefaults
import kotlinx.datetime.TimeZoneContext
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlin.time.Instant

/** Runs on a device because saved state is an Android `Bundle`, which JVM tests don't have. */
class PizzaCalculatorRestoreTest {

    private fun viewModel(savedState: SavedStateHandle) = PizzaCalculatorViewModel(
        plannerId = "pizza_teglia",
        savedStateHandle = savedState,
        planRepository = UnusedPlanRepository,
        timeCalculator = TimeCalculator(
            clock = object : Clock { override fun now() = Instant.parse("2026-12-22T10:00:00Z") },
            timeZoneProvider = { TimeZoneContext.System.get("Europe/Warsaw") },
        ),
    )

    @Test
    fun restoresTheInputsAfterProcessDeath() {
        val before = viewModel(SavedStateHandle())
        before.onEvent(UpdateTeglia { it.copy(pans = listOf(RectangularPan(35.0, 25.0), RoundPan(28.0)), hydrationPercent = 85.0) })
        before.onEvent(PizzaCalculatorEvent.MoveBakeTime(30))
        before.onEvent(PizzaCalculatorEvent.IncreaseYeast)

        val saved = encodeToSavedState(before.uiState.value.config)
        val after = viewModel(SavedStateHandle(mapOf(RespawnDefaults.DEFAULT_KEY to saved)))

        assertEquals(before.uiState.value, after.uiState.value)
    }
}

private object UnusedPlanRepository : PlanRepository {
    override fun observePlans() = error("Not used")
    override fun observePlan(planId: String) = error("Not used")
    override suspend fun createPlan(draft: PlanDraft) = error("Not used")
    override suspend fun updatePlan(plan: SavedPlan) = error("Not used")
    override suspend fun addIngredient(planId: String, ingredient: IngredientItem) = error("Not used")
    override suspend fun setIngredientChecked(ingredientId: String, checked: Boolean) = error("Not used")
    override suspend fun deleteIngredient(ingredientId: String) = error("Not used")
    override suspend fun deletePlan(planId: String) = error("Not used")
}
