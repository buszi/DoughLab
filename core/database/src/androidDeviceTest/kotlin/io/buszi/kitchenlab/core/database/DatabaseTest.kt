package io.buszi.kitchenlab.core.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import kotlin.time.Clock
import org.junit.After
import org.junit.Before
import org.koin.android.ext.koin.androidContext
import org.koin.core.KoinApplication
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.koin.ksp.generated.module

/** Runs against the real Koin graph, database file and system SQLite. */
abstract class DatabaseTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    protected val clock = TestClock()
    protected lateinit var app: KoinApplication
    protected val database get() = app.koin.get<AppDatabase>()

    @Before
    fun open() {
        context.deleteDatabase("kitchenlab.db")
        start()
    }

    @After
    fun close() {
        stop()
        context.deleteDatabase("kitchenlab.db")
    }

    protected fun start() {
        app = koinApplication {
            androidContext(context)
            allowOverride(true)
            modules(DatabaseKoinModule().module, module { single<Clock> { clock } })
        }
    }

    protected fun stop() {
        database.close()
        app.close()
    }

    protected fun openFile(flags: Int): SQLiteDatabase =
        SQLiteDatabase.openDatabase(context.getDatabasePath("kitchenlab.db").path, null, flags)

    /** Reads the file directly, so rows hidden by the DAO queries are counted too. */
    protected fun rowCount(table: String): Long =
        openFile(SQLiteDatabase.OPEN_READONLY).use { db ->
            db.rawQuery("SELECT COUNT(*) FROM $table", null).use { it.moveToFirst(); it.getLong(0) }
        }
}
