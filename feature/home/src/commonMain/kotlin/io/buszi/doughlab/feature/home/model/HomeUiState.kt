package io.buszi.doughlab.feature.home.model

import io.buszi.doughlab.core.model.planner.PlannerCategory
import io.buszi.doughlab.core.model.update.AppUpdate

/**
 * @property categories categories that have at least one planner.
 * @property selectedCategory null shows everything.
 * @property activePlans plans being baked, the next to bake first. They aren't in [savedPlans].
 * @property activeTimer the plan being followed live, if any.
 * @property appUpdate a newer version of the app, if there is one.
 * @property isFiltered whether a search or category is hiding some of the content.
 */
data class HomeUiState(
    val isLoading: Boolean = true,
    val categories: List<PlannerCategory> = emptyList(),
    val selectedCategory: PlannerCategory? = null,
    val planners: List<PlannerCardUi> = emptyList(),
    val activePlans: List<SavedPlanCardUi> = emptyList(),
    val savedPlans: List<SavedPlanCardUi> = emptyList(),
    val activeTimer: ActiveTimerUi? = null,
    val appUpdate: AppUpdate? = null,
    val isFiltered: Boolean = false,
)
