package io.buszi.kitchenlab.core.database

import androidx.room3.DeleteTable
import androidx.room3.migration.AutoMigrationSpec

/** From version 4 on, a bake has its result in its own row. The app never wrote to this table. */
@DeleteTable(tableName = "bake_note")
class BakeNotesRemoval : AutoMigrationSpec
