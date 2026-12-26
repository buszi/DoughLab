package io.buszi.kitchenlab.server.photo

import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.jvm.javaio.copyTo
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** The photo files, in a folder for each space. A photo never changes once it is saved. */
class PhotoStore(private val folder: File) {

    /** Null if there is none. [id] must be a checked one. */
    fun find(space: String, id: String): File? = fileOf(space, id).takeIf { it.isFile }

    suspend fun ids(space: String): List<String> = withContext(Dispatchers.IO) { files(space).map { it.nameWithoutExtension } }

    /** The photos of all spaces, also of one whose key was removed. */
    suspend fun all(): List<PhotoKey> = withContext(Dispatchers.IO) {
        if (!folder.exists()) return@withContext emptyList()
        val spaces = folder.listFiles { file -> file.isDirectory } ?: throw IOException("Can't read $folder")
        spaces.flatMap { space ->
            files(space.name).map { PhotoKey(space.name, it.nameWithoutExtension) }
        }
    }

    /**
     * @param size what the sender announced, to notice a photo that didn't arrive whole.
     * @return false if it isn't whole or isn't a JPEG.
     */
    suspend fun save(space: String, id: String, size: Long?, photo: ByteReadChannel): Boolean = withContext(Dispatchers.IO) {
        val file = fileOf(space, id)
        file.parentFile.mkdirs()
        // Under another name until it is whole.
        val unfinished = File.createTempFile("photo", UNFINISHED, file.parentFile)
        try {
            unfinished.outputStream().use { output ->
                photo.copyTo(output)
                output.fd.sync()
            }
            val isWhole = (size == null || unfinished.length() == size) && unfinished.isJpeg()
            if (isWhole) Files.move(unfinished.toPath(), file.toPath(), StandardCopyOption.ATOMIC_MOVE)
            isWhole
        } finally {
            unfinished.delete()
        }
    }

    /** Where to write a photo that is known to be whole. */
    fun newFile(photo: PhotoKey): File = fileOf(photo.space, photo.id).also { it.parentFile.mkdirs() }

    suspend fun delete(photo: PhotoKey): Boolean = withContext(Dispatchers.IO) { fileOf(photo.space, photo.id).delete() }

    /** Deletes the photos that aren't in [idsToKeep], unless they came after [time]: their documents may still be on the way. */
    suspend fun deleteExcept(space: String, idsToKeep: Set<String>, time: Instant): Int = withContext(Dispatchers.IO) {
        val unused = files(space).filter { it.nameWithoutExtension !in idsToKeep }
        val leftovers = File(folder, space).listFiles { file -> file.name.endsWith(UNFINISHED) }.orEmpty().toList()
        (unused + leftovers).filter { it.lastModified() < time.toEpochMilliseconds() }.count { it.delete() }
    }

    private fun files(space: String): List<File> {
        val spaceFolder = File(folder, space)
        if (!spaceFolder.exists()) return emptyList()
        return spaceFolder.listFiles { file -> file.name.endsWith(FINISHED) }?.toList() ?: throw IOException("Can't read $spaceFolder")
    }

    private fun fileOf(space: String, id: String) = File(File(folder, space), "$id$FINISHED")

    private fun File.isJpeg() = inputStream().use { it.readNBytes(3) }.contentEquals(byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte()))

    private companion object {
        const val FINISHED = ".jpg"
        const val UNFINISHED = ".tmp"
    }
}
