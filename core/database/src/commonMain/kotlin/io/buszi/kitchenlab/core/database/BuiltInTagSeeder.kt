package io.buszi.kitchenlab.core.database

import androidx.room3.RoomDatabase
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import io.buszi.kitchenlab.core.recipe.model.BuiltInTag

/**
 * Adds the built-in tags that are missing whenever the database is opened. That covers new installations, databases of
 * older versions and tags that a later version adds.
 */
internal object BuiltInTagSeeder : RoomDatabase.Callback() {
    override suspend fun onOpen(connection: SQLiteConnection) {
        val rows = BuiltInTag.entries.joinToString { "('${it.key}', '${it.key}', NULL, '${it.group.name}', 0)" }
        connection.execSQL("INSERT OR IGNORE INTO tag (id, builtInKey, name, tagGroup, createdAtEpochMillis) VALUES $rows")
    }
}
