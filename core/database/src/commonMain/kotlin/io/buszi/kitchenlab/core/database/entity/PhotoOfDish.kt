package io.buszi.kitchenlab.core.database.entity

import androidx.room3.Embedded

/**
 * A photo with what is needed to choose between photos.
 *
 * @property itemId of the bake or planned recipe.
 * @property sourceId of the plan or recipe it was made from, or null if a bake doesn't know it.
 * @property finishedAtEpochMillis null while the item isn't finished.
 */
data class PhotoOfDish(
    @Embedded val photo: PhotoEntity,
    val itemId: String,
    val sourceId: String?,
    val plannedForEpochMillis: Long,
    val finishedAtEpochMillis: Long?,
)
