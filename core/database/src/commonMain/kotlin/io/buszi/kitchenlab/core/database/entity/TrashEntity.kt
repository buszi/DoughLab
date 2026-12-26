package io.buszi.kitchenlab.core.database.entity

import androidx.room3.Entity

/**
 * An item the user deleted, kept until the server has it or for 90 days. The files of its photos stay where they are.
 *
 * @property kind `SyncKind.key`.
 * @property parentId the bake or planned recipe of a photo.
 * @property content its document, as it would be synced.
 * @property isWithParent whether a photo was deleted together with its [parentId], so it isn't an item of its own.
 */
@Entity(tableName = "trash", primaryKeys = ["kind", "itemId"])
data class TrashEntity(
    val kind: String,
    val itemId: String,
    val parentId: String?,
    val content: String,
    val deletedAtEpochMillis: Long,
    val isWithParent: Boolean,
)
