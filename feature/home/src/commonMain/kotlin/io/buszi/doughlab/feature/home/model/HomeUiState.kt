package io.buszi.doughlab.feature.home.model

import io.buszi.doughlab.core.model.planner.PlannerCategory

/**
 * @property categories categories that have at least one planner.
 * @property selectedCategory null shows everything.
 * @property activeTimer the plan being followed live, if any.
 * @property isFiltered whether a search or category is hiding some of the content.
 */
data class HomeUiState(
    val isLoading: Boolean = true,
    val categories: List<PlannerCategory> = emptyList(),
    val selectedCategory: PlannerCategory? = null,
    val planners: List<PlannerCardUi> = emptyList(),
    val savedPlans: List<SavedPlanCardUi> = emptyList(),
    val activeTimer: ActiveTimerUi? = null,
    val isFiltered: Boolean = false,
)
