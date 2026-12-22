package io.buszi.doughlab.core.planner.preview

import io.buszi.doughlab.core.math.dough.DoughBatch
import io.buszi.doughlab.core.math.dough.DoughFormula
import io.buszi.doughlab.core.math.dough.DoughTimeline
import io.buszi.doughlab.core.math.dough.EditableDoughConfig
import io.buszi.doughlab.core.math.dough.toIngredients
import io.buszi.doughlab.core.math.yeast.FermentationProfile
import io.buszi.doughlab.core.model.ingredient.IngredientItem
import io.buszi.doughlab.core.model.ingredient.IngredientRole
import kotlin.time.Instant

/** A dough of no particular category, for this module's previews and tests. */
internal data class PreviewDoughConfig(
    override val batch: DoughBatch = DoughBatch.Balls(count = 4, gramsPerBall = 260.0),
    override val usesBiga: Boolean = false,
    override val fermentation: FermentationProfile = FermentationProfile(totalHours = 24.0, firstRiseHours = 2.0, finalRiseHours = 4.0),
    override val yeastPercentOverride: Double? = null,
    override val bakeAt: Instant? = null,
) : EditableDoughConfig<PreviewDoughConfig> {
    override val plannerId = "preview"
    override val hydrationPercent = 65.0

    override fun calculate() = DoughFormula(
        hydrationPercent = hydrationPercent,
        saltPercent = 2.8,
        yeastPercent = yeastPercentOverride ?: 0.13,
        bigaFlourPercent = if (usesBiga) 80.0 else null,
    ).breakdown(
        totalWeightGrams = when (batch) {
            is DoughBatch.Balls -> batch.count * batch.gramsPerBall
            is DoughBatch.Pans -> batch.gramsPerPan.sum()
        },
    )

    override fun timeline(bakeAt: Instant) = when (batch) {
        is DoughBatch.Balls -> DoughTimeline.balls(fermentation, usesBiga, bakeAt)
        is DoughBatch.Pans -> DoughTimeline.pans(fermentation, bakeAt)
    }

    override fun ingredients() = calculate().total.toIngredients() +
        IngredientItem(id = "basil", nameKey = "Basil", amountGrams = 8.0, role = IngredientRole.TOPPING)

    override fun withFermentation(fermentation: FermentationProfile) = copy(fermentation = fermentation)

    override fun withYeastPercent(percent: Double?) = copy(yeastPercentOverride = percent)

    override fun withBakeAt(bakeAt: Instant) = copy(bakeAt = bakeAt)

    override fun toJson() = "preview"

    companion object {
        val twoPans = PreviewDoughConfig(batch = DoughBatch.Pans(listOf(720.0, 482.5)))
    }
}
