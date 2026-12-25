package io.buszi.kitchenlab.core.model.photo

import kotlin.time.Instant
import kotlinx.coroutines.flow.StateFlow

/** The app's own copies of photos. A copy belongs to nothing until it is added through `PhotoRepository`. */
interface PhotoFiles {
    /**
     * Copies a photo: upright, scaled down if it is large, and without data such as the location.
     *
     * @param uri as given by the camera or the photo picker.
     * @return the id of the copy, or null if the photo can't be read or saved.
     */
    suspend fun import(uri: String): String?

    /** The copy as it is, or null if there is none. */
    suspend fun read(photoId: String): ByteArray?

    /** Saves a copy that was [read] on another phone. Does nothing if there is no space for it. */
    suspend fun save(photoId: String, photo: ByteArray)

    /** Where copies were [save]d since the app was started, so that what is on the screen can show them. */
    val receivedPaths: StateFlow<Set<String>>

    /** Where the copy is, whether or not it exists. */
    fun pathOf(photoId: String): String

    suspend fun delete(photoIds: Collection<String>)

    /** The ids of all copies and when they were made, or null if that can't be read. */
    suspend fun savedAt(): Map<String, Instant>?
}
