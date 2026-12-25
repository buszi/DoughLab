package io.buszi.kitchenlab.feature.dough.model

import androidx.navigation3.runtime.NavKey
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import kotlin.time.Instant
import org.jetbrains.compose.resources.DrawableResource

/**
 * @property summary describes the batch, or names the planner if it can't.
 * @property bakeAt null unless the plan is being baked.
 * @property route null if the plan's planner is no longer in the app.
 * @property category decides the colours.
 * @property icon the planner's own, or null if it is no longer in the app.
 * @property photoPath the picture of the plan, also on its bakes, shown in place of the icon. Null without photos.
 */
data class SavedPlanCardUi(
    val id: String,
    val title: String,
    val summary: String,
    val checkedCount: Int,
    val ingredientCount: Int,
    val route: NavKey?,
    val bakeAt: Instant? = null,
    val category: PlannerCategory = PlannerCategory.OTHER,
    val icon: DrawableResource? = null,
    val photoPath: String? = null,
)
