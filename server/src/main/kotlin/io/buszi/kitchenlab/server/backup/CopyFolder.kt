package io.buszi.kitchenlab.server.backup

import io.buszi.kitchenlab.server.photo.PhotoKey
import java.io.File
import java.io.IOException
import java.time.LocalDate
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

/**
 * The folder with the encrypted copies: a database for each day, and every photo once, because photos never change.
 * Something outside the server may mirror it, deletions included.
 */
class CopyFolder(private val folder: File, private val lock: CopyLock) {

    fun databaseOf(date: LocalDate) = File(folder, "$DATABASE_START$date$DATABASE_END")

    /** The latest first. */
    fun databases(): List<File> = list(folder) { it.isFile && DATABASE.matches(it.name) }.sortedByDescending { it.name }

    /** Null if there is no copy, or if the folder can't be read, so that a problem with it never stops syncing. */
    fun latestDate(): LocalDate? = try {
        databases().firstOrNull()?.let { LocalDate.parse(it.name.removePrefix(DATABASE_START).removeSuffix(DATABASE_END)) }
    } catch (_: IOException) {
        null
    }

    fun photoOf(photo: PhotoKey) = File(File(photoFolder, photo.space), photo.id + PHOTO_END)

    fun photos(): List<PhotoKey> = photoFolders().flatMap { space ->
        list(space) { it.name.endsWith(PHOTO_END) }.map { PhotoKey(space.name, it.name.removeSuffix(PHOTO_END)) }
    }

    fun isOpenable(copy: File): Boolean = lock.opens(copy)

    fun lockPhoto(photo: PhotoKey, file: File) = lock.lock(file, photoOf(photo))

    fun unlockPhoto(photo: PhotoKey, target: File) = lock.unlock(photoOf(photo), target.outputStream())

    /** @param workFolder for what isn't encrypted yet, never in the folder with the copies. */
    fun lockDatabase(database: File, date: LocalDate, workFolder: File) {
        val compressed = File(workFolder, "compressed.gz")
        database.inputStream().use { input -> GZIPOutputStream(compressed.outputStream()).use(input::copyTo) }
        lock.lock(compressed, databaseOf(date))
    }

    fun unlockDatabase(copy: File, target: File, workFolder: File) {
        val compressed = File(workFolder, "compressed.gz")
        lock.unlock(copy, compressed.outputStream())
        GZIPInputStream(compressed.inputStream()).use { input -> target.outputStream().use(input::copyTo) }
        compressed.delete()
    }

    /** What was being written when the server stopped. */
    fun deleteUnfinished() {
        for (place in listOf(folder) + photoFolders()) list(place) { it.name.endsWith(CopyLock.UNFINISHED) }.forEach { it.delete() }
    }

    private val photoFolder get() = File(folder, "photos")

    private fun photoFolders(): List<File> = if (photoFolder.exists()) list(photoFolder) { it.isDirectory } else emptyList()

    /** Never takes a folder that can't be read for an empty one. */
    private fun list(place: File, filter: (File) -> Boolean): List<File> =
        place.listFiles(filter)?.toList() ?: throw IOException("Can't read $place")

    private companion object {
        const val DATABASE_START = "kitchenlab-"
        const val DATABASE_END = ".db.gz.age"
        const val PHOTO_END = ".jpg.age"
        val DATABASE = Regex("""kitchenlab-\d{4}-\d{2}-\d{2}\.db\.gz\.age""")
    }
}
