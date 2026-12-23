package io.buszi.kitchenlab.core.database.entity

import androidx.room3.Embedded
import androidx.room3.Relation

data class PlannedRecipeWithChecks(
    @Embedded val planned: PlannedRecipeEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["plannedRecipeId"])
    val checks: List<PlannedRecipeCheckEntity>,
)
