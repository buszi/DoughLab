package io.buszi.kitchenlab.core.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable

/** Formats a [HomeIngredientUi] on Home as in its own section. */
@Immutable
interface HomeIngredientTexts {
    /** "500 g", or empty if there is none. */
    val amount: String
        @Composable get

    /** Empty if there is none. */
    val note: String
        @Composable get
}
