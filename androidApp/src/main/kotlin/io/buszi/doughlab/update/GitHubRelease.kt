package io.buszi.doughlab.update

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

private val releaseTag = Regex("""v\d+\.\d+\.(\d+)""")

/** A release in GitHub's REST API. The release workflow tags them `v1.0.<versionCode>`. */
@Serializable
data class GitHubRelease(
    @SerialName("tag_name") val tagName: String,
    val assets: List<GitHubAsset> = emptyList(),
) {
    val versionName: String get() = tagName.removePrefix("v")

    /** Null for a tag that the workflow didn't make. */
    val versionCode: Long? get() = releaseTag.matchEntire(tagName)?.groupValues?.get(1)?.toLongOrNull()

    val apk: GitHubAsset? get() = assets.find { it.name.endsWith(".apk") }
}
