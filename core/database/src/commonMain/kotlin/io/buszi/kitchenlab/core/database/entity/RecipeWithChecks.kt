package io.buszi.kitchenlab.core.database.entity

import androidx.room3.Embedded
import androidx.room3.Relation

data class RecipeWithChecks(
    @Embedded val recipe: RecipeEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["recipeId"])
    val checks: List<RecipeCheckEntity>,
)
