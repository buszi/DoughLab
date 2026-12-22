package io.buszi.kitchenlab.update

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI

/** Reads the app's public GitHub releases. */
class GitHubReleaseClient {
    private val json = Json { ignoreUnknownKeys = true }

    /** Null if there is no release, or GitHub can't be reached. */
    suspend fun latestRelease(): GitHubRelease? = withContext(Dispatchers.IO) {
        val connection = URI(LATEST_RELEASE_URL).toURL().openConnection() as HttpURLConnection
        connection.connectTimeout = TIMEOUT_MILLIS
        connection.readTimeout = TIMEOUT_MILLIS
        try {
            val text = connection.inputStream.use { it.readBytes().decodeToString() }
            json.decodeFromString(GitHubRelease.serializer(), text)
        } catch (_: IOException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val LATEST_RELEASE_URL = "https://api.github.com/repos/buszi/KitchenLab/releases/latest"
        const val TIMEOUT_MILLIS = 15_000
    }
}
