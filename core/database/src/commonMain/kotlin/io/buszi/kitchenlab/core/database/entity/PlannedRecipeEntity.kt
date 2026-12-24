package io.buszi.kitchenlab.core.database.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * A copy of a recipe planned for a date.
 *
 * @property recipeId where it was copied from. That recipe may have been changed or deleted since, so it isn't a foreign key.
 * @property title the same as in [contentJson], and still there if that can't be read.
 * @property contentJson the whole `Recipe`, unscaled.
 * @property sizeJson the `ChosenSize` to scale it to.
 * @property finishedAtEpochMillis null while it is planned. After that it is only kept for the archive.
 * @property cookingStep index of the step last shown while cooking, counted through all sections.
 */
@Entity(tableName = "planned_recipe")
data class PlannedRecipeEntity(
    @PrimaryKey val id: String,
    val recipeId: String,
    val title: String,
    val contentJson: String,
    val sizeJson: String,
    val plannedForEpochMillis: Long,
    val createdAtEpochMillis: Long,
    val finishedAtEpochMillis: Long? = null,
    val rating: Int? = null,
    @ColumnInfo(defaultValue = "") val note: String = "",
    @ColumnInfo(defaultValue = "0") val cookingStep: Int = 0,
)
