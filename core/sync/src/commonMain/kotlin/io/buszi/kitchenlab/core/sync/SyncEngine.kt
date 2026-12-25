package io.buszi.kitchenlab.core.sync

import io.buszi.kitchenlab.core.database.sync.SyncStore
import io.buszi.kitchenlab.core.database.sync.SyncedItem
import io.buszi.kitchenlab.core.syncmodel.DocumentChange
import io.buszi.kitchenlab.core.syncmodel.PushOutcome
import io.buszi.kitchenlab.core.syncmodel.PushRequest
import io.buszi.kitchenlab.core.syncmodel.PushResult
import io.buszi.kitchenlab.core.syncmodel.ServerStatus
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import org.koin.core.annotation.Single

/** Sends what changed on the phone since the last sync. Safe to interrupt at any moment. */
@Single
class SyncEngine internal constructor(private val store: SyncStore, private val api: SyncApi) {

    private val mutex = Mutex()

    /** One at a time: a second call waits for the first. */
    suspend fun sync(address: SyncAddress): SyncResult = mutex.withLock {
        try {
            val status = api.status(address)
            startOverIfNeeded(status)
            SyncResult.Done(refusedCount = push(address, status.instanceId))
        } catch (e: SyncException) {
            SyncResult.Failed(e.reason)
        }
    }

    /** Null if the server can be used. */
    suspend fun check(address: SyncAddress): SyncFailure? = try {
        api.status(address)
        null
    } catch (e: SyncException) {
        e.reason
    }

    /** How many items changed since they were last sent. */
    suspend fun waitingCount(): Int = LocalChange.between(store.items(), store.syncedItems()).size

    /** Another server, or one that has lost data or was restored from an old copy, gets everything again. */
    private suspend fun startOverIfNeeded(status: ServerStatus) {
        val known = store.server()
        if (status.instanceId != known.instanceId || status.latestRevision < known.latestRevision) store.startOver(status.instanceId)
    }

    /** @return how many changes the server has refused. */
    private suspend fun push(address: SyncAddress, instanceId: String): Int {
        val deviceId = store.server().deviceId
        return LocalChange.between(store.items(), store.syncedItems()).inRequests().sumOf { changes ->
            val response = api.push(address, PushRequest(deviceId, changes.map { it.toDocumentChange() }))
            val isAnswer = response.status.instanceId == instanceId && response.results.map { it.kind to it.id } == changes.map { it.kind.key to it.id }
            if (!isAnswer) throw SyncException(SyncFailure.UNEXPECTED_ANSWER)
            save(changes.zip(response.results), response.status.latestRevision)
            response.results.count { it.outcome == PushOutcome.NEWER_FORMAT }
        }
    }

    private suspend fun save(results: List<Pair<LocalChange, PushResult>>, latestRevision: Long) {
        val synced = results.mapNotNull { (change, result) ->
            // A refused item stays unsynced, so that it is sent again once the app is updated.
            if (change !is LocalChange.Saved || result.outcome == PushOutcome.NEWER_FORMAT) return@mapNotNull null
            SyncedItem(change.kind, change.id, change.item.parentId, change.hash, result.revision)
        }
        store.saveSynced(synced, deleted = results.mapNotNull { (change, _) -> (change as? LocalChange.Deleted)?.synced }, latestRevision)
    }

    /** All deletions go in the first one, because the server brings back together what was deleted together. */
    private fun List<LocalChange>.inRequests(): List<List<LocalChange>> {
        val (deleted, saved) = partition { it is LocalChange.Deleted }
        return listOf(deleted).filter { it.isNotEmpty() } + saved.chunked(MAX_ITEMS)
    }

    private fun LocalChange.toDocumentChange() = DocumentChange(
        kind = kind.key,
        id = id,
        parentId = if (this is LocalChange.Saved) item.parentId else synced?.parentId,
        formatVersion = kind.formatVersion,
        content = (this as? LocalChange.Saved)?.let { Json.parseToJsonElement(it.item.content) },
        baseRevision = synced?.revision ?: 0,
    )

    private companion object {
        const val MAX_ITEMS = 50
    }
}
