package io.buszi.kitchenlab.core.database.photo

import kotlin.time.Instant

/** The app's own copies of photos. A copy belongs to nothing until it is added through `PhotoRepository`. */
interface PhotoFiles {
    /**
     * Copies a photo: upright, scaled down if it is large, and without data such as the location.
     *
     * @param uri as given by the camera or the photo picker.
     * @return the id of the copy, or null if the photo can't be read or saved.
     */
    suspend fun import(uri: String): String?

    /** Where the copy is, whether or not it exists. */
    fun pathOf(photoId: String): String

    suspend fun delete(photoIds: Collection<String>)

    /** The ids of all copies and when they were made, or null if that can't be read. */
    suspend fun savedAt(): Map<String, Instant>?
}
