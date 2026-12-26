package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.database.dao.PhotoDao
import io.buszi.kitchenlab.core.database.dao.TrashDao
import io.buszi.kitchenlab.core.database.entity.PhotoOfDish
import io.buszi.kitchenlab.core.database.sync.SyncKind
import io.buszi.kitchenlab.core.database.trash.TrashBin
import io.buszi.kitchenlab.core.model.photo.DishPhoto
import io.buszi.kitchenlab.core.model.photo.DishPictures
import io.buszi.kitchenlab.core.model.photo.PhotoChange
import io.buszi.kitchenlab.core.model.photo.PhotoFiles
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
    private val trashDao: TrashDao,
    private val trash: TrashBin,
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

    override suspend fun add(owner: PhotoOwner, photoIds: List<String>) {
        if (photoIds.isEmpty()) return
        val copies = files.savedAt()?.keys
        val existing = if (copies == null) photoIds else photoIds.filter { it in copies }
        when (owner) {
            is PhotoOwner.Bake -> dao.addToBake(owner.id, existing)
            is PhotoOwner.PlannedRecipe -> dao.addToPlannedRecipe(owner.id, existing)
        }
    }

    override suspend fun replace(owner: PhotoOwner, photoIds: List<String>) {
        for (photoId in dao.idsOf(owner.id) - photoIds.toSet()) delete(photoId)
        add(owner, photoIds)
    }

    override suspend fun change(change: PhotoChange) = when (change) {
        is PhotoChange.MakeMain -> dao.setMain(change.photoId)
        is PhotoChange.MakePicture -> dao.setPicture(change.photoId)
        is PhotoChange.Delete -> delete(change.photoId)
    }

    private suspend fun delete(photoId: String) = trash.move(SyncKind.PHOTO, photoId)

    override suspend fun cleanUp() {
        // The rows first: a photo added in between then has a file, but no row here, and is too new to be deleted.
        val added = dao.ids().toSet()
        val inTrash = trashDao.photoIds().toSet()
        val savedAt = files.savedAt() ?: return
        for (photoId in added - savedAt.keys) dao.deleteIfNotSynced(photoId)
        val oldest = clock.now() - 1.days
        files.delete(savedAt.filter { (photoId, at) -> photoId !in added && photoId !in inTrash && at < oldest }.keys)
    }
}
