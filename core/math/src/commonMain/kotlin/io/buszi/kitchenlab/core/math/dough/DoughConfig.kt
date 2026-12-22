package io.buszi.kitchenlab.core.math.dough

import io.buszi.kitchenlab.core.math.timeline.PrepTimeline
import io.buszi.kitchenlab.core.math.topping.shoppingList
import io.buszi.kitchenlab.core.math.yeast.FermentationProfile
import io.buszi.kitchenlab.core.model.plan.PlanDraft
import io.buszi.kitchenlab.core.model.time.TimeCalculator
import io.buszi.kitchenlab.core.model.topping.ToppingSet
import kotlin.time.Instant
import kotlinx.datetime.LocalTime

private val dinnerTime = LocalTime(19, 0)

/**
 * Everything the user can set in a dough calculator, and what follows from it. Each category saves its
 * own implementation with the plan, and [DoughPlanner.readConfig] reads it back.
 */
interface DoughConfig {
    val plannerId: String
    val batch: DoughBatch
    val hydrationPercent: Double
    val usesBiga: Boolean
    val fermentation: FermentationProfile

    /** Fresh yeast set by hand, or null to estimate it. */
    val yeastPercentOverride: Double?

    fun calculate(): DoughBreakdown

    fun timeline(bakeAt: Instant): PrepTimeline


    /** The classic toppings of this category. New plans start with the first one. */
    val classicToppings: List<ToppingSet>

    /** How much of a [ToppingSet] each ball or pan needs, in the order of [batch]. */
    val toppingScales: List<Double>

    fun toJson(): String

    /** The first dinner time that leaves enough time to prepare. */
    fun suggestedBakeAt(timeCalculator: TimeCalculator): Instant {
        val now = timeCalculator.now()
        val preparation = now - timeline(bakeAt = now).startAt
        return timeCalculator.nextAt(dinnerTime, notBefore = now + preparation)
    }

    /** One set for each ball or pan: the [chosen] ones, or the first classic where there is none. */
    fun toppingsFrom(chosen: List<ToppingSet>): List<ToppingSet> =
        List(toppingScales.size) { chosen.getOrNull(it) ?: classicToppings.first() }

    fun toDraft(title: String): PlanDraft {
        val toppings = toppingsFrom(emptyList())
        return PlanDraft(
            plannerId = plannerId,
            title = title.trim(),
            configJson = toJson(),
            toppings = toppings,
            ingredients = shoppingList(toppings, toppingScales),
        )
    }
}
