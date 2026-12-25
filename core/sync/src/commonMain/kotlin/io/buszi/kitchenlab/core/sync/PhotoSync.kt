package io.buszi.kitchenlab.core.sync

import io.buszi.kitchenlab.core.database.sync.SyncStore
import io.buszi.kitchenlab.core.model.photo.PhotoFiles
import org.koin.core.annotation.Single

/**
 * Copies the files of photos in both directions. It never deletes one: which photos there are is decided only by their
 * documents, so a missing file is one to copy. A photo never changes, so having its file is enough.
 */
@Single
internal class PhotoSync(
    private val store: SyncStore,
    private val files: PhotoFiles,
    private val api: SyncApi,
    private val network: SyncNetwork,
) {
    /** As far as the phone knows without asking the server. */
    suspend fun waiting(): WaitingPhotos {
        val here = files.savedAt()?.keys ?: return WaitingPhotos()
        val onServer = store.photoIdsOnServer()
        val photoIds = store.photoIds()
        return WaitingPhotos(
            toSend = photoIds.filter { it in here && it !in onServer },
            toGet = photoIds.filter { it !in here && it in onServer },
        )
    }

    /**
     * Goes on where an interrupted one stopped. Without Wi-Fi, the photos stay waiting, which is no failure.
     *
     * @param onAnyNetwork also without Wi-Fi.
     * @param onWaiting called before the first file is copied, if there are any to copy.
     */
    suspend fun sync(address: SyncAddress, onAnyNetwork: Boolean, onWaiting: () -> Unit): SyncFailure? = try {
        if (store.photoIds().isNotEmpty()) {
            store.savePhotosOnServer(api.photoIds(address))
            val waiting = waiting()
            if (!waiting.isEmpty) {
                onWaiting()
                copy(waiting, address, onAnyNetwork)
            }
        }
        null
    } catch (e: SyncException) {
        e.reason
    }

    private suspend fun copy(waiting: WaitingPhotos, address: SyncAddress, onAnyNetwork: Boolean) {
        val copies: List<suspend () -> Unit> = waiting.toSend.map { id -> suspend { send(id, address) } } + waiting.toGet.map { id -> suspend { get(id, address) } }
        var unexpected: SyncException? = null
        for (copy in copies) {
            // The phone may leave the Wi-Fi meanwhile.
            if (!onAnyNetwork && !network.isUnmetered()) break
            try {
                copy()
            } catch (e: SyncException) {
                // One that the server or its proxy doesn't take, such as a too large one, must not hold up the others.
                if (e.reason != SyncFailure.UNEXPECTED_ANSWER) throw e
                unexpected = e
            }
        }
        unexpected?.let { throw it }
    }

    private suspend fun send(id: String, address: SyncAddress) {
        // Null if the user has just deleted it.
        val photo = files.read(id) ?: return
        if (api.sendPhoto(address, id, photo)) store.addPhotoOnServer(id)
    }

    private suspend fun get(id: String, address: SyncAddress) {
        api.photo(address, id)?.let { files.save(id, it) }
    }
}
