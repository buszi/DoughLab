package io.buszi.kitchenlab.core.syncmodel

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/**
 * The current version of an item on the server.
 *
 * @property content null if the item was deleted.
 * @property deviceId of the device that made this version.
 */
@Serializable
data class SyncDocument(
    val kind: String,
    val id: String,
    val parentId: String? = null,
    val formatVersion: Int,
    val content: JsonElement?,
    val revision: Long,
    val deviceId: String,
)
