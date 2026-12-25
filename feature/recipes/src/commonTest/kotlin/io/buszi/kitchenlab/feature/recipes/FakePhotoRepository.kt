package io.buszi.kitchenlab.feature.recipes

import io.buszi.kitchenlab.core.database.repository.PhotoRepository
import io.buszi.kitchenlab.core.model.photo.DishPhoto
import io.buszi.kitchenlab.core.model.photo.DishPictures
import io.buszi.kitchenlab.core.model.photo.PhotoChange
import io.buszi.kitchenlab.core.model.photo.PhotoOwner
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * Keeps the ids of photos in memory. The first one of an item is its main photo. [sourcePictures] are set by the
 * test, and [changes] are only remembered.
 */
class FakePhotoRepository : PhotoRepository {
    val photos = MutableStateFlow(emptyMap<PhotoOwner, List<String>>())
    val sourcePictures = MutableStateFlow(emptyMap<String, String>())
    val changes = mutableListOf<PhotoChange>()

    override fun observePhotos(owner: PhotoOwner): Flow<List<DishPhoto>> = photos.map { all ->
        all[owner].orEmpty().mapIndexed { index, id -> DishPhoto(id, "$id.jpg", isMain = index == 0, isPicture = false) }
    }

    override fun observeBakePictures(): Flow<DishPictures> = observePictures()

    override fun observeRecipePictures(): Flow<DishPictures> = observePictures()

    private fun observePictures() = combine(photos, sourcePictures) { all, sources ->
        DishPictures(ofItems = all.filterValues { it.isNotEmpty() }.map { (owner, ids) -> owner.id to "${ids.first()}.jpg" }.toMap(), ofSources = sources)
    }

    override suspend fun add(owner: PhotoOwner, photoIds: List<String>) = photos.update { it + (owner to it[owner].orEmpty() + photoIds) }

    override suspend fun replace(owner: PhotoOwner, photoIds: List<String>) = photos.update { it + (owner to photoIds) }

    override suspend fun change(change: PhotoChange) {
        changes += change
    }

    override suspend fun cleanUp() = Unit
}
