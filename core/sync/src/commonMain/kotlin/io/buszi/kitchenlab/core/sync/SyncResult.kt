package io.buszi.kitchenlab.core.sync

sealed interface SyncResult {
    /**
     * @property refusedCount items the server has in a newer format, so this app must be updated first.
     * @property lastCopyDate as in `ServerStatus`.
     */
    data class Done(val refusedCount: Int, val lastCopyDate: String? = null) : SyncResult

    /** What was sent until then stays sent, and the next sync goes on from there. */
    data class Failed(val reason: SyncFailure) : SyncResult
}
