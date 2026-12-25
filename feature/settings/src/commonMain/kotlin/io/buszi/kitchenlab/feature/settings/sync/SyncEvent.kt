package io.buszi.kitchenlab.feature.settings.sync

internal sealed interface SyncEvent {
    data class Connect(val url: String, val key: String) : SyncEvent {
        /** So that the key never gets into a log. */
        override fun toString() = "Connect($url)"
    }

    data object SyncNow : SyncEvent
    data object SyncPhotosNow : SyncEvent
    data object Disconnect : SyncEvent
}
