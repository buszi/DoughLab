package io.buszi.kitchenlab.core.database.entity

import androidx.room3.Embedded

data class PlanWithProgress(
    @Embedded val plan: SavedPlanEntity,
    val ingredientCount: Int,
    val checkedCount: Int,
)
