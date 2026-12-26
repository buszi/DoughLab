package io.buszi.kitchenlab.core.sync

import io.buszi.kitchenlab.core.syncmodel.DocumentChange
import io.buszi.kitchenlab.core.syncmodel.ItemKey
import io.buszi.kitchenlab.core.syncmodel.ItemKeys
import io.buszi.kitchenlab.core.syncmodel.PhotoList
import io.buszi.kitchenlab.core.syncmodel.PullResponse
import io.buszi.kitchenlab.core.syncmodel.PushOutcome
import io.buszi.kitchenlab.core.syncmodel.PushRequest
import io.buszi.kitchenlab.core.syncmodel.PushResponse
import io.buszi.kitchenlab.core.syncmodel.PushResult
import io.buszi.kitchenlab.core.syncmodel.ServerStatus
import io.buszi.kitchenlab.core.syncmodel.SyncDocument
import io.buszi.kitchenlab.core.syncmodel.TrashItem
import io.buszi.kitchenlab.core.syncmodel.TrashList
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import java.io.IOException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject

/** Answers as the real server does, as far as the phone can tell. */
class FakeServer {
    var instanceId = "server-1"
    var revision = 0L
    val documents = mutableMapOf<Pair<String, String>, DocumentChange>()
    val requests = mutableListOf<PushRequest>()

    val photos = mutableMapOf<String, ByteArray>()

    /** How many photos it takes and gives until the connection is lost. */
    var photosUntilLost = Int.MAX_VALUE

    /** What was deleted, by kind and id. Items deleted by one request have the same time. */
    val trash = mutableMapOf<Pair<String, String>, TrashItem>()

    /** Whether it is from before there was a trash. */
    var hasTrash = true
    var lastCopyDate: String? = null
    private var time = System.currentTimeMillis()

    /** Kinds it has in a newer format. */
    val newerKinds = mutableSetOf<String>()
    var isOffline = false

    /** Which push, counted from 1, gets no answer although the server has saved it. */
    var lostAnswer: Int? = null
    /** How many documents it gives at once. */
    var pageSize = 200
    var pageCount = 0

    /** Which page, counted from 1, never arrives. */
    var lostPage: Int? = null
    var statusCode = HttpStatusCode.OK

    val engine = MockEngine { request ->
        when {
            isOffline -> throw IOException("No network")
            request.headers[HttpHeaders.Authorization] != "Bearer $KEY" -> respond("", HttpStatusCode.Unauthorized)
            statusCode != HttpStatusCode.OK -> respond("", statusCode)
            request.url.encodedPath == "/v1/status" -> json(Json.encodeToString(status()))
            request.url.encodedPath == "/v1/photos" -> json(Json.encodeToString(PhotoList(photos.keys.toList())))
            request.url.encodedPath.startsWith("/v1/photos/") -> {
                if (photosUntilLost-- <= 0) throw IOException("Connection lost")
                val id = request.url.encodedPath.substringAfterLast('/')
                if (request.method == HttpMethod.Put) {
                    photos[id] = request.body.toByteArray()
                    respond("", HttpStatusCode.NoContent)
                } else {
                    photos[id]?.let { respond(it, headers = headersOf(HttpHeaders.ContentType, "image/jpeg")) } ?: respond("", HttpStatusCode.NotFound)
                }
            }
            request.url.encodedPath.startsWith("/v1/trash") -> {
                val keys = if (request.method == HttpMethod.Post) Json.decodeFromString<ItemKeys>(request.body.toByteArray().decodeToString()).items else emptyList()
                when {
                    !hasTrash -> respond("", HttpStatusCode.NotFound)
                    request.url.encodedPath == "/v1/trash" -> json(Json.encodeToString(TrashList(trashItems())))
                    request.url.encodedPath == "/v1/trash/restore" -> json(Json.encodeToString(ItemKeys(keys.flatMap(::restore).distinct())))
                    else -> {
                        for (item in keys.flatMap(::group)) {
                            trash.remove(item.kind to item.id)
                            photos.remove(item.id)
                        }
                        respond("", HttpStatusCode.NoContent)
                    }
                }
            }
            request.method == HttpMethod.Get -> {
                if (++pageCount == lostPage) throw IOException("Connection lost")
                json(Json.encodeToString(page(since = checkNotNull(request.url.parameters["since"]).toLong())))
            }
            else -> {
                val push = Json.decodeFromString<PushRequest>(request.body.toByteArray().decodeToString())
                requests += push
                time++
                val answer = PushResponse(results = push.changes.map(::save), status = status())
                if (requests.size == lostAnswer) throw IOException("Connection lost")
                json(Json.encodeToString(answer))
            }
        }
    }

    fun loseEverything(newInstanceId: String) {
        instanceId = newInstanceId
        revision = 0
        documents.clear()
        requests.clear()
    }

    /** What another device or someone with the server's API did. */
    fun change(kind: String, id: String, formatVersion: Int = 1, edit: (JsonObject) -> JsonObject?) {
        val current = documents.getValue(kind to id)
        save(current.copy(formatVersion = formatVersion, content = edit(checkNotNull(current.content).jsonObject)))
    }

    private fun trashItems(): List<TrashItem> = trash.values.filter { item -> trash.values.none { it.id == item.parentId && it.deletedAtEpochMillis == item.deletedAtEpochMillis } }
        .map { item -> item.copy(photoIds = trash.values.filter { it.parentId == item.id && it.deletedAtEpochMillis == item.deletedAtEpochMillis }.map { it.id }) }

    /** The item and its photos. */
    private fun group(key: ItemKey): List<TrashItem> {
        val item = trash[key.kind to key.id] ?: return emptyList()
        return listOf(item) + trash.values.filter { it.parentId == item.id }
    }

    private fun restore(key: ItemKey): List<ItemKey> {
        val item = trash[key.kind to key.id] ?: return emptyList()
        val parent = trash.values.find { it.id == item.parentId }
        val items = (listOfNotNull(parent) + item + trash.values.filter { it.deletedAtEpochMillis == item.deletedAtEpochMillis && it.parentId == item.id }).distinct()
        for (it in items) save(DocumentChange(it.kind, it.id, it.parentId, it.formatVersion, it.content, 0))
        return items.map { ItemKey(it.kind, it.id) }
    }

    private fun page(since: Long): PullResponse {
        val found = documents.values.filter { it.baseRevision > since }.sortedBy { it.baseRevision }
            .map { SyncDocument(it.kind, it.id, it.parentId, it.formatVersion, it.content, it.baseRevision, deviceId = "device") }
        return PullResponse(status(), found.take(pageSize), hasMore = found.size > pageSize)
    }

    private fun save(change: DocumentChange): PushResult {
        if (change.kind in newerKinds) return PushResult(change.kind, change.id, revision, PushOutcome.NEWER_FORMAT)
        val key = change.kind to change.id
        val current = documents[key]
        if (current != null && current.content == change.content && current.formatVersion == change.formatVersion) return PushResult(change.kind, change.id, current.baseRevision, PushOutcome.SAVED)
        if (change.content == null) {
            current?.content?.let { trash[key] = TrashItem(change.kind, change.id, current.parentId, current.formatVersion, it, time) }
        } else {
            trash.remove(key)
        }
        revision++
        // Keeps the revision of the document in place of the one it was based on.
        documents[key] = change.copy(baseRevision = revision)
        return PushResult(change.kind, change.id, revision, PushOutcome.SAVED)
    }

    private fun status() = ServerStatus(instanceId, revision, lastCopyDate)

    private fun MockRequestHandleScope.json(text: String): HttpResponseData =
        respond(text, headers = headersOf(HttpHeaders.ContentType, "application/json"))

    companion object {
        const val KEY = "right key"
    }
}
