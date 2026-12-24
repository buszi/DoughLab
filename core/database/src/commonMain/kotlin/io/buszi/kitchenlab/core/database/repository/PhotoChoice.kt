package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.database.entity.PhotoEntity
import io.buszi.kitchenlab.core.database.entity.PhotoOfDish

/** The main photo of each item: the one the user picked, or else its first. Needs the photos in their order. */
internal fun List<PhotoOfDish>.mainPhotos(): Map<String, PhotoEntity> =
    groupBy { it.itemId }.mapValues { (_, photos) -> (photos.find { it.photo.isMain } ?: photos.first()).photo }

/**
 * The picture of each plan or recipe: the one the user picked, or else the main photo of the latest finished item that has
 * any, in the order of the archive.
 */
internal fun List<PhotoOfDish>.pictures(): Map<String, PhotoEntity> {
    val mainPhotos = mainPhotos()
    return filter { it.sourceId != null && it.finishedAtEpochMillis != null }
        .groupBy { it.sourceId!! }
        .mapValues { (_, photos) -> photos.find { it.photo.isPicture }?.photo ?: mainPhotos.getValue(photos.maxWith(byCookedAt).itemId) }
}

private val byCookedAt = compareBy<PhotoOfDish>({ minOf(it.plannedForEpochMillis, it.finishedAtEpochMillis!!) }, { it.finishedAtEpochMillis })
