package io.buszi.kitchenlab.core.database

import androidx.room3.RoomDatabaseConstructor

/** Room generates the `actual` for every target. */
@Suppress("KotlinNoActualForExpect")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}
