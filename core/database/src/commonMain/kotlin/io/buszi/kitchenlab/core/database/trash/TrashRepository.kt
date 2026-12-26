package io.buszi.kitchenlab.core.database.trash

import io.buszi.kitchenlab.core.database.sync.SyncKind
import kotlin.time.Duration.Companion.days
import kotlinx.coroutines.flow.Flow

/** The part of the trash that is on the phone. Whatever is deleted through the other repositories comes here. */
interface TrashRepository {
    /** The latest deleted first. */
    fun observe(): Flow<List<DeletedItem>>

    /**
     * Brings an item back with the photos deleted together with it. A photo whose bake or planned recipe is in the trash
     * too brings that back as well. A tag comes back without its recipes.
     */
    suspend fun bringBack(kind: SyncKind, id: String): BringBackResult

    /** Removes items with their photos, also the files. One that was brought back in the meantime stays. */
    suspend fun delete(items: List<DeletedItem>)

    /** Removes what was deleted more than [KEPT_FOR] ago. */
    suspend fun cleanUp()

    /** Whether an item is in the app, and so not deleted. */
    suspend fun isInUse(kind: SyncKind, id: String): Boolean

    /** Whether the user has a tag of their own with this name. */
    suspend fun isTagNameTaken(name: String): Boolean

    /** Of a plan, bake or planned recipe that is in the app. */
    suspend fun titleOf(id: String): String?

    companion object {
        /** As long as the server keeps it. */
        val KEPT_FOR = 90.days
    }
}
