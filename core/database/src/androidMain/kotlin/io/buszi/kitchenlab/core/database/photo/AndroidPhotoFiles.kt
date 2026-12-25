package io.buszi.kitchenlab.core.database.photo

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import io.buszi.kitchenlab.core.model.photo.PhotoFiles
import java.io.File
import java.io.IOException
import kotlin.math.roundToInt
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import org.koin.core.annotation.Provided
import org.koin.core.annotation.Single

/** Its folder is left out of the cloud backup in `data_extraction_rules.xml`, so rename it in both. */
internal class AndroidPhotoFiles(private val context: Context) : PhotoFiles {

    private val folder = File(context.filesDir, "photos")
    private val mutableReceivedPaths = MutableStateFlow(emptySet<String>())
    override val receivedPaths = mutableReceivedPaths.asStateFlow()

    override suspend fun import(uri: String): String? = withContext(Dispatchers.IO) {
        val id = Uuid.random().toString()
        // Under another name until it is whole, in case Android ends the app meanwhile.
        val unfinished = File(folder, "$id$UNFINISHED")
        val source = Uri.parse(uri)
        try {
            // Turns the photo upright by itself.
            val bitmap = ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, source)) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val scale = MAX_SIDE.toDouble() / maxOf(info.size.width, info.size.height)
                if (scale < 1) decoder.setTargetSize((info.size.width * scale).roundToInt().coerceAtLeast(1), (info.size.height * scale).roundToInt().coerceAtLeast(1))
            }
            folder.mkdirs()
            // Writes only the picture, so none of the original's metadata.
            val isWritten = unfinished.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, QUALITY, it) }
            bitmap.recycle()
            id.takeIf { isWritten && unfinished.renameTo(File(pathOf(id))) }
        } catch (_: IOException) {
            null
        } catch (_: SecurityException) {
            // The permission to read it lasts only for a while.
            null
        } finally {
            unfinished.delete()
            // The camera's photo, taken for the app through its own provider. The user's gallery has another authority.
            if (source.authority == "${context.packageName}.photos") context.contentResolver.delete(source, null, null)
        }
    }

    override suspend fun read(photoId: String): ByteArray? = withContext(Dispatchers.IO) {
        try {
            File(pathOf(photoId)).readBytes()
        } catch (_: IOException) {
            null
        }
    }

    override suspend fun save(photoId: String, photo: ByteArray): Unit = withContext(Dispatchers.IO) {
        val unfinished = File(folder, "$photoId$UNFINISHED")
        try {
            folder.mkdirs()
            unfinished.writeBytes(photo)
            if (unfinished.renameTo(File(pathOf(photoId)))) mutableReceivedPaths.update { it + pathOf(photoId) }
        } catch (_: IOException) {
            // Whoever needs it finds it missing and tries again.
        } finally {
            unfinished.delete()
        }
    }

    override fun pathOf(photoId: String): String = File(folder, "$photoId$FINISHED").path

    override suspend fun delete(photoIds: Collection<String>) = withContext(Dispatchers.IO) {
        for (id in photoIds) File(pathOf(id)).delete()
    }

    override suspend fun savedAt(): Map<String, Instant>? = withContext(Dispatchers.IO) {
        folder.mkdirs()
        folder.listFiles { file -> file.name.endsWith(FINISHED) }
            ?.associate { it.name.removeSuffix(FINISHED) to Instant.fromEpochMilliseconds(it.lastModified()) }
    }

    private companion object {
        const val MAX_SIDE = 2048
        const val QUALITY = 88
        const val FINISHED = ".jpg"
        const val UNFINISHED = ".tmp"
    }
}

@Single
internal fun photoFiles(@Provided context: Context): PhotoFiles = AndroidPhotoFiles(context.applicationContext)
