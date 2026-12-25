package io.buszi.kitchenlab.core.database.sync

/** An item as the server has it. @property content its document as JSON, or null if it was deleted. */
data class ReceivedItem(val kind: SyncKind, val id: String, val content: String?)
