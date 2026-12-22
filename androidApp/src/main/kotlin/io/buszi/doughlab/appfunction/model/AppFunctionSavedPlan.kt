package io.buszi.doughlab.appfunction.model

import androidx.appfunctions.AppFunctionSerializable
import java.time.LocalDateTime

/** A pizza plan that was just saved in the app. */
@AppFunctionSerializable(isDescribedByKDoc = true)
class AppFunctionSavedPlan(
    /** The ID of the plan. */
    val planId: String,
    /** The title of the plan. */
    val title: String,
    /** When the first step begins, in the phone's time zone. In the past if the bake time leaves too little time. */
    val startAt: LocalDateTime,
    /** When to bake, in the phone's time zone. */
    val bakeAt: LocalDateTime,
    /** The dough to make. */
    val dough: AppFunctionDoughCalculation,
)
