package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.database.dao.PhotoDao
import io.buszi.kitchenlab.core.database.entity.PhotoOfDish
import io.buszi.kitchenlab.core.database.photo.PhotoFiles
import io.buszi.kitchenlab.core.model.photo.DishPhoto
import io.buszi.kitchenlab.core.model.photo.DishPictures
import io.buszi.kitchenlab.core.model.photo.PhotoOwner
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Single

@Single(binds = [PhotoRepository::class])
internal class RoomPhotoRepository(
    private val dao: PhotoDao,
    private val files: PhotoFiles,
    private val clock: Clock,
) : PhotoRepository {

    override fun observePhotos(owner: PhotoOwner): Flow<List<DishPhoto>> {
        val all = when (owner) {
            is PhotoOwner.Bake -> dao.observeOfBakes()
            is PhotoOwner.PlannedRecipe -> dao.observeOfPlannedRecipes()
        }
        return all.map { photos ->
            val main = photos.mainPhotos()[owner.id]
            val pictures = photos.pictures()
            photos.filter { it.itemId == owner.id }.map { (photo, _, sourceId) ->
                DishPhoto(photo.id, files.pathOf(photo.id), isMain = photo.id == main?.id, isPicture = photo.id == pictures[sourceId]?.id)
            }
        }.distinctUntilChanged()
    }

    override fun observeBakePictures(): Flow<DishPictures> = dao.observeOfBakes().map { it.toPictures() }.distinctUntilChanged()

    override fun observeRecipePictures(): Flow<DishPictures> = dao.observeOfPlannedRecipes().map { it.toPictures() }.distinctUntilChanged()

    private fun List<PhotoOfDish>.toPictures() = DishPictures(
        ofItems = mainPhotos().mapValues { (_, photo) -> files.pathOf(photo.id) },
        ofSources = pictures().mapValues { (_, photo) -> files.pathOf(photo.id) },
    )

    override suspend fun add(owner: PhotoOwner, photoIds: List<String>) = when (owner) {
        is PhotoOwner.Bake -> dao.addToBake(owner.id, photoIds)
        is PhotoOwner.PlannedRecipe -> dao.addToPlannedRecipe(owner.id, photoIds)
    }

    override suspend fun setMain(photoId: String) = dao.setMain(photoId)

    override suspend fun setPicture(photoId: String) = dao.setPicture(photoId)

    override suspend fun delete(photoId: String) {
        dao.delete(photoId)
        files.delete(listOf(photoId))
    }

    override suspend fun cleanUp() {
        // The rows first: a photo added in between then has a file, but no row here, and is too new to be deleted.
        val added = dao.ids().toSet()
        val savedAt = files.savedAt() ?: return
        for (photoId in added - savedAt.keys) dao.delete(photoId)
        val oldest = clock.now() - 1.days
        files.delete(savedAt.filter { (photoId, at) -> photoId !in added && at < oldest }.keys)
    }
}
