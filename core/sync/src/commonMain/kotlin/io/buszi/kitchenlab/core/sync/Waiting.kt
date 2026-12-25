package io.buszi.kitchenlab.core.sync

/**
 * What a sync still has to do.
 *
 * @property changes items the server doesn't have yet in their current form.
 * @property photosToSend whose files the server doesn't have.
 * @property photosToGet whose files are on the server, but not on the phone, as after a restore.
 * @property needsWifi whether the photos have to wait, because the phone isn't on Wi-Fi without a data limit.
 */
data class Waiting(val changes: Int = 0, val photosToSend: Int = 0, val photosToGet: Int = 0, val needsWifi: Boolean = false) {
    val photos: Int get() = photosToSend + photosToGet
}
