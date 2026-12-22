package io.buszi.kitchenlab.session

import android.content.Context
import androidx.core.content.edit
import io.buszi.kitchenlab.core.model.session.FermentationSession
import kotlinx.serialization.json.Json

/** Remembers the running session, so that it survives restarts of the app and the phone. */
class SessionStore(context: Context) {
    private val preferences = context.getSharedPreferences("fermentation_session", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    /** False once the user has swiped the Live Update away. */
    var isPinned: Boolean
        get() = preferences.getBoolean(KEY_PINNED, true)
        set(value) = preferences.edit { putBoolean(KEY_PINNED, value) }

    fun load(): FermentationSession? {
        val text = preferences.getString(KEY_SESSION, null) ?: return null
        return try {
            json.decodeFromString(FermentationSession.serializer(), text)
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    fun save(session: FermentationSession) = preferences.edit {
        putString(KEY_SESSION, json.encodeToString(FermentationSession.serializer(), session))
        putBoolean(KEY_PINNED, true)
    }

    fun clear() = preferences.edit { clear() }

    private companion object {
        const val KEY_SESSION = "session"
        const val KEY_PINNED = "pinned"
    }
}
