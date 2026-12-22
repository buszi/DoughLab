package io.buszi.kitchenlab.appfunction.model

import androidx.appfunctions.AppFunctionSerializable
import androidx.appfunctions.AppFunctionStringValueConstraint
import io.buszi.kitchenlab.core.ai.model.PizzaDoughRequest

/** What pizza or focaccia dough to make. Only the style is required. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class AppFunctionDoughRequest(
    /** "napoletana" for Neapolitan pizza from dough balls, "teglia" for Roman pizza baked in pans, or "focaccia" for soft focaccia baked in pans. */
    @property:AppFunctionStringValueConstraint(enumValues = ["napoletana", "teglia", "focaccia"])
    val style: String,
    /** The number of dough balls, from 1 to 20. One ball makes one pizza. Napoletana only. If null, 4. */
    val ballCount: Int? = null,
    /** The weight of one dough ball in grams, from 180 to 350. Napoletana only. If null, 260. */
    val ballWeightGrams: Int? = null,
    /** The pans to fill, from 1 to 10, one entry per pan. Sizes can differ. Teglia and focaccia only. If empty, one 40 x 30 cm pan. */
    val pans: List<AppFunctionPan> = emptyList(),
    /**
     * Water as a percentage of flour weight, such as 68.0. From 55 to 75 for napoletana, 65 if null.
     * From 70 to 90 for teglia and from 70 to 100 for focaccia, 80 if null.
     */
    val hydrationPercent: Double? = null,
    /**
     * "direct" to mix everything at once, or "biga" to ferment a stiff starter dough first. Napoletana only.
     * If null, direct.
     */
    @property:AppFunctionStringValueConstraint(enumValues = ["direct", "biga"])
    val prefermentMode: String? = null,
    /**
     * The percentage of all flour that goes into the biga, from 20 to 100. The rest is added fresh later.
     * Only with the biga preferment mode. If null, 100.
     */
    val bigaFlourPercent: Double? = null,
    /**
     * Hours from kneading the dough to baking, up to 120, including the time in the fridge. At least 6, 7 for
     * focaccia, or 4 with a biga, whose own 16 hours of ripening come on top. If null, 24, 48 for focaccia, or 4 with a biga.
     */
    val fermentationHours: Double? = null,
)

internal fun AppFunctionDoughRequest.toRequest() = PizzaDoughRequest(
    style = style,
    ballCount = ballCount,
    ballWeightGrams = ballWeightGrams,
    pans = pans.map { it.toRequest() },
    hydrationPercent = hydrationPercent,
    prefermentMode = prefermentMode,
    bigaFlourPercent = bigaFlourPercent,
    fermentationHours = fermentationHours,
)
