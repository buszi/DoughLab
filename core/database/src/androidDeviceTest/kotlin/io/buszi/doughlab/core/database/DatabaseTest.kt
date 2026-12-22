package io.buszi.doughlab.core.database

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
        context.deleteDatabase("doughlab.db")
        start()
    }

    @After
    fun close() {
        stop()
        context.deleteDatabase("doughlab.db")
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

    /**
     * The tables of every version so far still exist, so a new database without what was added later stands in
     * for an old one.
     */
    protected fun reopenAsVersion(version: Int) {
        stop()
        openFile(SQLiteDatabase.OPEN_READWRITE).use {
            it.execSQL("DROP TABLE recipe_check")
            it.execSQL("DROP TABLE recipe")
            if (version < 4) {
                it.execSQL("DROP TABLE topping_set")
                it.execSQL("ALTER TABLE saved_plan DROP COLUMN toppingsJson")
            }
            it.version = version
        }
        start()
    }

    protected fun openFile(flags: Int): SQLiteDatabase =
        SQLiteDatabase.openDatabase(context.getDatabasePath("doughlab.db").path, null, flags)

    /** Reads the file directly, so rows hidden by the DAO queries are counted too. */
    protected fun rowCount(table: String): Long =
        openFile(SQLiteDatabase.OPEN_READONLY).use { db ->
            db.rawQuery("SELECT COUNT(*) FROM $table", null).use { it.moveToFirst(); it.getLong(0) }
        }
}
