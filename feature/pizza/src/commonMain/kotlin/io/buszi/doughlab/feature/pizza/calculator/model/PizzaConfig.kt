package io.buszi.doughlab.feature.pizza.calculator.model

import io.buszi.doughlab.core.math.timeline.PrepTimeline
import io.buszi.doughlab.core.model.ingredient.IngredientItem
import io.buszi.doughlab.core.pizza.dough.DoughBreakdown
import io.buszi.doughlab.core.pizza.dough.PrefermentMode
import io.buszi.doughlab.core.pizza.ingredient.PizzaIngredients
import io.buszi.doughlab.core.pizza.napoletana.NapoletanaCalculator
import io.buszi.doughlab.core.pizza.napoletana.NapoletanaInput
import io.buszi.doughlab.core.pizza.teglia.TegliaCalculator
import io.buszi.doughlab.core.pizza.teglia.TegliaInput
import io.buszi.doughlab.core.pizza.timeline.PizzaTimeline
import io.buszi.doughlab.core.pizza.yeast.FermentationProfile
import io.buszi.doughlab.feature.pizza.planner.NapoletanaPlannerDescriptor
import io.buszi.doughlab.feature.pizza.planner.TegliaPlannerDescriptor
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.time.Instant

/**
 * Everything the user can set in the calculator. Both styles keep their inputs, so switching back and
 * forth loses nothing.
 *
 * @property bakeAt null until the user picks a time.
 */
@Serializable
data class PizzaConfig(
    val style: PizzaStyle,
    val napoletana: NapoletanaInput = NapoletanaInput(),
    val teglia: TegliaInput = TegliaInput(),
    val bakeAt: Instant? = null,
) {
    val fermentation: FermentationProfile
        get() = when (style) {
            PizzaStyle.NAPOLETANA -> napoletana.fermentation
            PizzaStyle.TEGLIA -> teglia.fermentation
        }

    val yeastPercentOverride: Double?
        get() = when (style) {
            PizzaStyle.NAPOLETANA -> napoletana.yeastPercentOverride
            PizzaStyle.TEGLIA -> teglia.yeastPercentOverride
        }

    val usesBiga: Boolean get() = style == PizzaStyle.NAPOLETANA && napoletana.prefermentMode == PrefermentMode.BIGA

    val hydrationPercent: Double
        get() = when (style) {
            PizzaStyle.NAPOLETANA -> napoletana.hydrationPercent
            PizzaStyle.TEGLIA -> teglia.hydrationPercent
        }

    val plannerId: String
        get() = when (style) {
            PizzaStyle.NAPOLETANA -> NapoletanaPlannerDescriptor.ID
            PizzaStyle.TEGLIA -> TegliaPlannerDescriptor.ID
        }

    fun withFermentation(fermentation: FermentationProfile): PizzaConfig = when (style) {
        PizzaStyle.NAPOLETANA -> copy(napoletana = napoletana.copy(fermentation = fermentation))
        PizzaStyle.TEGLIA -> copy(teglia = teglia.copy(fermentation = fermentation))
    }

    fun withYeastPercent(percent: Double?): PizzaConfig = when (style) {
        PizzaStyle.NAPOLETANA -> copy(napoletana = napoletana.copy(yeastPercentOverride = percent))
        PizzaStyle.TEGLIA -> copy(teglia = teglia.copy(yeastPercentOverride = percent))
    }

    fun calculate(): DoughBreakdown = when (style) {
        PizzaStyle.NAPOLETANA -> NapoletanaCalculator.calculate(napoletana)
        PizzaStyle.TEGLIA -> TegliaCalculator.calculate(teglia)
    }

    fun timeline(bakeAt: Instant): PrepTimeline = when (style) {
        PizzaStyle.NAPOLETANA -> PizzaTimeline.napoletana(napoletana, bakeAt)
        PizzaStyle.TEGLIA -> PizzaTimeline.teglia(teglia, bakeAt)
    }

    fun ingredients(): List<IngredientItem> = when (style) {
        PizzaStyle.NAPOLETANA -> PizzaIngredients.napoletana(napoletana)
        PizzaStyle.TEGLIA -> PizzaIngredients.teglia(teglia)
    }

    fun toJson(): String = json.encodeToString(serializer(), this)

    companion object {
        /** Defaults are written out, so that changing them later doesn't change saved plans. */
        private val json = Json {
            encodeDefaults = true
            ignoreUnknownKeys = true
        }

        /** Null if [text] is damaged or holds values that are no longer allowed. */
        fun fromJson(text: String): PizzaConfig? = try {
            json.decodeFromString(serializer(), text)
        } catch (_: IllegalArgumentException) {
            null
        }
    }
}
