package io.buszi.kitchenlab.core.database

import androidx.room3.AutoMigration
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import io.buszi.kitchenlab.core.database.dao.PhotoDao
import io.buszi.kitchenlab.core.database.dao.PlanDao
import io.buszi.kitchenlab.core.database.dao.PlannedRecipeDao
import io.buszi.kitchenlab.core.database.dao.RecipeDao
import io.buszi.kitchenlab.core.database.dao.SyncDao
import io.buszi.kitchenlab.core.database.dao.TagDao
import io.buszi.kitchenlab.core.database.dao.ToppingSetDao
import io.buszi.kitchenlab.core.database.dao.TrashDao
import io.buszi.kitchenlab.core.database.entity.PhotoEntity
import io.buszi.kitchenlab.core.database.entity.PlanIngredientEntity
import io.buszi.kitchenlab.core.database.entity.PlannedRecipeCheckEntity
import io.buszi.kitchenlab.core.database.entity.PlannedRecipeEntity
import io.buszi.kitchenlab.core.database.entity.RecipeEntity
import io.buszi.kitchenlab.core.database.entity.RecipeTagEntity
import io.buszi.kitchenlab.core.database.entity.SavedPlanEntity
import io.buszi.kitchenlab.core.database.entity.SyncPhotoEntity
import io.buszi.kitchenlab.core.database.entity.SyncServerEntity
import io.buszi.kitchenlab.core.database.entity.SyncStateEntity
import io.buszi.kitchenlab.core.database.entity.TagEntity
import io.buszi.kitchenlab.core.database.entity.ToppingSetEntity
import io.buszi.kitchenlab.core.database.entity.TrashEntity

@Database(
    entities = [
        SavedPlanEntity::class,
        PlanIngredientEntity::class,
        ToppingSetEntity::class,
        RecipeEntity::class,
        PlannedRecipeEntity::class,
        PlannedRecipeCheckEntity::class,
        TagEntity::class,
        RecipeTagEntity::class,
        PhotoEntity::class,
        SyncStateEntity::class,
        SyncServerEntity::class,
        SyncPhotoEntity::class,
        TrashEntity::class,
    ],
    version = 9,
    autoMigrations = [
        AutoMigration(from = 1, to = 2, spec = RecipeChecksRemoval::class),
        AutoMigration(from = 2, to = 3),
        AutoMigration(from = 3, to = 4, spec = BakeNotesRemoval::class),
        AutoMigration(from = 4, to = 5),
        AutoMigration(from = 5, to = 6),
        AutoMigration(from = 6, to = 7),
        AutoMigration(from = 7, to = 8),
        AutoMigration(from = 8, to = 9),
    ],
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun planDao(): PlanDao
    abstract fun toppingSetDao(): ToppingSetDao
    abstract fun recipeDao(): RecipeDao
    abstract fun plannedRecipeDao(): PlannedRecipeDao
    abstract fun tagDao(): TagDao
    abstract fun photoDao(): PhotoDao
    abstract fun syncDao(): SyncDao
    abstract fun trashDao(): TrashDao
}
