package io.buszi.doughlab.core.database

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import io.buszi.doughlab.core.database.dao.BakeNoteDao
import io.buszi.doughlab.core.database.dao.PlanDao
import io.buszi.doughlab.core.database.dao.ToppingSetDao
import io.buszi.doughlab.core.database.entity.BakeNoteEntity
import io.buszi.doughlab.core.database.entity.PlanIngredientEntity
import io.buszi.doughlab.core.database.entity.SavedPlanEntity
import io.buszi.doughlab.core.database.entity.ToppingSetEntity

@Database(
    entities = [SavedPlanEntity::class, PlanIngredientEntity::class, BakeNoteEntity::class, ToppingSetEntity::class],
    version = 4,
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun planDao(): PlanDao
    abstract fun bakeNoteDao(): BakeNoteDao
    abstract fun toppingSetDao(): ToppingSetDao
}
