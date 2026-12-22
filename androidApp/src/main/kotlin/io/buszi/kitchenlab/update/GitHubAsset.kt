package io.buszi.kitchenlab.update

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** A file attached to a [GitHubRelease]. */
@Serializable
data class GitHubAsset(
    val name: String,
    @SerialName("browser_download_url") val downloadUrl: String,
)
