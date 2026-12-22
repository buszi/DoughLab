package io.buszi.kitchenlab.core.model.session

import kotlinx.coroutines.flow.StateFlow

/** Follows one plan at a time and shows it outside of the app. Survives restarts. Call from the main thread. */
interface FermentationSessionTracker {
    val activeSession: StateFlow<FermentationSession?>

    /** Replaces any running session. */
    fun start(session: FermentationSession)

    fun stop()
}
