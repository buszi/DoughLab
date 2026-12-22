package io.buszi.kitchenlab.core.database

import androidx.room3.RoomDatabase

/** Supplies the platform's file location and SQLite driver. */
expect class DatabaseBuilderFactory {
    fun create(): RoomDatabase.Builder<AppDatabase>
}
