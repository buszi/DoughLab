package io.buszi.kitchenlab.server.backup

import io.buszi.kitchenlab.server.document.DocumentStore
import io.buszi.kitchenlab.server.photo.PhotoKey
import io.buszi.kitchenlab.server.photo.PhotoStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.time.LocalDate
import java.time.ZoneId
import kotlin.time.Clock
import kotlin.time.toJavaInstant

/**
 * Copies all data once a day and keeps the last [KEPT_COPIES]. Deleting reaches the copies outside this computer too, so
 * anything old goes only after a new copy was made and checked.
 *
 * @param workFolder for files that aren't encrypted yet. Its content is deleted.
 */
class DailyCopy(
    private val documents: DocumentStore,
    private val photos: PhotoStore,
    private val copies: CopyFolder,
    private val workFolder: File,
    private val clock: Clock,
) {
    /**
     * Makes today's copy, unless there already is one that this key opens or there is nothing to copy. An empty server
     * would otherwise push out the copies it could be filled from.
     */
    suspend fun run(): DailyCopyResult? = withContext(Dispatchers.IO) {
        val today = LocalDate.ofInstant(clock.now().toJavaInstant(), ZoneId.systemDefault())
        val copy = copies.databaseOf(today)
        if ((copy.exists() && copies.isOpenable(copy)) || documents.isEmpty()) return@withContext null
        copies.deleteUnfinished()
        withWorkFolder(workFolder) {
            val snapshot = File(workFolder, "snapshot.db")
            documents.copyTo(snapshot)
            // The photos come first, so that a copy of the database never lacks one that the server had.
            val copiedPhotos = photos.all().count { copyPhoto(it) }
            copies.lockDatabase(snapshot, today, workFolder)
            snapshot.delete()
            DailyCopyResult(copy.name, copiedPhotos, deletedCopies = deleteOldDatabases(), deletedPhotos = deleteUnneededPhotos())
        }
    }

    /** @return false if it was copied before. A copy made with another key is made again. */
    private fun copyPhoto(photo: PhotoKey): Boolean {
        val copy = copies.photoOf(photo)
        if (copy.exists() && copies.isOpenable(copy)) return false
        val file = photos.find(photo.space, photo.id) ?: return false
        copies.lockPhoto(photo, file)
        return true
    }

    private fun deleteOldDatabases(): Int = copies.databases().drop(KEPT_COPIES).count { it.delete() }

    /** Deletes photos that the server no longer has and none of the copies needs. */
    private suspend fun deleteUnneededPhotos(): Int {
        val gone = copies.photos() - photos.all().toSet()
        if (gone.isEmpty()) return 0
        val needed = try {
            copies.databases().flatMapTo(mutableSetOf()) { photosIn(it) }
        } catch (_: CannotUnlockException) {
            // Nobody knows what a copy with an older key needs, so everything stays until it is replaced.
            return 0
        }
        return gone.count { it !in needed && copies.photoOf(it).delete() }
    }

    private suspend fun photosIn(copy: File): Set<PhotoKey> {
        val database = File(workFolder, copy.name.removeSuffix(".gz.age"))
        copies.unlockDatabase(copy, database, workFolder)
        return DocumentStore(database, clock).use { it.photos() }.also { database.delete() }
    }

    companion object {
        const val KEPT_COPIES = 7
    }
}
