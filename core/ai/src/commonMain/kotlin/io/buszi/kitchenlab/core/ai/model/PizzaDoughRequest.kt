package io.buszi.kitchenlab.core.ai.model

import io.buszi.kitchenlab.core.focaccia.FocacciaConfig
import io.buszi.kitchenlab.core.focaccia.FocacciaInput
import io.buszi.kitchenlab.core.math.dough.Biga
import io.buszi.kitchenlab.core.math.dough.DoughConfig
import io.buszi.kitchenlab.core.math.dough.PrefermentMode
import io.buszi.kitchenlab.core.pizza.config.PizzaConfig
import io.buszi.kitchenlab.core.pizza.config.PizzaStyle
import io.buszi.kitchenlab.core.pizza.napoletana.NapoletanaInput
import io.buszi.kitchenlab.core.pizza.teglia.TegliaInput
import kotlinx.serialization.Serializable

/**
 * A pizza or focaccia dough to calculate. Anything left out gets the calculator's default.
 *
 * @property style "napoletana" for dough balls, or "teglia" or "focaccia" for pans. Planner ids work too.
 * @property ballCount napoletana only, 1 to 20.
 * @property ballWeightGrams napoletana only, 180 to 350.
 * @property pans teglia and focaccia only, 1 to 10. Sizes can differ.
 * @property hydrationPercent water relative to flour: 55 to 75 for napoletana, 70 to 90 for teglia, 70 to 100 for focaccia.
 * @property prefermentMode napoletana only, "direct" or "biga".
 * @property bigaFlourPercent biga only: share of the flour that goes into the biga, 20 to 100.
 * @property fermentationHours from kneading to baking, up to 120. A biga ripens before this starts.
 */
@Serializable
data class PizzaDoughRequest(
    val style: String,
    val ballCount: Int? = null,
    val ballWeightGrams: Int? = null,
    val pans: List<PanRequest> = emptyList(),
    val hydrationPercent: Double? = null,
    val prefermentMode: String? = null,
    val bigaFlourPercent: Double? = null,
    val fermentationHours: Double? = null,
) {
    /** @throws IllegalArgumentException if a value is out of range or doesn't belong to the style. */
    internal fun toConfig(): DoughConfig {
        val name = style.trim()
        if (name.equals(FocacciaConfig.PLANNER_ID, ignoreCase = true)) return FocacciaConfig(focaccia())
        val style = PizzaStyle.entries.find { it.name.equals(name, ignoreCase = true) || it.plannerId == name }
        return when (requireNotNull(style) { "Style must be napoletana, teglia or focaccia, was $name" }) {
            PizzaStyle.NAPOLETANA -> PizzaConfig(style, napoletana = napoletana())
            PizzaStyle.TEGLIA -> PizzaConfig(style, teglia = teglia())
        }
    }

    private fun napoletana(): NapoletanaInput {
        require(pans.isEmpty()) { "Pans are only for teglia and focaccia" }
        val mode = prefermentMode?.trim()?.let { name ->
            requireNotNull(PrefermentMode.entries.find { it.name.equals(name, ignoreCase = true) }) {
                "Preferment mode must be direct or biga, was $name"
            }
        } ?: PrefermentMode.DIRECT
        require(bigaFlourPercent == null || mode == PrefermentMode.BIGA) { "Biga flour needs the biga preferment mode" }

        val defaults = NapoletanaInput(prefermentMode = mode)
        return defaults.copy(
            ballCount = ballCount ?: defaults.ballCount,
            ballWeightGrams = ballWeightGrams ?: defaults.ballWeightGrams,
            hydrationPercent = hydrationPercent ?: defaults.hydrationPercent,
            bigaFlourPercent = bigaFlourPercent ?: defaults.bigaFlourPercent,
            fermentation = defaults.fermentation.run { copy(totalHours = fermentationHours ?: totalHours) },
        )
    }

    private fun refuseNapoletanaValues() {
        require(ballCount == null && ballWeightGrams == null) { "Dough balls are only for napoletana" }
        require(prefermentMode == null && bigaFlourPercent == null) { "Preferments are only for napoletana" }
    }

    private fun focaccia(): FocacciaInput {
        refuseNapoletanaValues()
        val defaults = FocacciaInput()
        return defaults.copy(
            pans = pans.map { it.toPan() }.ifEmpty { defaults.pans },
            hydrationPercent = hydrationPercent ?: defaults.hydrationPercent,
            fermentation = defaults.fermentation.run { copy(totalHours = fermentationHours ?: totalHours) },
        )
    }

    private fun teglia(): TegliaInput {
        refuseNapoletanaValues()
        val defaults = TegliaInput()
        return defaults.copy(
            pans = pans.map { it.toPan() }.ifEmpty { defaults.pans },
            hydrationPercent = hydrationPercent ?: defaults.hydrationPercent,
            fermentation = defaults.fermentation.run { copy(totalHours = fermentationHours ?: totalHours) },
        )
    }
}
