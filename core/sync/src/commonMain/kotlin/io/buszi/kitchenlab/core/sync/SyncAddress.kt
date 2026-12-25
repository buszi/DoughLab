package io.buszi.kitchenlab.core.sync

import io.ktor.http.URLProtocol
import io.ktor.http.parseUrl
import kotlinx.serialization.Serializable

/** Where the user's server is. @property url with `https://` and without a slash at the end. */
@Serializable
data class SyncAddress(val url: String, val key: String) {
    /** So that the key never gets into a log. */
    override fun toString() = "SyncAddress($url)"

    companion object {
        /** Only HTTPS, because the key would be readable on the way otherwise. Null if [typedUrl] isn't such an address. */
        fun parse(typedUrl: String, typedKey: String): SyncAddress? {
            val text = typedUrl.trim()
            val full = if ("://" in text) text else "https://$text"
            if (full.substringAfter("://").isBlank()) return null
            val url = parseUrl(full) ?: return null
            val isUsable = url.protocol == URLProtocol.HTTPS && HOST.matches(url.host) && url.user == null && url.parameters.isEmpty() && url.fragment.isEmpty()
            if (!isUsable) return null
            return SyncAddress(url.toString().trimEnd('/'), typedKey.trim())
        }

        private val HOST = Regex("[A-Za-z0-9.-]+")
    }
}
