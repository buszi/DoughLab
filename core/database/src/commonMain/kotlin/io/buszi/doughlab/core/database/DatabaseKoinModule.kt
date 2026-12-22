package io.buszi.doughlab.core.database

import io.buszi.doughlab.core.database.dao.BakeNoteDao
import io.buszi.doughlab.core.database.dao.PlanDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single
import kotlin.time.Clock

@Module
@ComponentScan("io.buszi.doughlab.core.database")
class DatabaseKoinModule {
    @Single
    fun database(factory: DatabaseBuilderFactory): AppDatabase =
        factory.create().setQueryCoroutineContext(Dispatchers.IO).build()

    @Single
    fun planDao(database: AppDatabase): PlanDao = database.planDao()

    @Single
    fun bakeNoteDao(database: AppDatabase): BakeNoteDao = database.bakeNoteDao()

    @Single
    fun clock(): Clock = Clock.System
}
