package io.buszi.doughlab.core.database

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

/**
 * Every plan used to be saved with a bake time, while now one means that the plan is being baked. Times
 * still ahead are kept, because their timer may be running.
 */
internal val forgetPastBakeTimes = object : Migration(1, 2) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            """
            UPDATE saved_plan SET targetBakeEpochMillis = NULL
            WHERE targetBakeEpochMillis <= CAST(strftime('%s', 'now') AS INTEGER) * 1000
            """.trimIndent(),
        )
    }
}
