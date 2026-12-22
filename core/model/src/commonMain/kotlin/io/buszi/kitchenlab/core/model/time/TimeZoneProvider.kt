package io.buszi.kitchenlab.core.model.time

import kotlinx.datetime.TimeZone

/** Asked on every use, because the user can travel while the app is open. */
fun interface TimeZoneProvider {
    fun current(): TimeZone
}
