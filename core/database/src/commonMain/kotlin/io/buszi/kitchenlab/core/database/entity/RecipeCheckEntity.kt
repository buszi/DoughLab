package io.buszi.kitchenlab.core.database.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey

/** An ingredient that is ticked off. Those that aren't have no row. */
@Entity(
    tableName = "recipe_check",
    primaryKeys = ["recipeId", "ingredientId"],
    foreignKeys = [
        ForeignKey(
            entity = RecipeEntity::class,
            parentColumns = ["id"],
            childColumns = ["recipeId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class RecipeCheckEntity(val recipeId: String, val ingredientId: String)
