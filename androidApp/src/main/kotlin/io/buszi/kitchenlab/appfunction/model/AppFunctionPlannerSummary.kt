package io.buszi.kitchenlab.appfunction.model

import androidx.appfunctions.AppFunctionSerializable
import io.buszi.kitchenlab.core.ai.model.PlannerInfo

/** A planner in the app: a calculator for one kind of dough. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class AppFunctionPlannerSummary(
    /** The stable ID, such as "pizza_teglia". */
    val id: String,
    /** The name shown in the app, in the user's language. */
    val title: String,
    /** One line about what the planner makes, in the user's language. */
    val description: String,
    /** The kind of food, such as "pizza". */
    val category: String,
)

internal fun PlannerInfo.toAppFunction() = AppFunctionPlannerSummary(id, title, description, category)
