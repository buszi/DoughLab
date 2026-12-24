package io.buszi.kitchenlab.core.planner.plan

import io.buszi.kitchenlab.core.math.dough.DoughConfig
import io.buszi.kitchenlab.core.math.dough.toIngredients
import io.buszi.kitchenlab.core.math.topping.countWith
import io.buszi.kitchenlab.core.math.topping.shoppingList
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.planner.icon.doughIngredientIcons
import io.buszi.kitchenlab.core.planner.icon.doughStepIcons
import io.buszi.kitchenlab.core.planner.plan.model.PlanDetailUiState
import io.buszi.kitchenlab.core.planner.plan.model.PlanLook
import io.buszi.kitchenlab.core.planner.plan.model.PlanTimer
import io.buszi.kitchenlab.core.planner.plan.model.ShoppingItemUi
import io.buszi.kitchenlab.core.planner.plan.model.TimelineStepUi
import io.buszi.kitchenlab.core.planner.plan.model.ToppingSetOrigin
import io.buszi.kitchenlab.core.planner.plan.model.ToppingSetUi
import io.buszi.kitchenlab.core.planner.preview.PreviewDoughConfig
import io.buszi.kitchenlab.core.ui.archive.model.ArchivedUi
import io.buszi.kitchenlab.core.ui.component.PrepTimelineStatus
import io.buszi.kitchenlab.core.ui.resources.ic_flour
import kotlin.time.Instant
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** "ingredient_flour" becomes "Flour". */
private fun String.toSampleName() = substringAfter('_').replace('_', ' ').replaceFirstChar { it.uppercase() }

/** Sample plan for previews: the first item is bought and, when it [isBaking], the second step is running. */
internal fun previewPlan(config: DoughConfig, isBaking: Boolean = true): PlanDetailUiState.Ready {
    val timeline = config.timeline(bakeAt = Instant.parse("2026-12-26T18:00:00Z"))
    val dough = config.calculate().total.toIngredients()
    val toppings = config.toppingsFrom(config.classicToppings)
    return PlanDetailUiState.Ready(
        title = "Friday Napoletana",
        config = config,
        dough = dough,
        names = timeline.steps.map { it.titleKey }.plus(dough.map { it.nameKey }).plus("ingredient_cheese").associateWith { it.toSampleName() },
        portions = toppings.zip(config.toppingScales) { set, scale -> set.scaled(scale) },
        toppingSets = config.classicToppings.map { ToppingSetUi(it, ToppingSetOrigin.CLASSIC) },
        shoppingList = shoppingList(toppings, config.toppingScales).mapIndexed { index, item ->
            ShoppingItemUi(item.nameKey, item.nameKey, item.amountGrams, isChecked = index == 0, toppings.countWith(item.nameKey), isAddedByHand = false)
        } + ShoppingItemUi("drinks", "Lemonade", 0.0, isChecked = false, portionCount = 0, isAddedByHand = true),
        timer = if (isBaking) PlanTimer.READY else PlanTimer.UNAVAILABLE,
        isBaking = isBaking,
        look = PlanLook(PlannerCategory.PIZZA, CoreRes.drawable.ic_flour, doughStepIcons + doughIngredientIcons),
        steps = timeline.steps.mapIndexed { index, step ->
            TimelineStepUi(
                titleKey = step.titleKey,
                offsetMinutes = step.offsetMinutesFromStart,
                startAt = timeline.startOf(step).takeIf { isBaking },
                durationMinutes = step.durationMinutes,
                temperatureCelsius = step.temperatureCelsius,
                status = when (if (isBaking) index else timeline.steps.size) {
                    0 -> PrepTimelineStatus.COMPLETED
                    1 -> PrepTimelineStatus.ACTIVE
                    else -> PrepTimelineStatus.UPCOMING
                },
                progress = if (isBaking && index == 1) 0.4f else null,
            )
        },
    )
}

/** A finished bake for previews. */
internal val previewArchivedBake: PlanDetailUiState.Ready
    get() {
        val bake = previewPlan(PreviewDoughConfig())
        return bake.copy(
            steps = bake.steps.map { it.copy(status = PrepTimelineStatus.COMPLETED, progress = null) },
            timer = PlanTimer.UNAVAILABLE,
            isBaking = false,
            archived = ArchivedUi(Instant.parse("2026-12-26T18:00:00Z"), CookingResult(4, "Less yeast next time")),
        )
    }
