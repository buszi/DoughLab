package io.buszi.kitchenlab.core.model.time

import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import org.koin.core.annotation.Single

@Single
class SystemTimeZoneProvider : TimeZoneProvider {
    override fun current(): TimeZone = TimeZoneContext.System.currentTimeZone()
}
