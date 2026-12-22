package io.buszi.kitchenlab.core.model.update

import kotlinx.coroutines.flow.StateFlow

/** Finds newer versions of the app. Call from the main thread. */
interface AppUpdater {
    /** Null while the app is up to date, or when that isn't known. */
    val availableUpdate: StateFlow<AppUpdate?>

    /** Downloads the available update and opens the system's installer. */
    fun install()
}
