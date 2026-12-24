package io.buszi.kitchenlab.feature.home.shopping.model

import io.buszi.kitchenlab.core.ui.home.HomeShoppingUi

/** @property groups one for each bake or recipe, the next one first, with only what was still to buy when the list was opened. */
data class ShoppingUiState(val isLoading: Boolean = true, val groups: List<HomeShoppingUi> = emptyList())
