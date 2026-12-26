package io.buszi.kitchenlab.core.sync

import io.buszi.kitchenlab.core.database.sync.SyncStore
import io.buszi.kitchenlab.core.model.photo.PhotoFiles
import io.buszi.kitchenlab.core.sync.trash.TrashSync
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format.parseOrNull
import org.koin.core.annotation.Single

@Single(binds = [SyncManager::class])
internal class ServerSyncManager(
    private val engine: SyncEngine,
    private val photoSync: PhotoSync,
    private val trashSync: TrashSync,
    private val store: SyncStore,
    private val files: PhotoFiles,
    private val network: SyncNetwork,
    private val settingsStore: SyncSettingsStore,
    private val scheduler: SyncScheduler,
    private val clock: Clock,
) : SyncManager {

    private val mutex = Mutex()
    private var settings = settingsStore.load()
    private val mutableState = MutableStateFlow(settings.toState(isSyncing = false))
    override val state: StateFlow<SyncState> = mutableState.asStateFlow()

    override suspend fun connect(address: SyncAddress): SyncFailure? {
        engine.check(address)?.let { return it }
        save(SyncSettings(address, connectedAtEpochMillis = clock.now().toEpochMilliseconds()))
        return null
    }

    override fun disconnect() {
        scheduler.cancel()
        save(null)
    }

    override suspend fun sync(photosOnAnyNetwork: Boolean): SyncResult? = mutex.withLock {
        val address = settings?.address ?: return null
        mutableState.update { it.copy(isSyncing = true) }
        try {
            val result = sync(address, photosOnAnyNetwork)
            // Unless the user has disconnected it meanwhile.
            settings?.takeIf { it.address == address }?.let { save(it.after(result)) }
            result
        } finally {
            mutableState.update { it.copy(isSyncing = false) }
        }
    }

    /** The photos last, because their files take the longest. */
    private suspend fun sync(address: SyncAddress, photosOnAnyNetwork: Boolean): SyncResult {
        val result = engine.sync(address)
        if (result !is SyncResult.Done) return result
        // In the background too, in case the app is closed before all are copied, or they have to wait.
        val failure = photoSync.sync(address, photosOnAnyNetwork, onWaiting = { scheduler.syncPhotos(onAnyNetwork = false) })
            ?: trashSync.sync(address, photosOnAnyNetwork)
        return if (failure == null) result else SyncResult.Failed(failure)
    }

    override suspend fun syncPhotosNow(): SyncResult? {
        if (settings == null) return null
        scheduler.syncPhotos(onAnyNetwork = true)
        return sync(photosOnAnyNetwork = true)
    }

    override suspend fun syncAfterChanges() = mutableState.map { it.connectedAt }.distinctUntilChanged().collectLatest { connectedAt ->
        if (connectedAt == null) return@collectLatest
        scheduler.syncDaily()
        store.observeChanges().conflate().collect {
            if (engine.waitingCount() > 0) scheduler.syncSoon()
            // Several changes in a row don't need a look at each of them.
            delay(1.seconds)
        }
    }

    override fun observeWaiting(): Flow<Waiting> {
        val afterSyncs = mutableState.map { it.lastSyncedAt to it.isSyncing }.distinctUntilChanged()
        val changes = combine(store.observeChanges(), afterSyncs) { _, _ -> }.conflate().map { engine.waitingCount() }
        val photos = combine(store.observePhotos(), files.receivedPaths, afterSyncs) { _, _, _ -> }.conflate().map { photoSync.waiting() }
        return combine(changes, photos, network.observeIsUnmetered()) { changeCount, waiting, isUnmetered ->
            Waiting(changeCount, waiting.toSend.size, waiting.toGet.size, needsWifi = !isUnmetered)
        }.distinctUntilChanged()
    }

    private fun save(changed: SyncSettings?) {
        settings = changed
        settingsStore.save(changed)
        mutableState.update { changed.toState(it.isSyncing) }
    }

    private fun SyncSettings.after(result: SyncResult): SyncSettings = when (result) {
        is SyncResult.Done -> copy(lastSyncedAtEpochMillis = clock.now().toEpochMilliseconds(), failure = null, refusedCount = result.refusedCount, lastCopyDate = result.lastCopyDate)
        is SyncResult.Failed -> copy(failure = result.reason)
    }

    private fun SyncSettings?.toState(isSyncing: Boolean): SyncState = if (this == null) {
        SyncState(isSyncing = isSyncing)
    } else {
        SyncState(
            serverUrl = address.url,
            isSyncing = isSyncing,
            connectedAt = Instant.fromEpochMilliseconds(connectedAtEpochMillis),
            lastSyncedAt = lastSyncedAtEpochMillis?.let(Instant::fromEpochMilliseconds),
            failure = failure,
            refusedCount = refusedCount,
            lastCopyDate = lastCopyDate?.let(LocalDate.Formats.ISO::parseOrNull),
        )
    }
}
