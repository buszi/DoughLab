package io.buszi.kitchenlab.timer

import android.content.Context
import androidx.core.content.edit
import io.buszi.kitchenlab.core.model.timer.KitchenTimers
import kotlinx.serialization.json.Json

/** Remembers the timers, so that they survive restarts of the app and the phone. */
class KitchenTimerStore(context: Context) {
    private val preferences = context.getSharedPreferences("kitchen_timers", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    fun load(): KitchenTimers {
        val text = preferences.getString(KEY_TIMERS, null) ?: return KitchenTimers()
        return try {
            json.decodeFromString(KitchenTimers.serializer(), text)
        } catch (_: IllegalArgumentException) {
            KitchenTimers()
        }
    }

    fun save(timers: KitchenTimers) = preferences.edit {
        putString(KEY_TIMERS, json.encodeToString(KitchenTimers.serializer(), timers))
    }

    private companion object {
        const val KEY_TIMERS = "timers"
    }
}
