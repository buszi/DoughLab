package io.buszi.kitchenlab.core.database

import io.buszi.kitchenlab.core.database.dao.PhotoDao
import io.buszi.kitchenlab.core.database.dao.PlanDao
import io.buszi.kitchenlab.core.database.dao.PlannedRecipeDao
import io.buszi.kitchenlab.core.database.dao.RecipeDao
import io.buszi.kitchenlab.core.database.dao.SyncDao
import io.buszi.kitchenlab.core.database.dao.TagDao
import io.buszi.kitchenlab.core.database.dao.ToppingSetDao
import io.buszi.kitchenlab.core.database.dao.TrashDao
import io.buszi.kitchenlab.core.model.ModelKoinModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module(includes = [ModelKoinModule::class])
@ComponentScan("io.buszi.kitchenlab.core.database")
class DatabaseKoinModule {
    @Single
    fun database(factory: DatabaseBuilderFactory): AppDatabase =
        factory.create()
            .setQueryCoroutineContext(Dispatchers.IO)
            .addCallback(BuiltInTagSeeder)
            .build()

    @Single
    fun planDao(database: AppDatabase): PlanDao = database.planDao()

    @Single
    fun toppingSetDao(database: AppDatabase): ToppingSetDao = database.toppingSetDao()

    @Single
    fun recipeDao(database: AppDatabase): RecipeDao = database.recipeDao()

    @Single
    fun plannedRecipeDao(database: AppDatabase): PlannedRecipeDao = database.plannedRecipeDao()

    @Single
    fun tagDao(database: AppDatabase): TagDao = database.tagDao()

    @Single
    fun photoDao(database: AppDatabase): PhotoDao = database.photoDao()

    @Single
    fun syncDao(database: AppDatabase): SyncDao = database.syncDao()

    @Single
    fun trashDao(database: AppDatabase): TrashDao = database.trashDao()
}
