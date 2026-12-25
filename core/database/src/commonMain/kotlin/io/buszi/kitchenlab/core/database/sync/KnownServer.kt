package io.buszi.kitchenlab.core.database.sync

/**
 * @property instanceId null if nothing was synced yet.
 * @property pulledRevision up to which its changes are on the phone.
 */
data class KnownServer(val deviceId: String, val instanceId: String?, val latestRevision: Long, val pulledRevision: Long)
