package io.buszi.kitchenlab.feature.settings.sync.model

import io.buszi.kitchenlab.core.sync.SyncFailure
import io.buszi.kitchenlab.core.sync.SyncState

internal sealed interface SyncUiState {
    /**
     * No server yet.
     *
     * @property isAddressInvalid whether what was typed isn't an address.
     * @property failure why the last attempt to connect failed.
     */
    data class Disconnected(val isConnecting: Boolean = false, val isAddressInvalid: Boolean = false, val failure: SyncFailure? = null) : SyncUiState

    /** @property waitingCount null until it is known. */
    data class Connected(val sync: SyncState, val waitingCount: Int? = null) : SyncUiState
}
