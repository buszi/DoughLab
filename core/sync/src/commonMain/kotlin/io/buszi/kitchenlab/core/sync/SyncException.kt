package io.buszi.kitchenlab.core.sync

internal class SyncException(val reason: SyncFailure, cause: Throwable? = null) : Exception(reason.name, cause)
