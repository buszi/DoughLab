package io.buszi.kitchenlab.core.database

import android.content.Context
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver
import org.koin.core.annotation.Provided
import org.koin.core.annotation.Single

/** Uses the SQLite built into Android, so no native library ships with the app. */
actual class DatabaseBuilderFactory(private val context: Context) {
    actual fun create(): RoomDatabase.Builder<AppDatabase> = Room.databaseBuilder<AppDatabase>(
        context = context.applicationContext,
        name = context.applicationContext.getDatabasePath(DATABASE_NAME).absolutePath,
    ).setDriver(AndroidSQLiteDriver())

    private companion object {
        const val DATABASE_NAME = "kitchenlab.db"
    }
}

/** Koin ignores annotations on `actual` classes without reporting it, hence a function. */
@Single
internal fun databaseBuilderFactory(@Provided context: Context) = DatabaseBuilderFactory(context)
