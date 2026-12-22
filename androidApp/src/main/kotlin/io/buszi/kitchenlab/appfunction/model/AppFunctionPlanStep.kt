package io.buszi.kitchenlab.appfunction.model

import androidx.appfunctions.AppFunctionSerializable
import java.time.LocalDateTime

/** One preparation step of a saved plan. */
@AppFunctionSerializable(isDescribedByKDoc = true)
class AppFunctionPlanStep(
    /** The name shown in the app, in the user's language. */
    val title: String,
    /** When the step begins, in the phone's time zone. Null if the plan isn't being baked. */
    val startAt: LocalDateTime?,
    /** How long it takes in minutes. Null for the last step. */
    val durationMinutes: Int?,
    /** The temperature to keep the dough at, in degrees Celsius. Null if it doesn't matter. */
    val temperatureCelsius: Double?,
)
