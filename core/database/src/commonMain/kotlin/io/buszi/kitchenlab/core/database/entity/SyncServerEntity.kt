package io.buszi.kitchenlab.core.database.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * The server that `sync_state` is about. At most one row.
 *
 * @property deviceId of this phone, made up once.
 * @property instanceId null before the first sync, and after starting over.
 * @property latestRevision the highest one the server has told.
 * @property pulledRevision up to which changes were downloaded.
 */
@Entity(tableName = "sync_server")
data class SyncServerEntity(
    @PrimaryKey val id: Int = 0,
    val deviceId: String,
    val instanceId: String?,
    val latestRevision: Long,
    val pulledRevision: Long,
)
