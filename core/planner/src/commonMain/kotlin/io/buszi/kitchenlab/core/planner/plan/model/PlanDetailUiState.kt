package io.buszi.kitchenlab.core.planner.plan.model

import io.buszi.kitchenlab.core.math.dough.DoughConfig
import io.buszi.kitchenlab.core.model.ingredient.IngredientItem
import io.buszi.kitchenlab.core.model.topping.ToppingSet
import io.buszi.kitchenlab.core.ui.archive.model.ArchivedUi
import io.buszi.kitchenlab.core.ui.archive.model.LastResultUi

sealed interface PlanDetailUiState {
    data object Loading : PlanDetailUiState

    data object NotFound : PlanDetailUiState

    /** The user has just deleted the plan, or deleted or finished the bake here, so the screen should close. */
    data object Closed : PlanDetailUiState

    /**
     * @property config null if the saved inputs can't be read. The shopping list still works then.
     * @property dough what to weigh out.
     * @property portions what goes on each pizza or pan, scaled to its size.
     * @property toppingSets everything the user can choose for a pizza or pan, not scaled.
     * @property names the names of toppings, topping sets and steps by their keys. Those typed by the user aren't in it.
     * @property steps chronological; empty without a [config].
     * @property isBaking whether this is a bake that isn't finished, so there is something to tick.
     * @property archived set only for a finished bake, which can be read but not changed, except for its result.
     * @property lastResult how the last bake of the same plan turned out, or null if none has a result.
     * @property look the colours and icons.
     * @property photoPath the picture of the plan, also for its bakes, or null. Null in the archive, which shows its own photos.
     * @property newBake the schedule being picked, or null if the user isn't starting to bake.
     * @property changedPlanId the plan the bake was copied from, if it was changed since. Set only in the archive.
     */
    data class Ready(
        val title: String,
        val config: DoughConfig?,
        val dough: List<IngredientItem>,
        val portions: List<ToppingSet>,
        val toppingSets: List<ToppingSetUi>,
        val shoppingList: List<ShoppingItemUi>,
        val names: Map<String, String>,
        val steps: List<TimelineStepUi>,
        val timer: PlanTimer,
        val isBaking: Boolean,
        val newBake: BakeScheduleUi? = null,
        val archived: ArchivedUi? = null,
        val lastResult: LastResultUi? = null,
        val look: PlanLook = PlanLook(),
        val photoPath: String? = null,
        val changedPlanId: String? = null,
    ) : PlanDetailUiState {
        private val knownToppings get() = toppingSets.flatMap { it.set.toppings } + portions.flatMap { it.toppings }

        fun nameOf(key: String): String = names[key] ?: key

        /** The key behind a name the user typed, so that "basil" is the same ingredient on every pizza. */
        fun keyOf(name: String): String =
            (knownToppings.map { it.nameKey } + toppingSets.map { it.set.nameKey }).find { nameOf(it).equals(name, ignoreCase = true) } ?: name

        fun isStaple(name: String): Boolean = keyOf(name).let { key -> knownToppings.any { it.nameKey == key && it.isStaple } }
    }
}
