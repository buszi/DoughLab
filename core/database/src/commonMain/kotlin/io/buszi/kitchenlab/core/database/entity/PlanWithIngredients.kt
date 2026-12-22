package io.buszi.kitchenlab.core.database.entity

import androidx.room3.Embedded
import androidx.room3.Relation

/** [ingredients] come in no particular order; sort them by `sortOrder`. */
data class PlanWithIngredients(
    @Embedded val plan: SavedPlanEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["planId"])
    val ingredients: List<PlanIngredientEntity>,
)
