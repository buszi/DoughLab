package io.buszi.kitchenlab.feature.settings.sync.model

import io.buszi.kitchenlab.core.sync.SyncFailure
import io.buszi.kitchenlab.core.sync.SyncState
import io.buszi.kitchenlab.core.sync.Waiting

internal sealed interface SyncUiState {
    /**
     * No server yet.
     *
     * @property isAddressInvalid whether what was typed isn't an address.
     * @property failure why the last attempt to connect failed.
     */
    data class Disconnected(val isConnecting: Boolean = false, val isAddressInvalid: Boolean = false, val failure: SyncFailure? = null) : SyncUiState

    /**
     * @property waiting nothing until it is known.
     * @property isCopyOverdue whether the server has stopped making its encrypted copies.
     */
    data class Connected(val sync: SyncState, val waiting: Waiting = Waiting(), val isCopyOverdue: Boolean = false) : SyncUiState
}
