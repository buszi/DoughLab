package io.buszi.kitchenlab.core.database.entity

import androidx.room3.Entity

/**
 * What the server has of one item. An item without a row was never sent, and a row without its item means that the item
 * was deleted since.
 *
 * @property kind `SyncKind.key`.
 * @property hash of the content that was last synced.
 */
@Entity(tableName = "sync_state", primaryKeys = ["kind", "itemId"])
data class SyncStateEntity(
    val kind: String,
    val itemId: String,
    val parentId: String?,
    val hash: String,
    val revision: Long,
)
