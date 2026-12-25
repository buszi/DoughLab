package io.buszi.kitchenlab.core.database.sync

/**
 * An item as it is on the phone now.
 *
 * @property parentId the bake or planned recipe of a photo.
 * @property content its document as JSON. The same item always gives the same text.
 */
data class SyncItem(val kind: SyncKind, val id: String, val parentId: String?, val content: String)
