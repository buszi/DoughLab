package io.buszi.kitchenlab.feature.recipes.planning

import androidx.lifecycle.SavedStateHandle
import io.buszi.kitchenlab.core.model.time.TimeCalculator
import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.feature.recipes.planning.model.NewPlanDraft
import io.buszi.kitchenlab.feature.recipes.planning.model.NewPlanUi
import io.buszi.kitchenlab.feature.recipes.scaling.inSize
import io.buszi.respawn.respawnMutableStateFlow
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalTime

/** What the user has chosen in the sheet that plans a recipe. It survives process death. */
internal class RecipePlanning(savedStateHandle: SavedStateHandle, private val timeCalculator: TimeCalculator) {

    private val mutableDraft = savedStateHandle.respawnMutableStateFlow(init = { NewPlanDraft() })

    val draft: StateFlow<NewPlanDraft> = mutableDraft

    /**
     * @param size what the sheet starts with.
     * @param onConfirm plans the recipe in the size and for the time it is given.
     */
    fun onEvent(event: PlanningEvent, recipe: Recipe, size: ChosenSize = ChosenSize(), onConfirm: (ChosenSize, Instant) -> Unit) {
        when (event) {
            PlanningEvent.StartPlanning -> mutableDraft.value = NewPlanDraft(size, timeCalculator.nextAt(DINNER, timeCalculator.now() + 1.hours))
            is PlanningEvent.ChangeSize -> mutableDraft.update { it.copy(size = recipe.inSize(it.size).sizeAfter(event.change)) }
            is PlanningEvent.MoveDay -> move { timeCalculator.plusDays(it, event.days) }
            is PlanningEvent.MoveTime -> move { it + event.minutes.minutes }
            PlanningEvent.DismissPlan -> mutableDraft.value = NewPlanDraft()
            PlanningEvent.ConfirmPlan -> confirm(onConfirm)
        }
    }

    private fun move(change: (Instant) -> Instant) = mutableDraft.update { it.copy(plannedFor = it.plannedFor?.let(change)) }

    private fun confirm(onConfirm: (ChosenSize, Instant) -> Unit) {
        val draft = mutableDraft.value
        // Null after a double tap.
        val plannedFor = draft.plannedFor ?: return
        if (plannedFor <= timeCalculator.now()) return
        mutableDraft.value = NewPlanDraft()
        onConfirm(draft.size, plannedFor)
    }

    /** What the sheet shows, or null while it is closed. */
    fun show(recipe: Recipe, draft: NewPlanDraft): NewPlanUi? =
        draft.plannedFor?.let { NewPlanUi(recipe.inSize(draft.size), it, isInPast = it <= timeCalculator.now()) }

    private companion object {
        val DINNER = LocalTime(19, 0)
    }
}
