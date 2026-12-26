package io.buszi.kitchenlab.core.sync.trash

import io.buszi.kitchenlab.core.sync.SyncFailure

/**
 * @property entries the latest deleted first.
 * @property hasServer whether the user has a server, which may have more of it.
 * @property isLoading whether more may come from the server.
 * @property failure why the server's part is missing or may be out of date, or null.
 */
data class TrashState(
    val entries: List<TrashEntry> = emptyList(),
    val hasServer: Boolean = false,
    val isLoading: Boolean = true,
    val failure: SyncFailure? = null,
)
