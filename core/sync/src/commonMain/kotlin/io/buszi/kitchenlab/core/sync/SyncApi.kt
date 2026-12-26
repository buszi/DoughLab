package io.buszi.kitchenlab.core.sync

import io.buszi.kitchenlab.core.syncmodel.ItemKey
import io.buszi.kitchenlab.core.syncmodel.ItemKeys
import io.buszi.kitchenlab.core.syncmodel.PhotoList
import io.buszi.kitchenlab.core.syncmodel.PullResponse
import io.buszi.kitchenlab.core.syncmodel.PushRequest
import io.buszi.kitchenlab.core.syncmodel.PushResponse
import io.buszi.kitchenlab.core.syncmodel.ServerStatus
import io.buszi.kitchenlab.core.syncmodel.TrashItem
import io.buszi.kitchenlab.core.syncmodel.TrashList
import io.ktor.client.HttpClient
import io.ktor.client.call.NoTransformationFoundException
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.parameter
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsBytes
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentLength
import io.ktor.http.contentType
import io.ktor.serialization.ContentConvertException
import io.ktor.serialization.kotlinx.json.json
import kotlinx.io.IOException
import kotlinx.serialization.json.Json
import org.koin.core.annotation.Single

/** Calls the user's server. Every function throws only [SyncException]. */
@Single
internal class SyncApi(httpClient: HttpClient) {

    private val client = httpClient.config {
        // The key must not follow a redirect to another address.
        followRedirects = false
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        install(HttpTimeout) {
            connectTimeoutMillis = 15_000
            socketTimeoutMillis = 30_000
        }
    }

    suspend fun status(address: SyncAddress): ServerStatus = call(address, "/v1/status") { method = HttpMethod.Get }

    suspend fun push(address: SyncAddress, request: PushRequest): PushResponse = call(address, "/v1/changes") {
        method = HttpMethod.Post
        contentType(ContentType.Application.Json)
        setBody(request)
    }

    /** @param since the revision after which to start. */
    suspend fun pull(address: SyncAddress, since: Long): PullResponse = call(address, "/v1/changes") {
        method = HttpMethod.Get
        parameter("since", since)
    }

    /** Of the photos whose files are on the server. */
    suspend fun photoIds(address: SyncAddress): Set<String> = call<PhotoList>(address, "/v1/photos") { method = HttpMethod.Get }.ids.toSet()

    /** @return false if the server says that the file is broken. */
    suspend fun sendPhoto(address: SyncAddress, id: String, photo: ByteArray): Boolean = request(address, "/v1/photos/$id", {
        method = HttpMethod.Put
        contentType(ContentType.Image.JPEG)
        setBody(photo)
    }) { response ->
        when (response.status) {
            HttpStatusCode.NoContent -> true
            HttpStatusCode.BadRequest -> false
            else -> throw response.toException()
        }
    }

    /** Null if the server doesn't have it. */
    suspend fun photo(address: SyncAddress, id: String): ByteArray? = request(address, "/v1/photos/$id", { method = HttpMethod.Get }) { response ->
        when (response.status) {
            HttpStatusCode.OK -> {
                // Some other page, such as one of a reverse proxy, must not be saved as a photo.
                if (response.contentType()?.match(ContentType.Image.JPEG) != true) throw SyncException(SyncFailure.UNEXPECTED_ANSWER)
                val photo = response.bodyAsBytes()
                val size = response.contentLength()
                if (size != null && size != photo.size.toLong()) throw SyncException(SyncFailure.UNREACHABLE)
                photo
            }
            HttpStatusCode.NotFound -> null
            else -> throw response.toException()
        }
    }

    suspend fun trash(address: SyncAddress): List<TrashItem> = trashCall<TrashList>(address, "/v1/trash") { method = HttpMethod.Get }.items

    /** @return what came back, also what belonged to it. */
    suspend fun bringBack(address: SyncAddress, items: List<ItemKey>): List<ItemKey> = trashCall<ItemKeys>(address, "/v1/trash/restore") {
        method = HttpMethod.Post
        contentType(ContentType.Application.Json)
        setBody(ItemKeys(items))
    }.items

    /** Leaves alone what isn't deleted there. */
    suspend fun deleteForGood(address: SyncAddress, items: List<ItemKey>) = request(address, "/v1/trash/delete", {
        method = HttpMethod.Post
        contentType(ContentType.Application.Json)
        setBody(ItemKeys(items))
    }) { response -> if (response.status != HttpStatusCode.NoContent) throw response.toTrashException() }

    private suspend inline fun <reified T> trashCall(address: SyncAddress, path: String, crossinline block: HttpRequestBuilder.() -> Unit): T =
        request(address, path, block) { response -> if (response.status == HttpStatusCode.OK) response.body() else throw response.toTrashException() }

    /** Servers before version 2.7.0 have no trash. */
    private fun HttpResponse.toTrashException() = if (status == HttpStatusCode.NotFound) SyncException(SyncFailure.SERVER_TOO_OLD) else toException()

    private suspend inline fun <reified T> call(address: SyncAddress, path: String, crossinline block: HttpRequestBuilder.() -> Unit): T =
        request(address, path, block) { response -> if (response.status == HttpStatusCode.OK) response.body() else throw response.toException() }

    private suspend inline fun <T> request(
        address: SyncAddress,
        path: String,
        crossinline block: HttpRequestBuilder.() -> Unit,
        read: (HttpResponse) -> T,
    ): T = try {
        val response = client.request {
            url(address.url + path)
            bearerAuth(address.key)
            block()
        }
        read(response)
    } catch (e: IOException) {
        throw SyncException(if (e.isCertificateProblem()) SyncFailure.CERTIFICATE else SyncFailure.UNREACHABLE, e)
    } catch (e: ContentConvertException) {
        throw SyncException(SyncFailure.UNEXPECTED_ANSWER, e)
    } catch (e: NoTransformationFoundException) {
        throw SyncException(SyncFailure.UNEXPECTED_ANSWER, e)
    }

    private fun HttpResponse.toException() = SyncException(
        when (status) {
            HttpStatusCode.Unauthorized -> SyncFailure.WRONG_KEY
            // The reverse proxy is there, but not the server behind it.
            HttpStatusCode.BadGateway, HttpStatusCode.ServiceUnavailable, HttpStatusCode.GatewayTimeout -> SyncFailure.UNREACHABLE
            else -> SyncFailure.UNEXPECTED_ANSWER
        },
    )
}
