package io.buszi.kitchenlab.core.database.entity

import androidx.room3.Embedded
import androidx.room3.Junction
import androidx.room3.Relation

data class RecipeWithTags(
    @Embedded val recipe: RecipeEntity,
    @Relation(
        parentColumns = ["id"],
        entityColumns = ["id"],
        associateBy = Junction(RecipeTagEntity::class, parentColumns = ["recipeId"], entityColumns = ["tagId"]),
    )
    val tags: List<TagEntity>,
)
