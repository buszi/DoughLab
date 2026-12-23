package io.buszi.kitchenlab.update

/** A file attached to a [GitHubRelease]. */
data class GitHubAsset(
    val name: String,
    val downloadUrl: String,
)
