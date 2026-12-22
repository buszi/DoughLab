package io.buszi.kitchenlab.update

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GitHubReleaseTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun readsVersionAndApkFromGitHubResponse() {
        val release = json.decodeFromString(
            GitHubRelease.serializer(),
            """
            {"id": 1, "tag_name": "v1.0.42", "draft": false, "assets": [
              {"name": "notes.txt", "size": 5, "browser_download_url": "https://example.com/notes.txt"},
              {"name": "KitchenLab-1.0.42.apk", "size": 1234, "browser_download_url": "https://example.com/app.apk"}
            ]}
            """,
        )

        assertEquals("1.0.42", release.versionName)
        assertEquals(10_042, release.versionCode)
        assertEquals(GitHubAsset("KitchenLab-1.0.42.apk", "https://example.com/app.apk"), release.apk)
    }

    @Test
    fun laterVersionsHaveHigherCodes() {
        val codes = listOf("v1.0.0", "v1.0.1", "v1.0.10", "v1.1.0", "v1.10.0", "v2.0.0").map { GitHubRelease(it).versionCode!! }

        assertEquals(10_000, codes.first())
        assertEquals(codes.sorted().distinct(), codes)
    }

    @Test
    fun ignoresTagsMadeByHand() {
        assertNull(GitHubRelease("v2").versionCode)
        assertNull(GitHubRelease("v1.0.42-beta").versionCode)
        assertNull(GitHubRelease("v1.0.42").apk)
    }
}
