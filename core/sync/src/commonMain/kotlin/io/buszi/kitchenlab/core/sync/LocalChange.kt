package io.buszi.kitchenlab.core.sync

import io.buszi.kitchenlab.core.database.sync.SyncItem
import io.buszi.kitchenlab.core.database.sync.SyncKind
import io.buszi.kitchenlab.core.database.sync.SyncedItem
import io.ktor.util.sha1

/** What the server doesn't know yet of one item. @property synced what it knows, or null for a new item. */
internal sealed interface LocalChange {
    val kind: SyncKind
    val id: String
    val synced: SyncedItem?

    data class Saved(val item: SyncItem, val hash: String, override val synced: SyncedItem?) : LocalChange {
        override val kind get() = item.kind
        override val id get() = item.id
    }

    data class Deleted(override val synced: SyncedItem) : LocalChange {
        override val kind get() = synced.kind
        override val id get() = synced.id
    }

    companion object {
        /** An item is deleted only if it was synced before and is gone now. */
        fun between(items: List<SyncItem>, syncedItems: List<SyncedItem>): List<LocalChange> {
            val synced = syncedItems.associateBy { it.kind to it.id }
            val present = items.mapTo(mutableSetOf()) { it.kind to it.id }
            val deleted = syncedItems.filter { it.kind to it.id !in present }.map(::Deleted)
            val saved = items.mapNotNull { item ->
                val hash = item.hash()
                val known = synced[item.kind to item.id]
                if (known?.hash == hash) null else Saved(item, hash, known)
            }
            return deleted + saved
        }
    }
}

internal fun SyncItem.hash(): String = sha1(content.encodeToByteArray()).toHexString()
