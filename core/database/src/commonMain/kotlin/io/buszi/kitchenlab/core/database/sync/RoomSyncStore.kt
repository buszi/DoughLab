package io.buszi.kitchenlab.core.database.sync

import io.buszi.kitchenlab.core.database.dao.SyncDao
import io.buszi.kitchenlab.core.database.entity.SyncServerEntity
import io.buszi.kitchenlab.core.database.entity.SyncStateEntity
import kotlin.uuid.Uuid
import org.koin.core.annotation.Single

@Single(binds = [SyncStore::class])
internal class RoomSyncStore(private val dao: SyncDao) : SyncStore {

    override suspend fun items(): List<SyncItem> = dao.snapshot().toSyncItems()

    override suspend fun syncedItems(): List<SyncedItem> = dao.states().mapNotNull { state ->
        val kind = SyncKind.entries.find { it.key == state.kind } ?: return@mapNotNull null
        SyncedItem(kind, state.itemId, state.parentId, state.hash, state.revision)
    }

    override suspend fun server(): KnownServer = serverEntity().let { KnownServer(it.deviceId, it.instanceId, it.latestRevision) }

    override suspend fun startOver(instanceId: String) =
        dao.startOver(serverEntity().copy(instanceId = instanceId, latestRevision = 0, pulledRevision = 0))

    override suspend fun saveSynced(synced: List<SyncedItem>, deleted: List<SyncedItem>, latestRevision: Long) =
        dao.saveSynced(synced.map { it.toEntity() }, deleted.map { it.toEntity() }, latestRevision)

    private suspend fun serverEntity(): SyncServerEntity = dao.server()
        ?: SyncServerEntity(deviceId = Uuid.random().toString(), instanceId = null, latestRevision = 0, pulledRevision = 0).also { dao.saveServer(it) }

    private fun SyncedItem.toEntity() = SyncStateEntity(kind.key, id, parentId, hash, revision)
}
