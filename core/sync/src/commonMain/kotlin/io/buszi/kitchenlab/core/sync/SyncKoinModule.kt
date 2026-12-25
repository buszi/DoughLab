package io.buszi.kitchenlab.core.sync

import io.buszi.kitchenlab.core.database.DatabaseKoinModule
import io.ktor.client.HttpClient
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module(includes = [DatabaseKoinModule::class])
@ComponentScan("io.buszi.kitchenlab.core.sync")
class SyncKoinModule {
    /** With the only engine there is, the one of the platform. */
    @Single
    fun httpClient(): HttpClient = HttpClient()
}
