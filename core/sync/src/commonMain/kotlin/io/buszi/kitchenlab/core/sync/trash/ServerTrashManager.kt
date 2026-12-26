package io.buszi.kitchenlab.core.sync.trash

import io.buszi.kitchenlab.core.database.sync.SyncKind
import io.buszi.kitchenlab.core.database.trash.BringBackResult
import io.buszi.kitchenlab.core.database.trash.DeletedItem
import io.buszi.kitchenlab.core.database.trash.TrashRepository
import io.buszi.kitchenlab.core.database.trash.describe
import io.buszi.kitchenlab.core.model.photo.PhotoFiles
import io.buszi.kitchenlab.core.sync.SyncAddress
import io.buszi.kitchenlab.core.sync.SyncApi
import io.buszi.kitchenlab.core.sync.SyncEngine
import io.buszi.kitchenlab.core.sync.SyncException
import io.buszi.kitchenlab.core.sync.SyncResult
import io.buszi.kitchenlab.core.sync.SyncScheduler
import io.buszi.kitchenlab.core.sync.SyncSettingsStore
import io.buszi.kitchenlab.core.syncmodel.ItemKey
import io.buszi.kitchenlab.core.syncmodel.TrashItem
import kotlin.time.Instant
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.core.annotation.Single

@Single(binds = [TrashManager::class])
internal class ServerTrashManager(
    private val trash: TrashRepository,
    private val files: PhotoFiles,
    private val engine: SyncEngine,
    private val api: SyncApi,
    private val settingsStore: SyncSettingsStore,
    private val scheduler: SyncScheduler,
) : TrashManager {

    /** What the server last said. */
    private val mutableServerTrash = MutableStateFlow(ServerTrash())

    private val address: SyncAddress? get() = settingsStore.load()?.address

    override fun observe(): Flow<TrashState> = channelFlow {
        launch {
            combine(trash.observe(), mutableServerTrash, ::merge).distinctUntilChanged().collect(::send)
        }
        // Something that has just left the phone is on the server now.
        trash.observe().collectLatest { refresh() }
    }

    override suspend fun refresh() {
        val address = address
        if (address == null) {
            mutableServerTrash.value = ServerTrash(isLoading = false)
            return
        }
        mutableServerTrash.update { it.copy(isLoading = true) }
        try {
            val items = api.trash(address).mapNotNull { it.toDeletedItem() }
            mutableServerTrash.value = ServerTrash(items, isLoading = false)
        } catch (e: SyncException) {
            mutableServerTrash.update { it.copy(isLoading = false, failure = e.reason) }
        }
    }

    private suspend fun merge(onPhone: List<DeletedItem>, server: ServerTrash): TrashState {
        val known = onPhone.flatMapTo(mutableSetOf()) { item -> item.photoIds.map { SyncKind.PHOTO to it } + (item.kind to item.id) }
        // One that was just brought back on the phone stays deleted on the server until the next sync.
        val onServer = server.items.filter { it.kind to it.id !in known && !trash.isInUse(it.kind, it.id) }
        val titles = (onPhone + onServer).filter { it.kind != SyncKind.PHOTO }.associate { it.id to it.describe()?.title }
        suspend fun entry(item: DeletedItem, isOnPhone: Boolean): TrashEntry? {
            val description = item.describe() ?: return null
            val title = item.parentId?.let { titles[it] ?: trash.titleOf(it) }
            val photoIds = if (item.kind == SyncKind.PHOTO) listOf(item.id) else item.photoIds
            return TrashEntry(
                item = item,
                description = if (item.kind == SyncKind.PHOTO) description.copy(title = title) else description,
                isOnPhone = isOnPhone,
                photoPaths = if (isOnPhone) photoIds.map(files::pathOf) else emptyList(),
            )
        }
        val entries = onPhone.mapNotNull { entry(it, isOnPhone = true) } + onServer.mapNotNull { entry(it, isOnPhone = false) }
        return TrashState(entries.sortedByDescending { it.item.deletedAt }, hasServer = address != null, server.isLoading, server.failure)
    }

    override suspend fun bringBack(entry: TrashEntry): TrashProblem? {
        val item = entry.item
        when (trash.bringBack(item.kind, item.id)) {
            BringBackResult.DONE -> return null
            BringBackResult.NAME_TAKEN -> return TrashProblem.NameTaken
            BringBackResult.NOT_HERE -> Unit
        }
        val address = address ?: return TrashProblem.Gone
        if (item.kind == SyncKind.TAG && trash.isTagNameTaken(entry.description.title.orEmpty())) return TrashProblem.NameTaken
        // Without what it belongs to, a photo from the server would have no place here.
        item.parentId?.let { parentId ->
            for (kind in listOf(SyncKind.PLAN, SyncKind.PLANNED_RECIPE)) trash.bringBack(kind, parentId)
        }
        return try {
            val broughtBack = api.bringBack(address, listOf(item.key()))
            val result = engine.sync(address)
            if (item.photoIds.isNotEmpty() || item.kind == SyncKind.PHOTO) scheduler.syncPhotos(onAnyNetwork = false)
            refresh()
            when {
                result is SyncResult.Failed -> TrashProblem.Server(result.reason)
                broughtBack.isEmpty() -> TrashProblem.Gone
                else -> null
            }
        } catch (e: SyncException) {
            TrashProblem.Server(e.reason)
        }
    }

    override suspend fun deleteForGood(entries: List<TrashEntry>): TrashProblem? {
        val address = address
        // Goes on if the user leaves the screen: what is gone from the server must go from the phone too.
        return withContext(NonCancellable) { deleteForGood(entries, address) }
    }

    private suspend fun deleteForGood(entries: List<TrashEntry>, address: SyncAddress?): TrashProblem? {
        if (address != null) {
            // The server deletes for good only what it knows as deleted.
            val result = engine.sync(address)
            if (result is SyncResult.Failed) return TrashProblem.Server(result.reason)
            try {
                api.deleteForGood(address, entries.map { it.item.key() })
            } catch (e: SyncException) {
                return TrashProblem.Server(e.reason)
            }
        }
        val ids = entries.mapTo(mutableSetOf()) { it.item.kind to it.item.id }
        val parentIds = entries.mapTo(mutableSetOf()) { it.item.id }
        // Photos deleted before their bake go with it, because they couldn't come back alone.
        trash.delete(trash.observe().first().filter { it.kind to it.id in ids || it.parentId in parentIds })
        refresh()
        return null
    }

    private fun DeletedItem.key() = ItemKey(kind.key, id)

    /** Null for a kind or format that only a newer version of the app knows. */
    private fun TrashItem.toDeletedItem(): DeletedItem? {
        val known = SyncKind.entries.find { it.key == kind && it.formatVersion >= formatVersion } ?: return null
        return DeletedItem(known, id, parentId, content.toString(), Instant.fromEpochMilliseconds(deletedAtEpochMillis), photoIds)
    }
}
