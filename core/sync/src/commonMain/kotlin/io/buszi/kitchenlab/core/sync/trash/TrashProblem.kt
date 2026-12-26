package io.buszi.kitchenlab.core.sync.trash

import io.buszi.kitchenlab.core.sync.SyncFailure

/** Why something couldn't be done with an item of the trash. */
sealed interface TrashProblem {
    /** The user has another tag with this name now. */
    data object NameTaken : TrashProblem

    /** Neither the phone nor the server has it any longer. */
    data object Gone : TrashProblem

    data class Server(val reason: SyncFailure) : TrashProblem
}
