package io.buszi.kitchenlab.core.database

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.media.ExifInterface
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import io.buszi.kitchenlab.core.database.photo.PhotoFiles
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test

class PhotoFilesTest : DatabaseTest() {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val source = File(context.cacheDir, "source.jpg")
    private val folder = File(context.filesDir, "photos")
    private val files get() = app.koin.get<PhotoFiles>()

    @Before
    @After
    fun deletePhotos() {
        folder.deleteRecursively()
        source.delete()
    }

    /** Red on the left and blue on the right, as the sensor saw it. */
    private fun writeSource(width: Int, height: Int) {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(Color.BLUE)
        android.graphics.Canvas(bitmap).drawRect(0f, 0f, width / 2f, height.toFloat(), android.graphics.Paint().apply { color = Color.RED })
        source.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 95, it) }
    }

    private suspend fun import(): File = File(files.pathOf(assertNotNull(files.import(Uri.fromFile(source).toString()))))

    @Test
    fun aCopyIsUprightScaledAndWithoutLocation() = runBlocking {
        writeSource(4000, 3000)
        ExifInterface(source.path).run {
            // The phone was held upright: the left side of the sensor is the top of the photo.
            setAttribute(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_ROTATE_90.toString())
            setAttribute(ExifInterface.TAG_GPS_LATITUDE, "52/1,13/1,0/1")
            setAttribute(ExifInterface.TAG_GPS_LATITUDE_REF, "N")
            setAttribute(ExifInterface.TAG_GPS_LONGITUDE, "21/1,0/1,0/1")
            setAttribute(ExifInterface.TAG_GPS_LONGITUDE_REF, "E")
            setAttribute(ExifInterface.TAG_MODEL, "Test phone")
            saveAttributes()
        }
        assertNotNull(ExifInterface(source.path).getAttribute(ExifInterface.TAG_GPS_LATITUDE))
        val original = source.readBytes()

        val copy = import()
        val bitmap = assertNotNull(BitmapFactory.decodeFile(copy.path))
        assertEquals(1536 to 2048, bitmap.width to bitmap.height)
        assertTrue(Color.red(bitmap.getPixel(768, 100)) > 200, "the top is red")
        assertTrue(Color.blue(bitmap.getPixel(768, 1900)) > 200, "the bottom is blue")
        val exif = ExifInterface(copy.path)
        for (tag in listOf(ExifInterface.TAG_GPS_LATITUDE, ExifInterface.TAG_GPS_LONGITUDE, ExifInterface.TAG_MODEL)) assertNull(exif.getAttribute(tag), tag)
        assertTrue(original.contentEquals(source.readBytes()), "the original is unchanged")
    }

    @Test
    fun aSmallPhotoKeepsItsSize() = runBlocking {
        writeSource(640, 480)
        val bitmap = assertNotNull(BitmapFactory.decodeFile(import().path))
        assertEquals(640 to 480, bitmap.width to bitmap.height)
    }

    @Test
    fun whatIsNoPhotoLeavesNothingBehind() = runBlocking {
        assertNull(files.import(Uri.fromFile(source).toString()))
        source.writeText("Not a photo")
        assertNull(files.import(Uri.fromFile(source).toString()))
        assertNull(files.import("content://missing/photo"))
        assertEquals(emptyList(), folder.list().orEmpty().toList())
    }
}
