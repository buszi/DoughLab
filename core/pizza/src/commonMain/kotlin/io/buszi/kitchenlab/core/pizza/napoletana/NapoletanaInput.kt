package io.buszi.kitchenlab.core.pizza.napoletana

import io.buszi.kitchenlab.core.math.dough.Biga
import io.buszi.kitchenlab.core.math.dough.PrefermentMode
import io.buszi.kitchenlab.core.math.yeast.FermentationProfile
import io.buszi.kitchenlab.core.math.yeast.YeastEstimator
import kotlinx.serialization.Serializable

/**
 * @property bigaFlourPercent share of total flour that goes into the biga; the rest is added fresh to the
 * final dough. Ignored for [PrefermentMode.DIRECT].
 * @property fermentation from mixing the dough to baking. Sets the yeast of a direct dough. A biga has
 * a fixed dose instead and ripens before this starts.
 * @property yeastPercentOverride fresh yeast, or null to calculate it. Relative to the flour it is
 * mixed with: all of it for a direct dough, only the biga's flour for a biga.
 */
@Serializable
data class NapoletanaInput(
    val ballCount: Int = 4,
    val ballWeightGrams: Int = 260,
    val hydrationPercent: Double = 65.0,
    val saltPercent: Double = 2.8,
    val prefermentMode: PrefermentMode = PrefermentMode.DIRECT,
    val bigaFlourPercent: Double = 100.0,
    val fermentation: FermentationProfile = defaultFermentation(prefermentMode),
    val yeastPercentOverride: Double? = null,
) {
    init {
        require(ballCount in BALL_COUNT) { "Ball count must be in $BALL_COUNT, was $ballCount" }
        require(ballWeightGrams in BALL_WEIGHT_GRAMS) { "Ball weight must be in $BALL_WEIGHT_GRAMS g, was $ballWeightGrams" }
        require(hydrationPercent in HYDRATION_PERCENT) { "Hydration must be in $HYDRATION_PERCENT %, was $hydrationPercent" }
        require(saltPercent in SALT_PERCENT) { "Salt must be in $SALT_PERCENT %, was $saltPercent" }
        require(bigaFlourPercent in BIGA_FLOUR_PERCENT) { "Biga flour must be in $BIGA_FLOUR_PERCENT %, was $bigaFlourPercent" }
        require(yeastPercentOverride == null || yeastPercentOverride in YeastEstimator.FRESH_PERCENT) {
            "Yeast must be in ${YeastEstimator.FRESH_PERCENT} %, was $yeastPercentOverride"
        }
    }

    /** A yeast dose means something else in a biga, and an untouched schedule should fit the new method. */
    fun withPreferment(mode: PrefermentMode): NapoletanaInput {
        if (mode == prefermentMode) return this
        val isUntouched = fermentation == defaultFermentation(prefermentMode)
        return copy(
            prefermentMode = mode,
            yeastPercentOverride = null,
            fermentation = if (isUntouched) defaultFermentation(mode) else fermentation,
        )
    }

    companion object {
        val BALL_COUNT = 1..20
        val BALL_WEIGHT_GRAMS = 180..350
        val HYDRATION_PERCENT = 55.0..75.0
        val SALT_PERCENT = 1.5..3.5
        val BIGA_FLOUR_PERCENT = 20.0..100.0

        /** A ripe biga goes straight to a same-day rise; a direct dough gets a night in the fridge. */
        fun defaultFermentation(mode: PrefermentMode): FermentationProfile = when (mode) {
            PrefermentMode.DIRECT -> FermentationProfile(totalHours = 24.0, firstRiseHours = 2.0, finalRiseHours = 4.0)
            PrefermentMode.BIGA -> FermentationProfile(totalHours = 4.0, firstRiseHours = 1.0, finalRiseHours = 3.0)
        }
    }
}
