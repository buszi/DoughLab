package io.buszi.doughlab.feature.home.model

import androidx.navigation3.runtime.NavKey

/**
 * @property summary describes the batch, or names the planner if it can't.
 * @property route null if the plan's planner is no longer in the app.
 */
data class SavedPlanCardUi(
    val id: String,
    val title: String,
    val summary: String,
    val checkedCount: Int,
    val ingredientCount: Int,
    val route: NavKey?,
)
