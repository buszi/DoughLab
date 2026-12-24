package io.buszi.kitchenlab.feature.dough.model

import androidx.navigation3.runtime.NavKey

/**
 * @property stage null while waiting for the first step.
 * @property route null if the plan's planner is no longer in the app.
 */
data class ActiveTimerUi(
    val stage: String?,
    val remainingMinutes: Int,
    val temperatureCelsius: Double?,
    val route: NavKey?,
)
