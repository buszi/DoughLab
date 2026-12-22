package io.buszi.kitchenlab.core.pizza.teglia

import io.buszi.kitchenlab.core.math.pan.Pan
import io.buszi.kitchenlab.core.math.pan.RectangularPan
import io.buszi.kitchenlab.core.math.yeast.FermentationProfile
import io.buszi.kitchenlab.core.math.yeast.YeastEstimator
import kotlinx.serialization.Serializable

/**
 * @property pans every pan to fill; sizes and shapes can differ. One dough is made for all of them.
 * @property surfaceFactor grams of dough per cm² of pan: lower is thin and crisp, higher is airy.
 * @property yeastPercentOverride fresh yeast relative to flour, or null to estimate it from
 * [fermentation].
 */
@Serializable
data class TegliaInput(
    val pans: List<Pan> = listOf(RectangularPan(lengthCm = 40.0, widthCm = 30.0)),
    val surfaceFactor: Double = 0.60,
    val hydrationPercent: Double = 80.0,
    val oilPercent: Double = 2.5,
    val saltPercent: Double = 2.5,
    val fermentation: FermentationProfile = FermentationProfile(totalHours = 24.0, firstRiseHours = 2.0, finalRiseHours = 4.0),
    val yeastPercentOverride: Double? = null,
) {
    init {
        require(pans.size in PAN_COUNT) { "Pan count must be in $PAN_COUNT, was ${pans.size}" }
        require(surfaceFactor in SURFACE_FACTOR) { "Surface factor must be in $SURFACE_FACTOR g/cm², was $surfaceFactor" }
        require(hydrationPercent in HYDRATION_PERCENT) { "Hydration must be in $HYDRATION_PERCENT %, was $hydrationPercent" }
        require(oilPercent in OIL_PERCENT) { "Olive oil must be in $OIL_PERCENT %, was $oilPercent" }
        require(saltPercent in SALT_PERCENT) { "Salt must be in $SALT_PERCENT %, was $saltPercent" }
        require(yeastPercentOverride == null || yeastPercentOverride in YeastEstimator.FRESH_PERCENT) {
            "Yeast must be in ${YeastEstimator.FRESH_PERCENT} %, was $yeastPercentOverride"
        }
    }

    val doughWeightGrams: Double get() = pans.sumOf(::doughWeightFor)

    /** How much of the risen dough to cut off for [pan]. */
    fun doughWeightFor(pan: Pan): Double = pan.areaCm2 * surfaceFactor

    companion object {
        val PAN_COUNT = 1..Pan.MAX_COUNT
        val SURFACE_FACTOR = 0.45..0.75
        val HYDRATION_PERCENT = 70.0..90.0
        val OIL_PERCENT = 0.0..5.0
        val SALT_PERCENT = 1.5..3.5
    }
}
