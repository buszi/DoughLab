package io.buszi.kitchenlab.update

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

private val releaseTag = Regex("""v(\d+)\.(\d{1,2})\.(\d{1,2})""")

/** A release in GitHub's REST API. The release workflow tags them with the version, such as `v1.2.3`. */
@Serializable
data class GitHubRelease(
    @SerialName("tag_name") val tagName: String,
    val assets: List<GitHubAsset> = emptyList(),
) {
    val versionName: String get() = tagName.removePrefix("v")

    /** Calculated like in `androidApp/build.gradle.kts`. Null for a tag that the workflow didn't make. */
    val versionCode: Long?
        get() = releaseTag.matchEntire(tagName)?.destructured?.let { (major, minor, patch) ->
            major.toLong() * 10_000 + minor.toLong() * 100 + patch.toLong()
        }

    val apk: GitHubAsset? get() = assets.find { it.name.endsWith(".apk") }
}
