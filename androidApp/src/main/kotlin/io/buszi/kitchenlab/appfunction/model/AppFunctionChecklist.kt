package io.buszi.kitchenlab.appfunction.model

import androidx.appfunctions.AppFunctionSerializable
import io.buszi.kitchenlab.core.ai.model.PlanChecklist

/** The shopping list of a saved plan: its toppings and items added by the user, without the dough and staples. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class AppFunctionChecklist(
    /** The ID of the plan. */
    val planId: String,
    /** The title of the plan. */
    val planTitle: String,
    /** The items, in the order the app shows them. */
    val items: List<AppFunctionChecklistItem>,
)

internal fun PlanChecklist.toAppFunction() = AppFunctionChecklist(
    planId = planId,
    planTitle = planTitle,
    items = items.map { AppFunctionChecklistItem(it.name, it.amountGrams, it.isChecked) },
)
