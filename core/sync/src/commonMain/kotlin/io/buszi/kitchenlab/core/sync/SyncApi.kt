package io.buszi.kitchenlab.core.sync

import io.buszi.kitchenlab.core.syncmodel.PullResponse
import io.buszi.kitchenlab.core.syncmodel.PushRequest
import io.buszi.kitchenlab.core.syncmodel.PushResponse
import io.buszi.kitchenlab.core.syncmodel.ServerStatus
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.parameter
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.ContentConvertException
import io.ktor.client.call.NoTransformationFoundException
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

    private suspend inline fun <reified T> call(address: SyncAddress, path: String, crossinline block: HttpRequestBuilder.() -> Unit): T = try {
        val response = client.request {
            url(address.url + path)
            bearerAuth(address.key)
            block()
        }
        when (response.status) {
            HttpStatusCode.OK -> response.body()
            HttpStatusCode.Unauthorized -> throw SyncException(SyncFailure.WRONG_KEY)
            // The reverse proxy is there, but not the server behind it.
            HttpStatusCode.BadGateway, HttpStatusCode.ServiceUnavailable, HttpStatusCode.GatewayTimeout -> throw SyncException(SyncFailure.UNREACHABLE)
            else -> throw SyncException(SyncFailure.UNEXPECTED_ANSWER)
        }
    } catch (e: IOException) {
        throw SyncException(if (e.isCertificateProblem()) SyncFailure.CERTIFICATE else SyncFailure.UNREACHABLE, e)
    } catch (e: ContentConvertException) {
        throw SyncException(SyncFailure.UNEXPECTED_ANSWER, e)
    } catch (e: NoTransformationFoundException) {
        throw SyncException(SyncFailure.UNEXPECTED_ANSWER, e)
    }
}
