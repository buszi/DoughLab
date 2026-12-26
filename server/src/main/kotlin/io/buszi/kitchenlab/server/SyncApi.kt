package io.buszi.kitchenlab.server

import io.buszi.kitchenlab.core.syncmodel.ItemKey
import io.buszi.kitchenlab.core.syncmodel.ItemKeys
import io.buszi.kitchenlab.core.syncmodel.PhotoList
import io.buszi.kitchenlab.core.syncmodel.PushRequest
import io.buszi.kitchenlab.core.syncmodel.TrashList
import io.buszi.kitchenlab.server.backup.CopyFolder
import io.buszi.kitchenlab.server.config.SpaceKey
import io.buszi.kitchenlab.server.document.DocumentStore
import io.buszi.kitchenlab.server.photo.PhotoStore
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationCall
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.UserIdPrincipal
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.bearer
import io.ktor.server.auth.principal
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.bodylimit.RequestBodyLimit
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.request.contentLength
import io.ktor.server.request.httpMethod
import io.ktor.server.request.path
import io.ktor.server.request.receive
import io.ktor.server.request.receiveChannel
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.response.respondFile
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import kotlinx.serialization.json.Json

/** Everything the server answers. All of it needs a key, except `/health`. */
fun Application.syncApi(spaces: Map<String, SpaceKey>, documents: DocumentStore, photos: PhotoStore, copies: CopyFolder?) {
    install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
    install(RequestBodyLimit) { bodyLimit { MAX_BODY_BYTES } }
    install(CallLogging) {
        filter { it.request.path() != "/health" }
        format { "${it.request.httpMethod.value} ${it.request.path()}: ${it.response.status()?.value}" }
    }
    install(StatusPages) {
        exception<BadRequestException> { call, cause -> call.respondText(cause.message.orEmpty(), status = HttpStatusCode.BadRequest) }
    }
    install(Authentication) {
        bearer {
            authenticate { credential -> spaces.entries.firstOrNull { it.value.matches(credential.token) }?.let { UserIdPrincipal(it.key) } }
        }
    }
    routing {
        get("/health") { call.respondText("KitchenLab server is running") }
        authenticate {
            route("/v1") {
                get("/status") { call.respond(documents.status(call.space).copy(lastCopyDate = copies?.latestDate()?.toString())) }
                get("/changes") {
                    val since = call.numberOf("since", default = 0)
                    val limit = call.numberOf("limit", default = MAX_PAGE).coerceIn(1, MAX_PAGE)
                    call.respond(documents.pull(call.space, since, limit.toInt()))
                }
                post("/changes") {
                    val request = call.receive<PushRequest>()
                    request.check()
                    call.respond(documents.push(call.space, request))
                }
                get("/trash") { call.respond(TrashList(documents.trash(call.space))) }
                post("/trash/restore") { call.respond(ItemKeys(documents.restore(call.space, call.itemKeys()))) }
                post("/trash/delete") {
                    documents.deleteForGood(call.space, call.itemKeys()).forEach { photos.delete(it) }
                    call.respond(HttpStatusCode.NoContent)
                }
                get("/photos") { call.respond(PhotoList(photos.ids(call.space))) }
                get("/photos/{id}") {
                    val photo = photos.find(call.space, call.photoId())
                    if (photo == null) {
                        call.respond(HttpStatusCode.NotFound)
                    } else {
                        call.response.header(HttpHeaders.CacheControl, "private, max-age=31536000, immutable")
                        call.response.header(HttpHeaders.ContentType, ContentType.Image.JPEG.toString())
                        call.respondFile(photo)
                    }
                }
                put("/photos/{id}") {
                    val id = call.photoId()
                    val isSaved = photos.find(call.space, id) != null ||
                        photos.save(call.space, id, call.request.contentLength(), call.receiveChannel())
                    call.respond(if (isSaved) HttpStatusCode.NoContent else HttpStatusCode.BadRequest)
                }
            }
        }
    }
}

private val ApplicationCall.space: String get() = checkNotNull(principal<UserIdPrincipal>()).name

private fun ApplicationCall.numberOf(name: String, default: Long): Long {
    val text = request.queryParameters[name] ?: return default
    return text.toLongOrNull() ?: throw BadRequestException("$name must be a number")
}

/** It becomes the name of a file. */
private fun ApplicationCall.photoId(): String =
    parameters["id"]?.takeIf(ID::matches) ?: throw BadRequestException("Not a photo id")

private suspend fun ApplicationCall.itemKeys(): List<ItemKey> = receive<ItemKeys>().items.also { items ->
    if (!items.all { ID.matches(it.kind) && ID.matches(it.id) }) throw BadRequestException(NOT_IDS)
}

private fun PushRequest.check() {
    val isValid = ID.matches(deviceId) && changes.all { ID.matches(it.kind) && ID.matches(it.id) && it.parentId?.let(ID::matches) != false }
    if (!isValid) throw BadRequestException(NOT_IDS)
}

private val ID = Regex("[A-Za-z0-9_-]{1,64}")
private const val NOT_IDS = "Ids and kinds have 1 to 64 letters, digits, dashes and underscores"
private const val MAX_PAGE = 200L
private const val MAX_BODY_BYTES = 32L * 1024 * 1024
