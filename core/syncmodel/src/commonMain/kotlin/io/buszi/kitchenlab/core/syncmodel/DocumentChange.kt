package io.buszi.kitchenlab.core.syncmodel

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/**
 * What a device did to one item.
 *
 * @property kind what the item is, such as `recipe`. The server doesn't know the kinds, except [PHOTO_KIND].
 * @property parentId the item this one belongs to, such as the bake of a photo. Bringing the parent back brings back
 * what was deleted together with it.
 * @property formatVersion of [content]. The server refuses a change in an older format than the one it has.
 * @property content null if the item was deleted.
 * @property baseRevision the revision this device last knew, or 0 for an item it has never synced.
 */
@Serializable
data class DocumentChange(
    val kind: String,
    val id: String,
    val parentId: String? = null,
    val formatVersion: Int,
    val content: JsonElement?,
    val baseRevision: Long,
)

/** The id of a photo's document is also the id of its file. */
const val PHOTO_KIND = "photo"
