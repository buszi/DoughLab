package io.buszi.kitchenlab.core.sync

/** Where the user's server is. @property url with `https://` and without a slash at the end. */
data class SyncAddress(val url: String, val key: String) {
    /** So that the key never gets into a log. */
    override fun toString() = "SyncAddress($url)"
}
