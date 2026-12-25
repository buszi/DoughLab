package io.buszi.kitchenlab.log

import android.content.Context
import android.os.Build
import io.buszi.kitchenlab.BuildConfig
import java.io.IOException
import java.util.Date
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Reads what the app has logged, also before a crash. Android lets an app read only its own logs, without any permission. */
class LogReader(private val context: Context) {

    suspend fun read(): String = withContext(Dispatchers.IO) {
        val app = context.packageManager.getPackageInfo(context.packageName, 0)
        val header = """
            KitchenLab ${BuildConfig.VERSION_NAME}, installed ${Date(app.lastUpdateTime)}
            ${Build.MANUFACTURER} ${Build.MODEL}, Android ${Build.VERSION.RELEASE} (${Build.ID}), ${context.resources.configuration.locales[0]}
            Copied ${Date()}
        """.trimIndent()
        val logs = try {
            val process = ProcessBuilder(listOf("logcat", "-d", "-v", "time") + FILTERS).redirectErrorStream(true).start()
            process.inputStream.bufferedReader().use { it.readText() }
        } catch (e: IOException) {
            "Couldn't read the logs: $e"
        }
        "$header\n\n${logs.takeLast(MAX_LENGTH)}"
    }

    private companion object {
        /** The app's own tags with everything they log, and only warnings and errors from the rest. Koin repeats a warning hundreds of times. */
        val FILTERS = listOf("GeminiNanoTagJudge:V", "GeminiNanoAssistant:V", "PlanTool:V", "SyncWorker:V", "[Koin]:E", "*:W")

        /** The clipboard takes less than a megabyte. */
        const val MAX_LENGTH = 100_000
    }
}
