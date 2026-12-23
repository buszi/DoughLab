package io.buszi.kitchenlab.core.database

import androidx.room3.DeleteTable
import androidx.room3.migration.AutoMigrationSpec

/** From version 2 on, only planned recipes have ticks. */
@DeleteTable(tableName = "recipe_check")
class RecipeChecksRemoval : AutoMigrationSpec
