package io.buszi.kitchenlab.feature.dough.overview

import androidx.compose.runtime.Composable
import io.buszi.kitchenlab.core.ui.format.gramsText
import io.buszi.kitchenlab.core.ui.home.HomeIngredientTexts

/** @property grams 0 when there is no amount. */
internal data class ToppingTexts(val grams: Double) : HomeIngredientTexts {
    override val amount: String
        @Composable get() = if (grams > 0) gramsText(grams) else ""
    override val note: String
        @Composable get() = ""
}
