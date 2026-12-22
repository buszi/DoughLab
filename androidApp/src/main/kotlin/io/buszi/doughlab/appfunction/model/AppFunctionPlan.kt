package io.buszi.doughlab.appfunction.model

import androidx.appfunctions.AppFunctionSerializable
import io.buszi.doughlab.core.ai.model.PlanDetails
import java.time.LocalDateTime
import kotlin.time.Instant

/** A pizza plan saved in the app. */
@AppFunctionSerializable(isDescribedByKDoc = true)
class AppFunctionPlan(
    /** The ID of the plan. */
    val planId: String,
    /** The title of the plan. */
    val title: String,
    /** The size and hydration of the dough in a few words, in the user's language. */
    val summary: String,
    /** When the first step begins, in the phone's time zone. Null if the plan has no bake time. */
    val startAt: LocalDateTime?,
    /** When to bake, in the phone's time zone. Null if the plan has no bake time. */
    val bakeAt: LocalDateTime?,
    /** The dough to make. */
    val dough: AppFunctionDoughCalculation,
    /** The preparation steps in order. Empty if the plan has no bake time. */
    val steps: List<AppFunctionPlanStep>,
)

internal fun PlanDetails.toAppFunction(toLocal: (Instant) -> LocalDateTime) = AppFunctionPlan(
    planId = planId,
    title = title,
    summary = summary,
    startAt = startAt?.let(toLocal),
    bakeAt = bakeAt?.let(toLocal),
    dough = dough.toAppFunction(),
    steps = steps.map { AppFunctionPlanStep(it.title, toLocal(it.startAt), it.durationMinutes, it.temperatureCelsius) },
)
