package io.buszi.kitchenlab.core.database.trash

import io.buszi.kitchenlab.core.database.sync.SyncKind
import kotlin.time.Instant

/**
 * An item of the trash, on the phone or on the server.
 *
 * @property parentId the bake or planned recipe of a photo.
 * @property content its document as JSON.
 * @property photoIds photos deleted together with it.
 */
data class DeletedItem(
    val kind: SyncKind,
    val id: String,
    val parentId: String?,
    val content: String,
    val deletedAt: Instant,
    val photoIds: List<String> = emptyList(),
)
