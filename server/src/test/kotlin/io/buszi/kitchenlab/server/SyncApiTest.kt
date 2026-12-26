package io.buszi.kitchenlab.server

import io.buszi.kitchenlab.core.syncmodel.DocumentChange
import io.buszi.kitchenlab.core.syncmodel.ItemKey
import io.buszi.kitchenlab.core.syncmodel.ItemKeys
import io.buszi.kitchenlab.core.syncmodel.PHOTO_KIND
import io.buszi.kitchenlab.core.syncmodel.PhotoList
import io.buszi.kitchenlab.core.syncmodel.PullResponse
import io.buszi.kitchenlab.core.syncmodel.PushOutcome
import io.buszi.kitchenlab.core.syncmodel.PushRequest
import io.buszi.kitchenlab.core.syncmodel.PushResponse
import io.buszi.kitchenlab.core.syncmodel.ServerStatus
import io.buszi.kitchenlab.core.syncmodel.TrashItem
import io.buszi.kitchenlab.core.syncmodel.TrashList
import io.buszi.kitchenlab.server.backup.CopyFolder
import io.buszi.kitchenlab.server.backup.CopyLock
import io.buszi.kitchenlab.server.backup.DailyCopy
import io.buszi.kitchenlab.server.config.SpaceKey
import io.buszi.kitchenlab.server.document.DocumentStore
import io.buszi.kitchenlab.server.photo.PhotoKey
import io.buszi.kitchenlab.server.photo.PhotoStore
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsBytes
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.testing.testApplication
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

class SyncApiTest {
    private val folder = createTempDirectory("kitchenlab").toFile()
    private val clock = TestClock()
    private val documents = DocumentStore(File(folder, "test.db"), clock)
    private val photos = PhotoStore(File(folder, "photos"))
    private val copyFolder = File(folder, "backups")
    private val cleanUp = CleanUp(documents, photos, setOf("app", "test"), clock)

    @AfterTest
    fun deleteFolder() {
        folder.deleteRecursively()
    }

    @Test
    fun needsTheRightKey() = test { client ->
        assertEquals(HttpStatusCode.OK, client.get("/health").status)
        for (path in listOf("/v1/status", "/v1/changes", "/v1/photos", "/v1/photos/p1", "/v1/trash")) {
            assertEquals(HttpStatusCode.Unauthorized, client.get(path).status, path)
            assertEquals(HttpStatusCode.Unauthorized, client.get(path) { bearerAuth("wrong") }.status, path)
        }
        assertEquals(HttpStatusCode.Unauthorized, client.put("/v1/photos/p1") { setBody(JPEG) }.status)
    }

    @Test
    fun keepsTheDataOfEachKeyApart() = test { client ->
        client.push(recipe("r1", "Bread"))
        client.putPhoto("p1", JPEG)
        val other = client.pull(key = TEST_KEY)
        assertEquals(emptyList(), other.documents)
        assertNotEquals(client.pull().status.instanceId, other.status.instanceId)
        assertEquals(HttpStatusCode.NotFound, client.get("/v1/photos/p1") { bearerAuth(TEST_KEY) }.status)
    }

    @Test
    fun givesEveryChangeARevisionAndPullsInPages() = test { client ->
        client.push(recipe("r1", "Bread"), recipe("r2", "Soup"), recipe("r3", "Cake"))
        client.push(recipe("r1", "Rye bread", base = 1))
        val first = client.pull(limit = 2)
        assertEquals(listOf("r2" to 2L, "r3" to 3L), first.documents.map { it.id to it.revision })
        assertEquals(true, first.hasMore)
        val second = client.pull(since = 3, limit = 2)
        assertEquals(listOf(title("Rye bread")), second.documents.map { it.content })
        assertEquals(false, second.hasMore)
        assertEquals(4, second.status.latestRevision)
    }

    @Test
    fun repeatedRequestChangesNothing() = test { client ->
        val change = recipe("r1", "Bread")
        client.push(change)
        val result = client.push(change).results.single()
        assertEquals(1L to PushOutcome.SAVED, result.revision to result.outcome)
        val deletion = change.copy(content = null, baseRevision = 1)
        client.push(deletion)
        assertEquals(2, client.push(deletion).status.latestRevision)
    }

    @Test
    fun noticesTwoDevicesChangingTheSameItem() = test { client ->
        client.push(recipe("r1", "Bread"))
        client.push(recipe("r1", "From the tablet", base = 1), device = "tablet")
        val result = client.push(recipe("r1", "From the phone", base = 1)).results.single()
        assertEquals(PushOutcome.SAVED_OVER_ANOTHER, result.outcome)
        val current = client.pull().documents.single()
        assertEquals(title("From the phone") to "phone", current.content to current.deviceId)
    }

    @Test
    fun refusesAnOlderFormat() = test { client ->
        client.push(recipe("r1", "Bread").copy(formatVersion = 2))
        for (content in listOf(title("Old"), null)) {
            val result = client.push(recipe("r1", "").copy(content = content, baseRevision = 1)).results.single()
            assertEquals(PushOutcome.NEWER_FORMAT, result.outcome)
        }
        assertEquals(title("Bread"), client.pull().documents.single().content)
    }

    @Test
    fun bringsBackAnItemWithThePhotosDeletedTogetherWithIt() = test { client ->
        val bake = DocumentChange("plan", "b1", null, 1, title("Pizza"), 0)
        client.push(bake, photo("p1"), photo("p2"))
        client.push(photo("p1").copy(content = null, baseRevision = 2))
        clock.time += 1.minutes
        client.push(bake.copy(content = null, baseRevision = 1), photo("p2").copy(parentId = null, content = null, baseRevision = 3))

        assertEquals("Pizza", documents.deletedItems().single { it.id == "b1" }.title)
        assertEquals(listOf("b1", "p2"), documents.restore("app", "b1"))
        assertEquals(emptyList(), documents.restore("app", "b1"))
        val restored = client.pull(since = 6).documents
        assertEquals(listOf("b1" to title("Pizza"), "p2" to title("p2")), restored.map { it.id to it.content })
    }

    @Test
    fun listsTheTrashWithPhotosUnderTheirItem() = test { client ->
        client.push(BAKE, photo("p1"), photo("p2"), recipe("r1", "Bread"), recipe("kept", "Soup"))
        client.delete(photo("p1"))
        client.delete(BAKE, photo("p2").copy(parentId = null))
        client.delete(recipe("r1", ""))
        val trash = client.trash()
        assertEquals(listOf("r1" to emptyList(), "b1" to listOf("p2"), "p1" to emptyList()), trash.map { it.id to it.photoIds })
        assertEquals(listOf(title("Bread"), title("Pizza"), title("p1")), trash.map { it.content })
        assertEquals("b1", trash.last().parentId)
        assertEquals(clock.time.toEpochMilliseconds(), trash.first().deletedAtEpochMillis)
        assertEquals(emptyList(), client.trash(TEST_KEY))
    }

    @Test
    fun bringsBackFromTheTrash() = test { client ->
        client.push(BAKE, photo("p1"), photo("p2"), photo("p3"), recipe("r1", "Bread"), recipe("r2", "Soup"))
        client.delete(photo("p1"))
        client.delete(photo("p3"))
        client.delete(BAKE, photo("p2"))
        client.delete(recipe("r1", ""))
        client.delete(recipe("r2", ""))
        assertEquals(listOf("r1"), client.restore(ItemKey("recipe", "r1")))
        assertEquals(emptyList(), client.restore(ItemKey("recipe", "r1")))
        assertEquals(emptyList(), client.restore(ItemKey("plan", "r2")))
        assertEquals(emptyList(), client.restore(ItemKey("recipe", "r2"), key = TEST_KEY))
        // A photo that was deleted before its bake needs the bake.
        assertEquals(listOf("b1", "p1", "p2"), client.restore(ItemKey(PHOTO_KIND, "p1")))
        assertEquals(listOf("r2", "p3"), client.trash().map { it.id })
        val current = client.pull().documents.associate { it.id to it.content }
        assertEquals(listOf(title("Bread"), title("Pizza"), title("p1"), title("p2")), listOf("r1", "b1", "p1", "p2").map(current::get))
    }

    @Test
    fun deletesForGoodOnlyWhatWasChosen() = test { client ->
        val ids = listOf("p1", "p2", "kept", "single")
        client.push(BAKE, photo("p1"), photo("p2"), photo("kept", parent = "b2"), photo("single", parent = "b2"), recipe("r1", "Old"), recipe("r2", "Soup"))
        client.push(recipe("r1", "Bread", base = 6))
        for (id in ids) client.putPhoto(id, JPEG)
        for (space in listOf("app", "test")) photos.newFile(PhotoKey(space, "p1")).writeBytes(JPEG)
        documents.push("test", PushRequest("phone", listOf(BAKE, BAKE.copy(content = null))))
        client.delete(photo("p1"))
        client.delete(BAKE, photo("p2"))
        client.delete(photo("single", parent = "b2"))
        client.delete(recipe("r1", ""))

        // r2 isn't deleted, so nothing happens to it.
        assertEquals(HttpStatusCode.NoContent, client.deleteForGood(ItemKey("plan", "b1"), ItemKey("recipe", "r1"), ItemKey("recipe", "r2")))
        assertEquals(listOf("single"), client.trash().map { it.id })
        assertEquals(listOf("b1"), client.trash(TEST_KEY).map { it.id })
        assertEquals(setOf("kept", "single"), photos.ids("app").toSet())
        assertEquals(listOf("p1"), photos.ids("test"))
        assertEquals(emptyList(), client.restore(ItemKey("plan", "b1"), ItemKey("recipe", "r1")))
        assertEquals(1, documents.photos().count { it.id == "single" })
        val current = client.pull().documents.associate { it.id to it.content }
        assertEquals(title("Soup"), current["r2"])
        // Other devices still learn of the deletion.
        assertEquals(setOf("b1", "p1", "p2", "single", "r1"), current.filterValues { it == null }.keys)
        assertEquals(HttpStatusCode.BadRequest, client.deleteForGood(ItemKey(PHOTO_KIND, "../p1")))
    }

    @Test
    fun saysWhenTheLastCopyWasMade() = test { client ->
        suspend fun lastCopyDate() = client.get("/v1/status") { bearerAuth(KEY) }.body<ServerStatus>().lastCopyDate
        // Not even a folder.
        assertEquals(null, lastCopyDate())
        client.push(recipe("r1", "Bread"))
        copyFolder.mkdirs()
        DailyCopy(documents, photos, CopyFolder(copyFolder, CopyLock(KEY)), File(folder, "copying"), clock).run()
        assertEquals("2026-12-25", lastCopyDate())
    }

    @Test
    fun savesOnlyWholePhotosAndNeverChangesThem() = test { client ->
        assertEquals(HttpStatusCode.BadRequest, client.putPhoto("p1", "not a photo".toByteArray()))
        assertEquals(HttpStatusCode.NoContent, client.putPhoto("p1", JPEG))
        assertEquals(HttpStatusCode.NoContent, client.putPhoto("p1", JPEG + 9))
        assertContentEquals(JPEG, client.get("/v1/photos/p1") { bearerAuth(KEY) }.bodyAsBytes())
        assertEquals(listOf("p1"), client.get("/v1/photos") { bearerAuth(KEY) }.body<PhotoList>().ids)
        assertEquals(HttpStatusCode.BadRequest, client.putPhoto("..%2Fp1", JPEG))
    }

    @Test
    fun forgetsOldVersionsAndDeletedPhotosAfter90Days() = test { client ->
        client.push(recipe("r1", "Bread"), photo("used"), photo("deleted"))
        for (id in listOf("used", "deleted", "unknown")) {
            client.putPhoto(id, JPEG)
            File(folder, "photos/app/$id.jpg").setLastModified(clock.time.toEpochMilliseconds())
        }
        client.push(recipe("r1", "").copy(content = null, baseRevision = 1), photo("deleted").copy(content = null, baseRevision = 3))

        clock.time += 89.days
        assertEquals(0 to 0, cleanUp.run())
        clock.time += 2.days
        assertEquals(2 to 2, cleanUp.run())
        assertEquals(listOf("used"), photos.ids("app"))
        assertEquals(emptyList(), documents.restore("app", "r1"))
        // Devices still learn that it was deleted.
        assertEquals(null, client.pull().documents.single { it.id == "r1" }.content)
    }

    @Test
    fun refusesWhatIsNotAnId() = test { client ->
        val status = client.post("/v1/changes") {
            bearerAuth(KEY)
            contentType(ContentType.Application.Json)
            setBody(PushRequest("phone", listOf(recipe("../r1", "Bread"))))
        }.status
        assertEquals(HttpStatusCode.BadRequest, status)
        assertEquals(HttpStatusCode.BadRequest, client.get("/v1/changes?since=x") { bearerAuth(KEY) }.status)
    }

    private fun test(block: suspend (HttpClient) -> Unit) = testApplication {
        application { syncApi(mapOf("app" to SpaceKey(KEY), "test" to SpaceKey(TEST_KEY)), documents, photos, CopyFolder(copyFolder, CopyLock(KEY))) }
        block(createClient { install(ContentNegotiation) { json() } })
    }

    private suspend fun HttpClient.push(vararg changes: DocumentChange, device: String = "phone"): PushResponse = post("/v1/changes") {
        bearerAuth(KEY)
        contentType(ContentType.Application.Json)
        setBody(PushRequest(device, changes.toList()))
    }.body()

    private suspend fun HttpClient.pull(since: Long = 0, limit: Int = 100, key: String = KEY): PullResponse =
        get("/v1/changes?since=$since&limit=$limit") { bearerAuth(key) }.body()

    /** In a request of its own, a minute after the last one. */
    private suspend fun HttpClient.delete(vararg changes: DocumentChange) {
        clock.time += 1.minutes
        push(*changes.map { it.copy(content = null) }.toTypedArray())
    }

    private suspend fun HttpClient.trash(key: String = KEY): List<TrashItem> = get("/v1/trash") { bearerAuth(key) }.body<TrashList>().items

    private suspend fun HttpClient.restore(vararg items: ItemKey, key: String = KEY): List<String> =
        postItems("restore", items.toList(), key).body<ItemKeys>().items.map { it.id }

    private suspend fun HttpClient.deleteForGood(vararg items: ItemKey): HttpStatusCode = postItems("delete", items.toList(), KEY).status

    private suspend fun HttpClient.postItems(action: String, items: List<ItemKey>, key: String) = post("/v1/trash/$action") {
        bearerAuth(key)
        contentType(ContentType.Application.Json)
        setBody(ItemKeys(items))
    }

    private suspend fun HttpClient.putPhoto(id: String, photo: ByteArray): HttpStatusCode = put("/v1/photos/$id") {
        bearerAuth(KEY)
        setBody(photo)
    }.status

    private fun recipe(id: String, title: String, base: Long = 0) = DocumentChange("recipe", id, null, 1, title(title), base)

    private fun photo(id: String, parent: String = "b1") = DocumentChange(PHOTO_KIND, id, parentId = parent, 1, title(id), 0)

    private fun title(title: String): JsonElement = buildJsonObject { put("title", JsonPrimitive(title)) }

    private companion object {
        val BAKE = DocumentChange("plan", "b1", null, 1, buildJsonObject { put("title", JsonPrimitive("Pizza")) }, 0)
        val KEY = "k".repeat(32)
        val TEST_KEY = "t".repeat(32)
        val JPEG = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 1, 2, 3)
    }
}
