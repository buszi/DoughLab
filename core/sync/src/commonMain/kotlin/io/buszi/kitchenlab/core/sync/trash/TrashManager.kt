package io.buszi.kitchenlab.core.sync.trash

import kotlinx.coroutines.flow.Flow

/** Everything deleted in the last 90 days that can be brought back, from the phone and from the user's server. */
interface TrashManager {
    /** What is on the phone at once, and the rest when the server has answered. Asks again after every change. */
    fun observe(): Flow<TrashState>

    /** Asks the server again. */
    suspend fun refresh()

    /** @return what went wrong, or null. */
    suspend fun bringBack(entry: TrashEntry): TrashProblem?

    /**
     * Deletes items for good, with their old versions and photos. With a server it needs a connection, and nothing is
     * deleted without it.
     *
     * @return what went wrong, or null.
     */
    suspend fun deleteForGood(entries: List<TrashEntry>): TrashProblem?
}
