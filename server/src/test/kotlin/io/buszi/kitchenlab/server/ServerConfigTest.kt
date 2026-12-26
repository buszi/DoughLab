package io.buszi.kitchenlab.server

import io.buszi.kitchenlab.server.config.ServerConfig
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class ServerConfigTest {
    private val key = "k".repeat(32)
    private val otherKey = "o".repeat(32)

    @Test
    fun readsSeveralKeys() {
        val spaces = ServerConfig.from(mapOf("KITCHENLAB_KEYS" to "app:$key, test:$otherKey")).spaces
        assertEquals(setOf("app", "test"), spaces.keys)
        assertTrue(spaces.getValue("test").matches(otherKey))
    }

    @Test
    fun refusesMissingShortAndRepeatedKeys() {
        for (keys in listOf("", "app:short", key, "app:$key,app:$otherKey", "app:$key,test:$key", "../app:$key")) {
            assertFailsWith<IllegalArgumentException>(keys) { ServerConfig.from(mapOf("KITCHENLAB_KEYS" to keys)) }
        }
    }

    @Test
    fun makesCopiesOnlyWithALongKey() {
        fun keyFrom(text: String?) = ServerConfig.from(
            buildMap {
                put("KITCHENLAB_KEYS", "app:$key")
                text?.let { put("KITCHENLAB_BACKUP_KEY", it) }
            },
        ).backupKey
        assertEquals(null, keyFrom(null))
        assertEquals(null, keyFrom(" "))
        assertEquals(otherKey, keyFrom(otherKey))
        assertFailsWith<IllegalArgumentException> { keyFrom("short") }
    }
}
