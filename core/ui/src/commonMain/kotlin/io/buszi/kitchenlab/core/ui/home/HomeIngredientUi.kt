package io.buszi.kitchenlab.core.ui.home

import androidx.compose.runtime.Immutable
import org.jetbrains.compose.resources.DrawableResource

/**
 * An ingredient in the planned size.
 *
 * @property id only unique within its [HomeShoppingUi].
 * @property icon what kind of ingredient it is, or null if its section doesn't show that.
 */
@Immutable
data class HomeIngredientUi(
    val id: String,
    val name: String,
    val isChecked: Boolean,
    val texts: HomeIngredientTexts,
    val icon: DrawableResource? = null,
)
