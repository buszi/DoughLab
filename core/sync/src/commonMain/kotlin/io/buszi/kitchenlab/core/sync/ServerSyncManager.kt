package io.buszi.kitchenlab.core.sync

import io.buszi.kitchenlab.core.database.sync.SyncStore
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
import org.koin.core.annotation.Single

@Single(binds = [SyncManager::class])
internal class ServerSyncManager(
    private val engine: SyncEngine,
    private val store: SyncStore,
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

    override suspend fun sync(): SyncResult? = mutex.withLock {
        val address = settings?.address ?: return null
        mutableState.update { it.copy(isSyncing = true) }
        try {
            val result = engine.sync(address)
            // Unless the user has disconnected it meanwhile.
            settings?.takeIf { it.address == address }?.let { save(it.after(result)) }
            result
        } finally {
            mutableState.update { it.copy(isSyncing = false) }
        }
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

    override fun observeWaitingCount(): Flow<Int> =
        combine(store.observeChanges(), mutableState.map { it.lastSyncedAt to it.isSyncing }.distinctUntilChanged()) { _, _ -> }
            .conflate()
            .map { engine.waitingCount() }
            .distinctUntilChanged()

    private fun save(changed: SyncSettings?) {
        settings = changed
        settingsStore.save(changed)
        mutableState.update { changed.toState(it.isSyncing) }
    }

    private fun SyncSettings.after(result: SyncResult): SyncSettings = when (result) {
        is SyncResult.Done -> copy(lastSyncedAtEpochMillis = clock.now().toEpochMilliseconds(), failure = null, refusedCount = result.refusedCount)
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
        )
    }
}
