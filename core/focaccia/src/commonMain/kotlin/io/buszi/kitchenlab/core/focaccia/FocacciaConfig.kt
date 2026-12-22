package io.buszi.kitchenlab.core.focaccia

import io.buszi.kitchenlab.core.math.dough.DoughBatch
import io.buszi.kitchenlab.core.math.dough.DoughBreakdown
import io.buszi.kitchenlab.core.math.dough.DoughConfigJson
import io.buszi.kitchenlab.core.math.dough.DoughTimeline
import io.buszi.kitchenlab.core.math.dough.EditableDoughConfig
import io.buszi.kitchenlab.core.math.timeline.PrepTimeline
import io.buszi.kitchenlab.core.math.yeast.FermentationProfile
import io.buszi.kitchenlab.core.model.topping.ToppingSet
import kotlin.time.Instant
import kotlinx.serialization.Serializable

/**
 * Everything the user can set in the focaccia calculator, as saved with a plan.
 */
@Serializable
data class FocacciaConfig(
    val input: FocacciaInput = FocacciaInput(),
) : EditableDoughConfig<FocacciaConfig> {
    override val plannerId: String get() = PLANNER_ID
    override val batch: DoughBatch get() = DoughBatch.Pans(input.pans.map(input::doughWeightFor))
    override val hydrationPercent: Double get() = input.hydrationPercent
    override val usesBiga: Boolean get() = false
    override val fermentation: FermentationProfile get() = input.fermentation
    override val yeastPercentOverride: Double? get() = input.yeastPercentOverride

    override fun calculate(): DoughBreakdown = FocacciaCalculator.calculate(input)

    override fun timeline(bakeAt: Instant): PrepTimeline = DoughTimeline.pans(input.fermentation, bakeAt)

    override val classicToppings: List<ToppingSet> get() = FocacciaToppings.classics

    override val toppingScales: List<Double> get() = input.pans.map(FocacciaToppings::scaleFor)

    override fun withFermentation(fermentation: FermentationProfile): FocacciaConfig =
        copy(input = input.copy(fermentation = fermentation))

    override fun withYeastPercent(percent: Double?): FocacciaConfig = copy(input = input.copy(yeastPercentOverride = percent))

    override fun toJson(): String = DoughConfigJson.encode(serializer(), this)

    companion object {
        /** Saved with plans, so never change it. */
        const val PLANNER_ID = "focaccia"

        /** Null if [text] is damaged or holds values that are no longer allowed. */
        fun fromJson(text: String): FocacciaConfig? = DoughConfigJson.decode(serializer(), text)
    }
}
