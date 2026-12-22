package io.buszi.doughlab.appfunction.model

import androidx.appfunctions.AppFunctionSerializable
import io.buszi.doughlab.core.ai.model.PlanChecklist

/** The ingredients of a saved plan, for the dough and the toppings. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class AppFunctionChecklist(
    /** The ID of the plan. */
    val planId: String,
    /** The title of the plan. */
    val planTitle: String,
    /** The ingredients, in the order the app shows them. */
    val items: List<AppFunctionChecklistItem>,
)

internal fun PlanChecklist.toAppFunction() = AppFunctionChecklist(
    planId = planId,
    planTitle = planTitle,
    items = items.map { AppFunctionChecklistItem(it.name, it.amountGrams, it.isChecked) },
)
