package io.buszi.kitchenlab.core.sync

import android.content.Context
import androidx.core.content.edit
import kotlinx.serialization.json.Json
import org.koin.core.annotation.Provided
import org.koin.core.annotation.Single

/** Its file is left out of the cloud backup in `data_extraction_rules.xml`, so rename it in both. */
internal class AndroidSyncSettingsStore(context: Context) : SyncSettingsStore {
    private val preferences = context.getSharedPreferences("sync", Context.MODE_PRIVATE)
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    override fun load(): SyncSettings? {
        val text = preferences.getString(KEY_SETTINGS, null) ?: return null
        return try {
            json.decodeFromString(SyncSettings.serializer(), text)
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    override fun save(settings: SyncSettings?) = preferences.edit {
        if (settings == null) remove(KEY_SETTINGS) else putString(KEY_SETTINGS, json.encodeToString(SyncSettings.serializer(), settings))
    }

    private companion object {
        const val KEY_SETTINGS = "settings"
    }
}

@Single
internal fun syncSettingsStore(@Provided context: Context): SyncSettingsStore = AndroidSyncSettingsStore(context.applicationContext)
