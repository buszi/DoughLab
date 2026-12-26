package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.model.photo.DishPhoto
import io.buszi.kitchenlab.core.model.photo.DishPictures
import io.buszi.kitchenlab.core.model.photo.PhotoChange
import io.buszi.kitchenlab.core.model.photo.PhotoOwner
import kotlinx.coroutines.flow.Flow

/** Photos of bakes and planned recipes. Deleting one of those moves its photos to the trash too. */
interface PhotoRepository {
    /** In the order they were added. */
    fun observePhotos(owner: PhotoOwner): Flow<List<DishPhoto>>

    /** Of bakes, and of the plans they were started from. */
    fun observeBakePictures(): Flow<DishPictures>

    /** Of planned recipes, and of the recipes they were copied from. */
    fun observeRecipePictures(): Flow<DishPictures>

    /**
     * Adds photos copied with `PhotoFiles` after those it has. Does nothing if the owner has been deleted.
     *
     * @param photoIds those added before are left out, and those whose copy is gone.
     */
    suspend fun add(owner: PhotoOwner, photoIds: List<String>)

    /** Leaves the owner with these photos: [add]s the new ones and deletes those that are missing here. */
    suspend fun replace(owner: PhotoOwner, photoIds: List<String>)

    /**
     * A deleted photo goes to the trash, and if the user had picked it for something, the choice is left to the app again.
     * A bake that doesn't know its plan can't give it a picture.
     */
    suspend fun change(change: PhotoChange)

    /**
     * Deletes files that were copied over a day ago but never added, and forgets photos whose file is missing, as after
     * restoring a backup without them. Newer files may belong to a sheet that is still open.
     */
    suspend fun cleanUp()
}
