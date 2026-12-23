package io.buszi.kitchenlab.update

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GitHubReleaseTest {
    @Test
    fun readsVersionAndApkFromRedirect() {
        val release = GitHubRelease.fromPageUrl("https://github.com/buszi/KitchenLab/releases/tag/v2.1.0")!!

        assertEquals("2.1.0", release.versionName)
        assertEquals(20_100, release.versionCode)
        assertEquals(
            GitHubAsset(
                name = "KitchenLab-2.1.0.apk",
                downloadUrl = "https://github.com/buszi/KitchenLab/releases/download/v2.1.0/KitchenLab-2.1.0.apk",
            ),
            release.apk,
        )
    }

    @Test
    fun findsNothingWithoutRelease() {
        // GitHub redirects here if nothing has been released.
        assertNull(GitHubRelease.fromPageUrl("https://github.com/buszi/KitchenLab/releases"))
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
    }
}
