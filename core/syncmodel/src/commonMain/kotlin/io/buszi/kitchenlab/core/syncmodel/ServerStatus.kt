package io.buszi.kitchenlab.core.syncmodel

import kotlinx.serialization.Serializable

/**
 * @property instanceId another one means that the server has lost its data, so everything must be sent again.
 * @property latestRevision if it is lower than one the device has seen, the server was restored from an old copy, and
 * everything must be sent again too.
 * @property lastCopyDate the day of the server's last encrypted copy, such as `2026-12-31`. Only in the answer to a
 * question about the status, and null if there is no copy or the server is too old to say.
 */
@Serializable
data class ServerStatus(val instanceId: String, val latestRevision: Long, val lastCopyDate: String? = null)
