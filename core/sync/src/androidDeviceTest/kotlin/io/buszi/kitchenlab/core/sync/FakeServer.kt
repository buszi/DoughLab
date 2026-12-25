package io.buszi.kitchenlab.core.sync

import io.buszi.kitchenlab.core.syncmodel.DocumentChange
import io.buszi.kitchenlab.core.syncmodel.PushOutcome
import io.buszi.kitchenlab.core.syncmodel.PushRequest
import io.buszi.kitchenlab.core.syncmodel.PushResponse
import io.buszi.kitchenlab.core.syncmodel.PushResult
import io.buszi.kitchenlab.core.syncmodel.ServerStatus
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import java.io.IOException
import kotlinx.serialization.json.Json

/** Answers as the real server does, as far as the phone can tell. */
class FakeServer {
    var instanceId = "server-1"
    var revision = 0L
    val documents = mutableMapOf<Pair<String, String>, DocumentChange>()
    val requests = mutableListOf<PushRequest>()

    /** Kinds it has in a newer format. */
    val newerKinds = mutableSetOf<String>()
    var isOffline = false

    /** Which push, counted from 1, gets no answer although the server has saved it. */
    var lostAnswer: Int? = null
    var statusCode = HttpStatusCode.OK

    val engine = MockEngine { request ->
        when {
            isOffline -> throw IOException("No network")
            request.headers[HttpHeaders.Authorization] != "Bearer $KEY" -> respond("", HttpStatusCode.Unauthorized)
            statusCode != HttpStatusCode.OK -> respond("", statusCode)
            request.url.encodedPath == "/v1/status" -> json(Json.encodeToString(status()))
            else -> {
                val push = Json.decodeFromString<PushRequest>(request.body.toByteArray().decodeToString())
                requests += push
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

    private fun save(change: DocumentChange): PushResult {
        if (change.kind in newerKinds) return PushResult(change.kind, change.id, revision, PushOutcome.NEWER_FORMAT)
        val key = change.kind to change.id
        val current = documents[key]
        if (current != null && current.content == change.content) return PushResult(change.kind, change.id, current.baseRevision, PushOutcome.SAVED)
        revision++
        // Keeps the revision of the document in place of the one it was based on.
        documents[key] = change.copy(baseRevision = revision)
        return PushResult(change.kind, change.id, revision, PushOutcome.SAVED)
    }

    private fun status() = ServerStatus(instanceId, revision)

    private fun MockRequestHandleScope.json(text: String): HttpResponseData =
        respond(text, headers = headersOf(HttpHeaders.ContentType, "application/json"))

    companion object {
        const val KEY = "right key"
    }
}
