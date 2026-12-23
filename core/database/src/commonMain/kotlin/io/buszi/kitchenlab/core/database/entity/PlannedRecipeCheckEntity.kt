package io.buszi.kitchenlab.core.database.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey

/** An ingredient of a planned recipe that is ticked off. Those that aren't have no row. */
@Entity(
    tableName = "planned_recipe_check",
    primaryKeys = ["plannedRecipeId", "ingredientId"],
    foreignKeys = [
        ForeignKey(
            entity = PlannedRecipeEntity::class,
            parentColumns = ["id"],
            childColumns = ["plannedRecipeId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class PlannedRecipeCheckEntity(val plannedRecipeId: String, val ingredientId: String)
