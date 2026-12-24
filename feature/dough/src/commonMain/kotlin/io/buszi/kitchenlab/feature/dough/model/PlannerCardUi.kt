package io.buszi.kitchenlab.feature.dough.model

import androidx.navigation3.runtime.NavKey
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import org.jetbrains.compose.resources.DrawableResource

data class PlannerCardUi(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: DrawableResource,
    val route: NavKey,
    val category: PlannerCategory,
)
