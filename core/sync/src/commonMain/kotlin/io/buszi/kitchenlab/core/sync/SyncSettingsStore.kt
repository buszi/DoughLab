package io.buszi.kitchenlab.core.sync

/** Remembers the [SyncSettings] of this phone. They aren't part of what is synced. */
interface SyncSettingsStore {
    /** Null if the user has no server. */
    fun load(): SyncSettings?

    fun save(settings: SyncSettings?)
}
