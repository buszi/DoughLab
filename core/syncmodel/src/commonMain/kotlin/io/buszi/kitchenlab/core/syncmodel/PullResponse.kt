package io.buszi.kitchenlab.core.syncmodel

import kotlinx.serialization.Serializable

/**
 * @property documents that changed, the oldest revision first.
 * @property hasMore whether to ask again, from the revision of the last document.
 */
@Serializable
data class PullResponse(val status: ServerStatus, val documents: List<SyncDocument>, val hasMore: Boolean)
