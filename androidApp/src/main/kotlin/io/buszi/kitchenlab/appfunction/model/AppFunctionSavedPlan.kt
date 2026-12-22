package io.buszi.kitchenlab.appfunction.model

import androidx.appfunctions.AppFunctionSerializable

/** A pizza plan that was just saved in the app. */
@AppFunctionSerializable(isDescribedByKDoc = true)
class AppFunctionSavedPlan(
    /** The ID of the plan. */
    val planId: String,
    /** The title of the plan. */
    val title: String,
    /** The dough to make. */
    val dough: AppFunctionDoughCalculation,
)
