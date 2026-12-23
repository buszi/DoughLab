package io.buszi.kitchenlab.feature.recipes.list.model

import kotlin.time.Instant

/** @property ingredientCount 0 if the recipe can't be read. */
internal data class PlannedRecipeCardUi(
    val id: String,
    val title: String,
    val plannedFor: Instant,
    val checkedCount: Int,
    val ingredientCount: Int,
)
