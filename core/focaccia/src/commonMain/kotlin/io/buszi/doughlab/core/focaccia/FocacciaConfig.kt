package io.buszi.doughlab.core.focaccia

import io.buszi.doughlab.core.math.dough.DoughBatch
import io.buszi.doughlab.core.math.dough.DoughBreakdown
import io.buszi.doughlab.core.math.dough.DoughConfigJson
import io.buszi.doughlab.core.math.dough.DoughTimeline
import io.buszi.doughlab.core.math.dough.EditableDoughConfig
import io.buszi.doughlab.core.math.timeline.PrepTimeline
import io.buszi.doughlab.core.math.yeast.FermentationProfile
import io.buszi.doughlab.core.model.ingredient.IngredientItem
import kotlinx.serialization.Serializable
import kotlin.time.Instant

/**
 * Everything the user can set in the focaccia calculator, as saved with a plan.
 *
 * @property bakeAt null until the user picks a time.
 */
@Serializable
data class FocacciaConfig(
    val input: FocacciaInput = FocacciaInput(),
    override val bakeAt: Instant? = null,
) : EditableDoughConfig<FocacciaConfig> {
    override val plannerId: String get() = PLANNER_ID
    override val batch: DoughBatch get() = DoughBatch.Pans(input.pans.map(input::doughWeightFor))
    override val hydrationPercent: Double get() = input.hydrationPercent
    override val usesBiga: Boolean get() = false
    override val fermentation: FermentationProfile get() = input.fermentation
    override val yeastPercentOverride: Double? get() = input.yeastPercentOverride

    override fun calculate(): DoughBreakdown = FocacciaCalculator.calculate(input)

    override fun timeline(bakeAt: Instant): PrepTimeline = DoughTimeline.pans(input.fermentation, bakeAt)

    override fun ingredients(): List<IngredientItem> = FocacciaIngredients.of(input)

    override fun withFermentation(fermentation: FermentationProfile): FocacciaConfig =
        copy(input = input.copy(fermentation = fermentation))

    override fun withYeastPercent(percent: Double?): FocacciaConfig = copy(input = input.copy(yeastPercentOverride = percent))

    override fun withBakeAt(bakeAt: Instant): FocacciaConfig = copy(bakeAt = bakeAt)

    override fun toJson(): String = DoughConfigJson.encode(serializer(), this)

    companion object {
        /** Saved with plans, so never change it. */
        const val PLANNER_ID = "focaccia"

        /** Null if [text] is damaged or holds values that are no longer allowed. */
        fun fromJson(text: String): FocacciaConfig? = DoughConfigJson.decode(serializer(), text)
    }
}
