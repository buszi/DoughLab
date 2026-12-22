package io.buszi.doughlab.core.pizza.dough

/** Splits a target dough weight into ingredients. Percentages are relative to total flour. */
internal data class DoughFormula(
    val hydrationPercent: Double,
    val saltPercent: Double,
    val yeastPercent: Double,
    val bigaFlourPercent: Double?,
    val oilPercent: Double = 0.0,
) {
    fun breakdown(totalWeightGrams: Double): DoughBreakdown {
        val percentSum = 100.0 + hydrationPercent + saltPercent + yeastPercent + oilPercent
        val flour = totalWeightGrams / percentSum * 100.0
        val total = DoughPortion(
            flourGrams = flour,
            waterGrams = flour * hydrationPercent / 100.0,
            saltGrams = flour * saltPercent / 100.0,
            yeastGrams = flour * yeastPercent / 100.0,
            oilGrams = flour * oilPercent / 100.0,
        )
        if (bigaFlourPercent == null) return DoughBreakdown(total, biga = null, finalDough = total)

        val bigaFlour = flour * bigaFlourPercent / 100.0
        val biga = DoughPortion(
            flourGrams = bigaFlour,
            waterGrams = bigaFlour * Biga.HYDRATION_PERCENT / 100.0,
            saltGrams = 0.0,
            yeastGrams = total.yeastGrams,
        )
        val finalDough = DoughPortion(
            // A 100% biga can leave a tiny negative remainder from rounding.
            flourGrams = (total.flourGrams - biga.flourGrams).coerceAtLeast(0.0),
            waterGrams = total.waterGrams - biga.waterGrams,
            saltGrams = total.saltGrams,
            yeastGrams = 0.0,
            oilGrams = total.oilGrams,
        )
        return DoughBreakdown(total, biga, finalDough)
    }
}
