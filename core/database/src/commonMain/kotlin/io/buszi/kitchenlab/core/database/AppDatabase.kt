package io.buszi.kitchenlab.core.database

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import io.buszi.kitchenlab.core.database.dao.BakeNoteDao
import io.buszi.kitchenlab.core.database.dao.PlanDao
import io.buszi.kitchenlab.core.database.dao.RecipeDao
import io.buszi.kitchenlab.core.database.dao.ToppingSetDao
import io.buszi.kitchenlab.core.database.entity.BakeNoteEntity
import io.buszi.kitchenlab.core.database.entity.PlanIngredientEntity
import io.buszi.kitchenlab.core.database.entity.RecipeCheckEntity
import io.buszi.kitchenlab.core.database.entity.RecipeEntity
import io.buszi.kitchenlab.core.database.entity.SavedPlanEntity
import io.buszi.kitchenlab.core.database.entity.ToppingSetEntity

@Database(
    entities = [
        SavedPlanEntity::class,
        PlanIngredientEntity::class,
        BakeNoteEntity::class,
        ToppingSetEntity::class,
        RecipeEntity::class,
        RecipeCheckEntity::class,
    ],
    version = 1,
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun planDao(): PlanDao
    abstract fun bakeNoteDao(): BakeNoteDao
    abstract fun toppingSetDao(): ToppingSetDao
    abstract fun recipeDao(): RecipeDao
}
