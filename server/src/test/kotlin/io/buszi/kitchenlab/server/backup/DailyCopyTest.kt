package io.buszi.kitchenlab.server.backup

import io.buszi.kitchenlab.core.syncmodel.DocumentChange
import io.buszi.kitchenlab.core.syncmodel.PHOTO_KIND
import io.buszi.kitchenlab.core.syncmodel.PushRequest
import io.buszi.kitchenlab.server.CleanUp
import io.buszi.kitchenlab.server.TestClock
import io.buszi.kitchenlab.server.document.DocumentStore
import io.buszi.kitchenlab.server.photo.PhotoKey
import io.buszi.kitchenlab.server.photo.PhotoStore
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import java.io.File
import java.io.IOException
import java.time.LocalDate
import kotlin.io.path.createTempDirectory
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days

class DailyCopyTest {
    private val folder = createTempDirectory("kitchenlab").toFile()
    private val copyFolder = File(folder, "backups").apply { mkdirs() }
    private val workFolder = File(folder, "copying")
    private val clock = TestClock()
    private val documents = DocumentStore(File(folder, "kitchenlab.db"), clock)
    private val photos = PhotoStore(File(folder, "photos"))

    @AfterTest
    fun deleteFolder() {
        folder.deleteRecursively()
    }

    @Test
    fun fillsAnEmptyServerWithTheSameDataAndPhotos() = runBlocking<Unit> {
        push(recipe("r1", "Bread"), photo("p1"), photo("p2"), space = "app")
        push(recipe("r1", "Soup"), photo("p1"), space = "test")
        push(recipe("r1", "Rye bread"), space = "app")
        push(photo("p2").copy(content = null), space = "app")
        val files = listOf(PhotoKey("app", "p1"), PhotoKey("app", "p2"), PhotoKey("test", "p1")).associateWith { save(it, size = 200_000) }
        assertEquals(DailyCopyResult("kitchenlab-2026-12-25.db.gz.age", 3, 0, 0), dailyCopy().run())
        // Nothing that isn't encrypted stays, and nothing readable is in the copies.
        assertFalse(workFolder.exists())
        assertTrue(copyFolder.walk().filter { it.isFile }.all { it.readText(Charsets.ISO_8859_1).startsWith("age-encryption.org/v1\n") })

        val target = File(folder, "recovered").apply { mkdirs() }
        assertEquals(RecoveryResult("kitchenlab-2026-12-25.db.gz.age", 3, 0), recovery(target).run(null))
        assertEquals(setOf("kitchenlab.db", "photos"), target.list()?.toSet())
        val recovered = DocumentStore(File(target, "kitchenlab.db"), clock)
        for (space in listOf("app", "test")) assertEquals(documents.pull(space, 0, 100), recovered.pull(space, 0, 100))
        assertEquals(documents.deletedItems(), recovered.deletedItems())
        assertEquals(listOf("p2"), recovered.restore("app", "p2"))
        for ((photo, bytes) in files) {
            assertContentEquals(bytes, PhotoStore(File(target, "photos")).find(photo.space, photo.id)?.readBytes())
        }
    }

    @Test
    fun fillsOnlyAnEmptyServerAndOnlyWithTheRightKey() = runBlocking<Unit> {
        push(recipe("r1", "Bread"), photo("p1"))
        dailyCopy().run()
        val target = File(folder, "recovered").apply { mkdirs() }
        assertFailsWith<CannotUnlockException> { recovery(target, OTHER_KEY).run(null) }
        assertFailsWith<IOException> { recovery(target).run(LocalDate.parse("2026-12-24")) }
        assertEquals(emptyList(), target.list()?.toList())
        // The file of p1 never reached the server, which doesn't stop the rest.
        assertEquals(1, recovery(target).run(LocalDate.parse("2026-12-25")).missingPhotos)
        assertFailsWith<IOException> { recovery(target).run(null) }
    }

    @Test
    fun keepsTheLast7AndCopiesOncePerDay() = runBlocking<Unit> {
        push(recipe("r1", "Bread"))
        repeat(9) {
            assertNotNull(dailyCopy().run())
            assertEquals(null, dailyCopy().run())
            clock.time += 1.days
        }
        assertEquals((27..31).map { "2026-12-$it" } + listOf("2027-01-01", "2027-01-02"), days())
    }

    @Test
    fun aFailedCopyDeletesNothing() = runBlocking<Unit> {
        push(recipe("r1", "Bread"))
        repeat(7) {
            dailyCopy().run()
            clock.time += 1.days
        }
        val before = days()
        // A file in the place of the folder for photos, so that copying fails halfway.
        save(PhotoKey("app", "p1"))
        val blocked = File(copyFolder, "photos/app").apply { parentFile.mkdirs() }
        blocked.writeText("")
        assertFailsWith<IOException> { dailyCopy().run() }
        assertEquals(before, days())
        assertFalse(workFolder.exists())
        blocked.delete()
        assertEquals(1, dailyCopy().run()?.deletedCopies)
    }

    @Test
    fun aPhotoStaysUntilNoCopyNeedsIt() = runBlocking<Unit> {
        push(recipe("r1", "Bread"), photo("used"), photo("deleted"))
        for (id in listOf("used", "deleted")) save(PhotoKey("app", id))
        push(photo("deleted").copy(content = null))
        val cleanUp = CleanUp(documents, photos, setOf("app"), clock)
        clock.time += 89.days
        dailyCopy().run()
        clock.time += 2.days
        assertEquals(1, cleanUp.run().second)
        repeat(6) {
            assertEquals(0, dailyCopy().run()?.deletedPhotos)
            clock.time += 1.days
        }
        val last = assertNotNull(dailyCopy().run())
        assertEquals(1 to 1, last.deletedCopies to last.deletedPhotos)
        assertEquals(listOf("used.jpg.age"), File(copyFolder, "photos/app").list()?.toList())
    }

    @Test
    fun makesEverythingAgainAfterTheKeyChanged() = runBlocking<Unit> {
        push(recipe("r1", "Bread"), photo("p1"))
        save(PhotoKey("app", "p1"))
        dailyCopy().run()
        clock.time += 1.days
        dailyCopy().run()
        assertEquals(1, dailyCopy(OTHER_KEY).run()?.copiedPhotos)
        assertEquals(null, dailyCopy(OTHER_KEY).run())
        // The older one stays, locked with the older key.
        assertEquals(listOf("2026-12-25", "2026-12-26"), days())
        assertEquals(1, recovery(File(folder, "recovered").apply { mkdirs() }, OTHER_KEY).run(null).photos)
    }

    @Test
    fun anEmptyServerNeverReplacesCopies() = runBlocking<Unit> {
        assertEquals(null, dailyCopy().run())
        assertEquals(emptyList(), copyFolder.list()?.toList())
    }

    private fun dailyCopy(key: String = KEY) = DailyCopy(documents, photos, CopyFolder(copyFolder, CopyLock(key)), workFolder, clock)

    private fun recovery(target: File, key: String = KEY) =
        Recovery(CopyFolder(copyFolder, CopyLock(key)), File(target, "kitchenlab.db"), File(target, "photos"), File(target, "copying"))

    private fun days() = copyFolder.listFiles { file -> file.isFile }.orEmpty().map { it.name.removePrefix("kitchenlab-").removeSuffix(".db.gz.age") }.sorted()

    private suspend fun push(vararg changes: DocumentChange, space: String = "app") = documents.push(space, PushRequest("phone", changes.toList()))

    private fun save(photo: PhotoKey, size: Int = 100): ByteArray = Random(photo.hashCode()).nextBytes(size).also {
        photos.newFile(photo).writeBytes(it)
        photos.newFile(photo).setLastModified(clock.time.toEpochMilliseconds())
    }

    private fun recipe(id: String, title: String) = DocumentChange("recipe", id, null, 1, buildJsonObject { put("title", JsonPrimitive(title)) }, 0)

    private fun photo(id: String) = DocumentChange(PHOTO_KIND, id, "r1", 1, buildJsonObject { put("sortOrder", JsonPrimitive(0)) }, 0)

    private companion object {
        val KEY = "k".repeat(32)
        val OTHER_KEY = "o".repeat(32)
    }
}
