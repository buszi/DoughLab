package io.buszi.kitchenlab.feature.home

import androidx.navigation3.runtime.NavKey
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.model.planner.PlannerDescriptor
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_check
import org.jetbrains.compose.resources.InternalResourceApi
import org.jetbrains.compose.resources.StringResource

@OptIn(InternalResourceApi::class)
internal class FakePlanner(override val id: String, override val category: PlannerCategory, tags: String) : PlannerDescriptor {
    override val titleRes = string("title_$id")
    override val subtitleRes = string("subtitle")
    override val iconRes = Res.drawable.ic_check
    override val searchTagsRes = listOf(string(tags))
    override val route = object : NavKey {}

    override fun planRoute(planId: String, showTimeline: Boolean) = FakePlanRoute(planId, showTimeline)
    override suspend fun stepTitle(titleKey: String) = "step-$titleKey"
    override suspend fun stepShortTitle(titleKey: String) = error("Not used")
    override suspend fun ingredientName(nameKey: String) = error("Not used")
    override suspend fun describePlan(configJson: String) = configJson.ifEmpty { null }

    private fun string(key: String) = StringResource(key, key, emptySet())
}
