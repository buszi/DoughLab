package io.buszi.kitchenlab.feature.home.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.ui.home.HomeItemLook
import io.buszi.kitchenlab.core.ui.home.HomeItemUi
import io.buszi.kitchenlab.core.ui.home.HomeStepUi
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_flour
import io.buszi.kitchenlab.core.ui.theme.CategoryColors
import io.buszi.kitchenlab.core.ui.theme.colors
import io.buszi.kitchenlab.core.ui.theme.shape
import io.buszi.kitchenlab.feature.home.HomeRoute
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

internal val previewNow = Instant.parse("2026-12-24T18:00:00Z")

internal val previewItem = HomeItemUi(
    id = "1",
    title = "Friday Napoletana",
    summary = "4 balls · 65%",
    at = previewNow + 24.hours,
    steps = listOf(
        HomeStepUi("Knead the dough", previewNow - 1.hours),
        HomeStepUi("In the fridge", previewNow, temperatureCelsius = 4.0),
        HomeStepUi("Bake", previewNow + 24.hours),
    ),
    checkedCount = 3,
    ingredientCount = 8,
    route = HomeRoute,
    look = PreviewLook(PlannerCategory.PIZZA),
)

internal data class PreviewLook(val category: PlannerCategory) : HomeItemLook {
    override val icon get() = Res.drawable.ic_flour
    override val colors: CategoryColors
        @Composable get() = category.colors
    override val shape: Shape
        @Composable get() = category.shape
}
