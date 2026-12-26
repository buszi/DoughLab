package io.buszi.kitchenlab.core.sync.trash

import io.buszi.kitchenlab.core.database.sync.SyncKind
import io.buszi.kitchenlab.core.database.trash.DeletedItem
import io.buszi.kitchenlab.core.database.trash.TrashRepository
import io.buszi.kitchenlab.core.model.photo.PhotoFiles
import io.buszi.kitchenlab.core.sync.SyncAddress
import io.buszi.kitchenlab.core.sync.SyncApi
import io.buszi.kitchenlab.core.sync.SyncException
import io.buszi.kitchenlab.core.sync.SyncFailure
import io.buszi.kitchenlab.core.sync.SyncNetwork
import io.buszi.kitchenlab.core.sync.SyncScheduler
import io.buszi.kitchenlab.core.syncmodel.TrashItem
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import org.koin.core.annotation.Single

/**
 * Lets deleted items leave the phone once the server can bring them back just as they were, with their photos. What it
 * doesn't have in that form stays on the phone.
 */
@Single
internal class TrashSync(
    private val trash: TrashRepository,
    private val files: PhotoFiles,
    private val api: SyncApi,
    private val network: SyncNetwork,
    private val scheduler: SyncScheduler,
) {
    /** Call it once deletions were sent. */
    suspend fun sync(address: SyncAddress, onAnyNetwork: Boolean): SyncFailure? {
        val items = trash.observe().first()
        if (items.isEmpty()) return null
        return try {
            val onServer = api.trash(address)
            val known = items.filter { isKnown(it, onServer) }
            val missing = sendPhotos(address, known.flatMap { it.allPhotoIds() }, onAnyNetwork)
            val complete = known.filterTo(mutableSetOf()) { item -> item.allPhotoIds().none { it in missing } }
            // A bake and the photos deleted before it leave together, because each may be needed to bring the others back.
            val staying = items.filter { it !in complete }.mapTo(mutableSetOf()) { it.dishId() }
            trash.delete(items.filter { it.dishId() !in staying })
            null
        } catch (e: SyncException) {
            // Syncing itself works, so the trash only stays on the phone.
            e.reason.takeIf { it != SyncFailure.SERVER_TOO_OLD }
        }
    }

    private fun isKnown(item: DeletedItem, onServer: List<TrashItem>): Boolean {
        val same = onServer.find { it.kind == item.kind.key && it.id == item.id }
            // Deleted one after the other but sent together, so for the server they were deleted together.
            ?: return item.kind == SyncKind.PHOTO && onServer.any { item.id in it.photoIds }
        val photoIds = same.photoIds + onServer.filter { it.kind == SyncKind.PHOTO.key }.map { it.id }
        return same.content == Json.parseToJsonElement(item.content) && photoIds.containsAll(item.photoIds)
    }

    /** @return the photos that the server still lacks. */
    private suspend fun sendPhotos(address: SyncAddress, photoIds: List<String>, onAnyNetwork: Boolean): Set<String> {
        if (photoIds.isEmpty()) return emptySet()
        val here = files.savedAt()?.keys ?: return photoIds.toSet()
        val missing = photoIds.filterTo(mutableSetOf()) { it in here }
        missing -= api.photoIds(address)
        for (id in missing.toList()) {
            if (!onAnyNetwork && !network.isUnmetered()) {
                scheduler.syncPhotos(onAnyNetwork = false)
                break
            }
            val photo = files.read(id) ?: continue
            try {
                if (api.sendPhoto(address, id, photo)) missing -= id
            } catch (e: SyncException) {
                // One the server doesn't take, such as a too large one, stays here.
                if (e.reason != SyncFailure.UNEXPECTED_ANSWER) throw e
            }
        }
        return missing
    }

    private fun DeletedItem.dishId() = parentId ?: id

    private fun DeletedItem.allPhotoIds() = if (kind == SyncKind.PHOTO) photoIds + id else photoIds
}
