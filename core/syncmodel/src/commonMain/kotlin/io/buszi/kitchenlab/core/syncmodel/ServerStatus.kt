package io.buszi.kitchenlab.core.syncmodel

import kotlinx.serialization.Serializable

/**
 * @property instanceId another one means that the server has lost its data, so everything must be sent again.
 * @property latestRevision if it is lower than one the device has seen, the server was restored from an old copy, and
 * everything must be sent again too.
 */
@Serializable
data class ServerStatus(val instanceId: String, val latestRevision: Long)
