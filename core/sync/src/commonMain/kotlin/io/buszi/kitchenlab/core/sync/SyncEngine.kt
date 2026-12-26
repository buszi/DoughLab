package io.buszi.kitchenlab.core.sync

import io.buszi.kitchenlab.core.database.sync.ReceivedItem
import io.buszi.kitchenlab.core.database.sync.SyncKind
import io.buszi.kitchenlab.core.database.sync.SyncStore
import io.buszi.kitchenlab.core.database.sync.SyncedItem
import io.buszi.kitchenlab.core.syncmodel.DocumentChange
import io.buszi.kitchenlab.core.syncmodel.PushOutcome
import io.buszi.kitchenlab.core.syncmodel.PushRequest
import io.buszi.kitchenlab.core.syncmodel.PushResult
import io.buszi.kitchenlab.core.syncmodel.ServerStatus
import io.buszi.kitchenlab.core.syncmodel.SyncDocument
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import org.koin.core.annotation.Single

/**
 * Brings what changed on the server and then sends what changed on the phone. Safe to interrupt at any moment. If an item
 * changed on both, the phone's version stays, and the server keeps the other one in its history.
 */
@Single
class SyncEngine internal constructor(private val store: SyncStore, private val api: SyncApi) {

    private val mutex = Mutex()

    /** One at a time: a second call waits for the first. */
    suspend fun sync(address: SyncAddress): SyncResult = mutex.withLock {
        try {
            val status = api.status(address)
            startOverIfNeeded(status)
            val unreadable = pull(address, status.instanceId)
            val refused = push(address, status.instanceId)
            SyncResult.Done(refusedCount = (unreadable + refused).size, lastCopyDate = status.lastCopyDate)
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

    /**
     * Downloads everything before changing anything, because a recipe may come before its tags.
     *
     * @return the kinds and ids of what this version of the app can't read.
     */
    private suspend fun pull(address: SyncAddress, instanceId: String): Set<Pair<String, String>> {
        var since = store.server().pulledRevision
        val documents = mutableMapOf<Pair<String, String>, SyncDocument>()
        do {
            val page = api.pull(address, since)
            val isAnswer = page.status.instanceId == instanceId && (!page.hasMore || page.documents.isNotEmpty())
            if (!isAnswer) throw SyncException(SyncFailure.UNEXPECTED_ANSWER)
            // One that changes in the meantime comes again on a later page.
            for (document in page.documents) documents[document.kind to document.id] = document
            since = page.documents.lastOrNull()?.revision ?: since
        } while (page.hasMore)
        if (documents.isEmpty()) return emptySet()
        return store.inTransaction { receive(documents.values, pulledRevision = since) }
    }

    private suspend fun receive(documents: Collection<SyncDocument>, pulledRevision: Long): Set<Pair<String, String>> {
        val synced = store.syncedItems().associateBy { it.kind.key to it.id }
        val changedHere = LocalChange.between(store.items(), synced.values.toList()).mapTo(mutableSetOf()) { it.kind.key to it.id }
        val newer = documents.filter { it.isNewer() }
        val newerIds = newer.mapTo(mutableSetOf()) { it.id }
        // What belongs to an item that has to wait must wait with it.
        val unreadable = newer + documents.filter { it !in newer && it.content != null && it.parentId in newerIds }
        val toApply = (documents - unreadable.toSet()).filter { document ->
            val key = document.kind to document.id
            key !in changedHere && (synced[key]?.revision ?: 0) < document.revision
        }
        val broken = store.apply(toApply.map { ReceivedItem(it.syncKind(), it.id, it.content?.toString()) }).mapTo(mutableSetOf()) { it.kind.key to it.id }
        saveReceived(toApply.filter { it.kind to it.id !in broken }, synced)

        // The next sync starts from the first of them again, because an update of the app may be able to read them.
        val waiting = documents.filter { it in unreadable || it.kind to it.id in broken }
        store.savePulled(waiting.minOfOrNull { it.revision - 1 } ?: pulledRevision)
        return waiting.mapTo(mutableSetOf()) { it.kind to it.id }
    }

    /** With the hashes of what is on the phone now, which leaves out fields that this version of the app doesn't know. */
    private suspend fun saveReceived(applied: List<SyncDocument>, synced: Map<Pair<String, String>, SyncedItem>) {
        val items = store.items().associateBy { it.kind.key to it.id }
        store.saveSynced(
            synced = applied.mapNotNull { document ->
                items[document.kind to document.id]?.let { SyncedItem(it.kind, it.id, it.parentId, it.hash(), document.revision) }
            },
            deleted = applied.filter { it.content == null }.mapNotNull { synced[it.kind to it.id] },
            latestRevision = maxOf(store.server().latestRevision, applied.maxOfOrNull { it.revision } ?: 0),
        )
    }

    private fun SyncDocument.isNewer(): Boolean {
        val known = SyncKind.entries.find { it.key == kind } ?: return true
        return content != null && formatVersion > known.formatVersion
    }

    /** Only for a document that isn't newer. */
    private fun SyncDocument.syncKind() = SyncKind.entries.first { it.key == kind }

    /** @return the kinds and ids of what the server has refused. */
    private suspend fun push(address: SyncAddress, instanceId: String): Set<Pair<String, String>> {
        val deviceId = store.server().deviceId
        return LocalChange.between(store.items(), store.syncedItems()).inRequests().flatMapTo(mutableSetOf()) { changes ->
            val response = api.push(address, PushRequest(deviceId, changes.map { it.toDocumentChange() }))
            val isAnswer = response.status.instanceId == instanceId && response.results.map { it.kind to it.id } == changes.map { it.kind.key to it.id }
            if (!isAnswer) throw SyncException(SyncFailure.UNEXPECTED_ANSWER)
            save(changes.zip(response.results), response.status.latestRevision)
            response.results.filter { it.outcome == PushOutcome.NEWER_FORMAT }.map { it.kind to it.id }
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
