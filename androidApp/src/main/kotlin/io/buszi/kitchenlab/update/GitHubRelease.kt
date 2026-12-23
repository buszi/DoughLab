package io.buszi.kitchenlab.update

private val releaseTag = Regex("""v(\d+)\.(\d{1,2})\.(\d{1,2})""")

/** A release on GitHub. The release workflow tags them with the version, such as `v1.2.3`. */
data class GitHubRelease(val tagName: String) {
    val versionName: String get() = tagName.removePrefix("v")

    /** Calculated like in `androidApp/build.gradle.kts`. Null for a tag that the workflow didn't make. */
    val versionCode: Long?
        get() = releaseTag.matchEntire(tagName)?.destructured?.let { (major, minor, patch) ->
            major.toLong() * 10_000 + minor.toLong() * 100 + patch.toLong()
        }

    /** Named like in `.github/workflows/release.yml`. */
    val apk: GitHubAsset
        get() = "KitchenLab-$versionName.apk".let { GitHubAsset(it, "$RELEASES_URL/download/$tagName/$it") }

    companion object {
        const val RELEASES_URL = "https://github.com/buszi/KitchenLab/releases"

        /** Reads the address that GitHub redirects `releases/latest` to. Null if it isn't a release's. */
        fun fromPageUrl(url: String): GitHubRelease? =
            url.substringAfter("/releases/tag/", "").ifEmpty { null }?.let(::GitHubRelease)
    }
}
