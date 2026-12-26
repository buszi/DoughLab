package io.buszi.kitchenlab.core.syncmodel

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/**
 * A deleted item that can still be brought back.
 *
 * @property parentId what it belonged to. If that is deleted too, both come back together.
 * @property content the last one before it was deleted.
 * @property deletedAtEpochMillis by the server's clock.
 * @property photoIds photos deleted together with it, which aren't in the list themselves.
 */
@Serializable
data class TrashItem(
    val kind: String,
    val id: String,
    val parentId: String? = null,
    val formatVersion: Int,
    val content: JsonElement,
    val deletedAtEpochMillis: Long,
    val photoIds: List<String> = emptyList(),
)
