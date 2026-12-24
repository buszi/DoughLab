package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.model.photo.DishPhoto
import io.buszi.kitchenlab.core.model.photo.DishPictures
import io.buszi.kitchenlab.core.model.photo.PhotoOwner
import kotlinx.coroutines.flow.Flow

/** Photos of bakes and planned recipes. Deleting one of those deletes its photos too. */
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
     * @param photoIds those added before are left out.
     */
    suspend fun add(owner: PhotoOwner, photoIds: List<String>)

    /** Makes it the main photo of its bake or planned recipe. */
    suspend fun setMain(photoId: String)

    /** Makes it the picture of the plan or recipe. Does nothing for a bake that doesn't know its plan. */
    suspend fun setPicture(photoId: String)

    /** For good, with its file. If the user had picked it for something, the choice is left to the app again. */
    suspend fun delete(photoId: String)

    /**
     * Deletes files that were copied over a day ago but never added, and forgets photos whose file is missing, as after
     * restoring a backup without them. Newer files may belong to a sheet that is still open.
     */
    suspend fun cleanUp()
}
