package io.buszi.kitchenlab.core.database.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * A recipe written by the user.
 *
 * @property title the same as in [contentJson], and still there if that can't be read.
 * @property contentJson the whole `Recipe`.
 */
@Entity(tableName = "recipe")
data class RecipeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val contentJson: String,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
)
