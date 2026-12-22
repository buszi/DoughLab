package io.buszi.doughlab.core.database

import io.buszi.doughlab.core.database.dao.BakeNoteDao
import io.buszi.doughlab.core.database.dao.PlanDao
import io.buszi.doughlab.core.database.dao.RecipeDao
import io.buszi.doughlab.core.database.dao.ToppingSetDao
import io.buszi.doughlab.core.model.ModelKoinModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module(includes = [ModelKoinModule::class])
@ComponentScan("io.buszi.doughlab.core.database")
class DatabaseKoinModule {
    @Single
    fun database(factory: DatabaseBuilderFactory): AppDatabase =
        factory.create()
            .addMigrations(forgetPastBakeTimes, separateBakesFromPlans, turnChecklistsIntoShoppingLists, addRecipes)
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()

    @Single
    fun planDao(database: AppDatabase): PlanDao = database.planDao()

    @Single
    fun toppingSetDao(database: AppDatabase): ToppingSetDao = database.toppingSetDao()

    @Single
    fun recipeDao(database: AppDatabase): RecipeDao = database.recipeDao()

    @Single
    fun bakeNoteDao(database: AppDatabase): BakeNoteDao = database.bakeNoteDao()
}
