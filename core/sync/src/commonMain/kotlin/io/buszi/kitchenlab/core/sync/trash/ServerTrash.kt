package io.buszi.kitchenlab.core.sync.trash

import io.buszi.kitchenlab.core.database.trash.DeletedItem
import io.buszi.kitchenlab.core.sync.SyncFailure

/** @property failure why [items] may be out of date. */
internal data class ServerTrash(val items: List<DeletedItem> = emptyList(), val isLoading: Boolean = true, val failure: SyncFailure? = null)
