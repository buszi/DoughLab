package io.buszi.kitchenlab.core.math.dough

import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json

/** How every category stores its [DoughConfig] with a plan. */
object DoughConfigJson {
    /** Defaults are written out, so that changing them later doesn't change saved plans. */
    private val json = Json {
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    fun <C : DoughConfig> encode(serializer: KSerializer<C>, config: C): String = json.encodeToString(serializer, config)

    /** Null if [text] is damaged or holds values that are no longer allowed. */
    fun <C : DoughConfig> decode(serializer: KSerializer<C>, text: String): C? = try {
        json.decodeFromString(serializer, text)
    } catch (_: IllegalArgumentException) {
        null
    }
}
