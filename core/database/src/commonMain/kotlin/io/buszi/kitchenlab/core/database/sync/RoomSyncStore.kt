package io.buszi.kitchenlab.core.database.sync

import androidx.room3.withWriteTransaction
import io.buszi.kitchenlab.core.database.AppDatabase
import io.buszi.kitchenlab.core.database.dao.SyncDao
import io.buszi.kitchenlab.core.database.dao.TrashDao
import io.buszi.kitchenlab.core.database.entity.SyncPhotoEntity
import io.buszi.kitchenlab.core.database.entity.SyncServerEntity
import io.buszi.kitchenlab.core.database.entity.SyncStateEntity
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Single

@Single(binds = [SyncStore::class])
internal class RoomSyncStore(
    private val database: AppDatabase,
    private val dao: SyncDao,
    private val trashDao: TrashDao,
    private val tables: ItemTables,
) : SyncStore {

    override suspend fun items(): List<SyncItem> = dao.snapshot().toSyncItems()

    override fun observeChanges(): Flow<Unit> = database.invalidationTracker.createFlow(*SYNCED_TABLES).map { }

    override suspend fun syncedItems(): List<SyncedItem> = dao.states().mapNotNull { state ->
        val kind = SyncKind.entries.find { it.key == state.kind } ?: return@mapNotNull null
        SyncedItem(kind, state.itemId, state.parentId, state.hash, state.revision)
    }

    override suspend fun <T> inTransaction(block: suspend () -> T): T = database.withWriteTransaction { block() }

    override suspend fun apply(received: List<ReceivedItem>): List<ReceivedItem> = inTransaction {
        val (deleted, saved) = received.partition { it.content == null }
        for (item in deleted) tables.delete(item.kind, item.id)
        // In the order of the kinds, so that a tag is there before its recipes, and a bake before its photos.
        saved.sortedBy { it.kind }.filterNot { save(it) }
    }

    override suspend fun savePulled(revision: Long) = dao.setPulledRevision(revision)

    override suspend fun server(): KnownServer = serverEntity().let { KnownServer(it.deviceId, it.instanceId, it.latestRevision, it.pulledRevision) }

    override suspend fun startOver(instanceId: String) =
        dao.startOver(serverEntity().copy(instanceId = instanceId, latestRevision = 0, pulledRevision = 0))

    override suspend fun saveSynced(synced: List<SyncedItem>, deleted: List<SyncedItem>, latestRevision: Long) =
        dao.saveSynced(synced.map { it.toEntity() }, deleted.map { it.toEntity() }, latestRevision)

    override suspend fun photoIds(): Set<String> = database.photoDao().ids().toSet()

    override suspend fun photoIdsOnServer(): Set<String> = dao.photoIdsOnServer().toSet()

    override suspend fun savePhotosOnServer(photoIds: Set<String>) {
        if (photoIds != photoIdsOnServer()) dao.setPhotosOnServer(photoIds.map(::SyncPhotoEntity))
    }

    override suspend fun addPhotoOnServer(photoId: String) = dao.savePhotosOnServer(listOf(SyncPhotoEntity(photoId)))

    override fun observePhotos(): Flow<Unit> = database.invalidationTracker.createFlow("photo", "sync_photo").map { }

    private suspend fun save(item: ReceivedItem): Boolean {
        val isRead = tables.save(item)
        // Brought back on the server, so it isn't in the trash of the phone any longer.
        if (isRead && tables.contains(item.kind, item.id)) trashDao.delete(item.kind.key, item.id)
        return isRead
    }

    private suspend fun serverEntity(): SyncServerEntity = dao.server()
        ?: SyncServerEntity(deviceId = Uuid.random().toString(), instanceId = null, latestRevision = 0, pulledRevision = 0).also { dao.saveServer(it) }

    private fun SyncedItem.toEntity() = SyncStateEntity(kind.key, id, parentId, hash, revision)

    private companion object {
        /** All that [DatabaseSnapshot] reads. */
        val SYNCED_TABLES = arrayOf(
            "saved_plan", "plan_ingredient", "topping_set", "recipe", "recipe_tag", "planned_recipe", "planned_recipe_check", "tag", "photo",
        )
    }
}
