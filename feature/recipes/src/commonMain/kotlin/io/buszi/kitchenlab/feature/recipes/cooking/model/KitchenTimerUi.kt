package io.buszi.kitchenlab.feature.recipes.cooking.model

/** @property remaining such as "4:05", or null while it rings. */
internal data class KitchenTimerUi(val id: Int, val title: String, val remaining: String?)
