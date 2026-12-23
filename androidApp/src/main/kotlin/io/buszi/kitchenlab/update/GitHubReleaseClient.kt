package io.buszi.kitchenlab.update

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI

/**
 * Finds the app's latest public GitHub release.
 *
 * Uses the website instead of the REST API, which allows only 60 requests an hour from one IP address. Mobile networks
 * share an address between many users, so that limit is often used up by others.
 */
class GitHubReleaseClient {
    /** Null if there is no release, or GitHub can't be reached. */
    suspend fun latestRelease(): GitHubRelease? = withContext(Dispatchers.IO) {
        val connection = URI("${GitHubRelease.RELEASES_URL}/latest").toURL().openConnection() as HttpURLConnection
        connection.requestMethod = "HEAD"
        // The address of the redirect has the tag, so the page itself isn't needed.
        connection.instanceFollowRedirects = false
        connection.connectTimeout = TIMEOUT_MILLIS
        connection.readTimeout = TIMEOUT_MILLIS
        try {
            connection.getHeaderField("Location")?.let(GitHubRelease::fromPageUrl)
        } catch (_: IOException) {
            null
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val TIMEOUT_MILLIS = 15_000
    }
}
