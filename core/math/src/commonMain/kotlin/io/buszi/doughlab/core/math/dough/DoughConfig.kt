package io.buszi.doughlab.core.math.dough

import io.buszi.doughlab.core.math.timeline.PrepTimeline
import io.buszi.doughlab.core.math.yeast.FermentationProfile
import io.buszi.doughlab.core.model.ingredient.IngredientItem
import io.buszi.doughlab.core.model.plan.PlanDraft
import io.buszi.doughlab.core.model.time.TimeCalculator
import kotlinx.datetime.LocalTime
import kotlin.time.Instant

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

    fun ingredients(): List<IngredientItem>

    fun toJson(): String

    /** The first dinner time that leaves enough time to prepare. */
    fun suggestedBakeAt(timeCalculator: TimeCalculator): Instant {
        val now = timeCalculator.now()
        val preparation = now - timeline(bakeAt = now).startAt
        return timeCalculator.nextAt(dinnerTime, notBefore = now + preparation)
    }

    fun toDraft(title: String) = PlanDraft(
        plannerId = plannerId,
        title = title.trim(),
        configJson = toJson(),
        ingredients = ingredients(),
    )
}
