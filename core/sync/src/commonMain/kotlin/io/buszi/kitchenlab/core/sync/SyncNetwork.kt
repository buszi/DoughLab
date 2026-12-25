package io.buszi.kitchenlab.core.sync

import kotlinx.coroutines.flow.Flow

/** Whether large files may be sent without asking: on Wi-Fi, unless it counts data, as the hotspot of another phone does. */
interface SyncNetwork {
    fun isUnmetered(): Boolean

    /** Emits at once, and then after every change. */
    fun observeIsUnmetered(): Flow<Boolean>
}
