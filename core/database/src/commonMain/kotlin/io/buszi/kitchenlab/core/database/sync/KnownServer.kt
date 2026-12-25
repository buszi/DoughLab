package io.buszi.kitchenlab.core.database.sync

/** @property instanceId null if nothing was synced yet. */
data class KnownServer(val deviceId: String, val instanceId: String?, val latestRevision: Long)
