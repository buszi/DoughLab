package io.buszi.kitchenlab.core.pizza.config

import io.buszi.kitchenlab.core.math.dough.DoughBatch
import io.buszi.kitchenlab.core.math.dough.DoughBreakdown
import io.buszi.kitchenlab.core.math.dough.DoughConfigJson
import io.buszi.kitchenlab.core.math.dough.EditableDoughConfig
import io.buszi.kitchenlab.core.math.dough.PrefermentMode
import io.buszi.kitchenlab.core.math.timeline.PrepTimeline
import io.buszi.kitchenlab.core.math.yeast.FermentationProfile
import io.buszi.kitchenlab.core.model.topping.ToppingSet
import io.buszi.kitchenlab.core.pizza.ingredient.PizzaToppings
import io.buszi.kitchenlab.core.pizza.napoletana.NapoletanaCalculator
import io.buszi.kitchenlab.core.pizza.napoletana.NapoletanaInput
import io.buszi.kitchenlab.core.pizza.teglia.TegliaCalculator
import io.buszi.kitchenlab.core.pizza.teglia.TegliaInput
import io.buszi.kitchenlab.core.pizza.timeline.PizzaTimeline
import kotlin.time.Instant
import kotlinx.serialization.Serializable

/**
 * Everything the user can set in the calculator. Both styles keep their inputs, so switching back and
 * forth loses nothing.
 */
@Serializable
data class PizzaConfig(
    val style: PizzaStyle,
    val napoletana: NapoletanaInput = NapoletanaInput(),
    val teglia: TegliaInput = TegliaInput(),
) : EditableDoughConfig<PizzaConfig> {
    override val fermentation: FermentationProfile
        get() = when (style) {
            PizzaStyle.NAPOLETANA -> napoletana.fermentation
            PizzaStyle.TEGLIA -> teglia.fermentation
        }

    override val yeastPercentOverride: Double?
        get() = when (style) {
            PizzaStyle.NAPOLETANA -> napoletana.yeastPercentOverride
            PizzaStyle.TEGLIA -> teglia.yeastPercentOverride
        }

    override val usesBiga: Boolean get() = style == PizzaStyle.NAPOLETANA && napoletana.prefermentMode == PrefermentMode.BIGA

    override val hydrationPercent: Double
        get() = when (style) {
            PizzaStyle.NAPOLETANA -> napoletana.hydrationPercent
            PizzaStyle.TEGLIA -> teglia.hydrationPercent
        }

    override val batch: DoughBatch
        get() = when (style) {
            PizzaStyle.NAPOLETANA -> DoughBatch.Balls(napoletana.ballCount, napoletana.ballWeightGrams.toDouble())
            PizzaStyle.TEGLIA -> DoughBatch.Pans(teglia.pans.map(teglia::doughWeightFor))
        }

    override val plannerId: String get() = style.plannerId

    override fun withFermentation(fermentation: FermentationProfile): PizzaConfig = when (style) {
        PizzaStyle.NAPOLETANA -> copy(napoletana = napoletana.copy(fermentation = fermentation))
        PizzaStyle.TEGLIA -> copy(teglia = teglia.copy(fermentation = fermentation))
    }

    override fun withYeastPercent(percent: Double?): PizzaConfig = when (style) {
        PizzaStyle.NAPOLETANA -> copy(napoletana = napoletana.copy(yeastPercentOverride = percent))
        PizzaStyle.TEGLIA -> copy(teglia = teglia.copy(yeastPercentOverride = percent))
    }

    override fun calculate(): DoughBreakdown = when (style) {
        PizzaStyle.NAPOLETANA -> NapoletanaCalculator.calculate(napoletana)
        PizzaStyle.TEGLIA -> TegliaCalculator.calculate(teglia)
    }

    override fun timeline(bakeAt: Instant): PrepTimeline = when (style) {
        PizzaStyle.NAPOLETANA -> PizzaTimeline.napoletana(napoletana, bakeAt)
        PizzaStyle.TEGLIA -> PizzaTimeline.teglia(teglia, bakeAt)
    }

    override val classicToppings: List<ToppingSet> get() = PizzaToppings.classics

    override val toppingScales: List<Double>
        get() = when (style) {
            PizzaStyle.NAPOLETANA -> List(napoletana.ballCount) { 1.0 }
            PizzaStyle.TEGLIA -> teglia.pans.map(PizzaToppings::scaleFor)
        }

    override fun toJson(): String = DoughConfigJson.encode(serializer(), this)

    companion object {
        /** Null if [text] is damaged or holds values that are no longer allowed. */
        fun fromJson(text: String): PizzaConfig? = DoughConfigJson.decode(serializer(), text)
    }
}
