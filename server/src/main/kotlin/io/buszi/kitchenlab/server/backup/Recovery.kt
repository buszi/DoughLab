package io.buszi.kitchenlab.server.backup

import io.buszi.kitchenlab.server.document.DocumentStore
import io.buszi.kitchenlab.server.photo.PhotoStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.time.LocalDate
import kotlin.time.Clock

/** Fills an empty server from the copies. The server must not be running. */
class Recovery(private val copies: CopyFolder, private val database: File, private val photoFolder: File, private val workFolder: File) {

    /**
     * Changes nothing if it fails.
     *
     * @param date of the copy to use, or null for the latest.
     * @throws IOException with a message for whoever runs the server.
     */
    suspend fun run(date: LocalDate?): RecoveryResult = withContext(Dispatchers.IO) {
        if (database.exists() || photoFolder.exists()) {
            throw IOException("The server already has data. Stop it and move ${database.name} and ${photoFolder.name} out of its data folder first")
        }
        val available = copies.databases()
        val copy = (if (date == null) available.firstOrNull() else available.find { it == copies.databaseOf(date) })
            ?: throw IOException("No such copy. There are: ${available.joinToString { it.name }.ifEmpty { "none" }}")
        withWorkFolder(workFolder) {
            val newDatabase = File(workFolder, "new.db")
            copies.unlockDatabase(copy, newDatabase, workFolder)
            val needed = DocumentStore(newDatabase, Clock.System).use { it.photos() }
            val newPhotoFolder = File(workFolder, "photos").apply { mkdirs() }
            val newPhotos = PhotoStore(newPhotoFolder)
            // The database matters most, so a missing or damaged photo doesn't stop it.
            val missing = needed.filterNot { photo ->
                try {
                    if (copies.photoOf(photo).exists()) copies.unlockPhoto(photo, newPhotos.newFile(photo))
                } catch (_: CannotUnlockException) {
                    newPhotos.newFile(photo).delete()
                }
                newPhotos.find(photo.space, photo.id) != null
            }
            // The database comes last: with it, the server is complete.
            Files.move(newPhotoFolder.toPath(), photoFolder.toPath())
            Files.move(newDatabase.toPath(), database.toPath())
            RecoveryResult(copy.name, photos = needed.size - missing.size, missingPhotos = missing.size)
        }
    }
}
