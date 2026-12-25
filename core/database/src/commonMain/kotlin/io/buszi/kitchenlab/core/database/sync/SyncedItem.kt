package io.buszi.kitchenlab.core.database.sync

/** An item as the server has it. @property hash of its content. */
data class SyncedItem(val kind: SyncKind, val id: String, val parentId: String?, val hash: String, val revision: Long)
