package io.buszi.kitchenlab.feature.settings.trash.model

import io.buszi.kitchenlab.core.sync.SyncFailure
import io.buszi.kitchenlab.core.sync.trash.TrashProblem

/**
 * @property isLoading whether more may still come from the server.
 * @property isWorking whether something is being brought back or deleted.
 * @property failure why only what is on the phone is shown.
 * @property problem why the last thing the user wanted didn't work.
 */
internal data class TrashUiState(
    val items: List<TrashItemUi> = emptyList(),
    val hasServer: Boolean = false,
    val isLoading: Boolean = true,
    val isWorking: Boolean = false,
    val failure: SyncFailure? = null,
    val problem: TrashProblem? = null,
)
