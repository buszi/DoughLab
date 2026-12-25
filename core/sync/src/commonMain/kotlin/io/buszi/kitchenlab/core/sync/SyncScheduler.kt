package io.buszi.kitchenlab.core.sync

/** Syncs in the background, also after the app was closed, once there is a network. */
interface SyncScheduler {
    /** In a few seconds. Another call starts the wait again, so many quick changes are sent together. */
    fun syncSoon()

    /** Once a day from now on, so that a problem with the server is noticed also if nothing changes. */
    fun syncDaily()

    /** For the files of photos, once the phone is on Wi-Fi. @param onAnyNetwork as soon as there is any network instead. */
    fun syncPhotos(onAnyNetwork: Boolean)

    fun cancel()
}
