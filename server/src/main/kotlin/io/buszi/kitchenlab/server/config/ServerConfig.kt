package io.buszi.kitchenlab.server.config

import java.io.File

/**
 * @property spaces the data of each key by its name. Another key under the same name opens the same data.
 * @property backupKey locks the copies of the data in [backupFolder]. Without it, none are made.
 */
class ServerConfig(
    val port: Int,
    val dataFolder: File,
    val spaces: Map<String, SpaceKey>,
    val backupFolder: File,
    val backupKey: String?,
) {

    companion object {
        /** @throws IllegalArgumentException if something is wrong, with a message for whoever runs the server. */
        fun from(environment: Map<String, String>) = ServerConfig(
            port = environment["KITCHENLAB_PORT"]?.let { requireNotNull(it.toIntOrNull()) { "KITCHENLAB_PORT must be a number" } } ?: 8080,
            dataFolder = File(environment["KITCHENLAB_DATA"] ?: "/data"),
            spaces = parseKeys(environment["KITCHENLAB_KEYS"].orEmpty()),
            backupFolder = File(environment["KITCHENLAB_BACKUPS"] ?: "/backups"),
            backupKey = environment["KITCHENLAB_BACKUP_KEY"]?.trim()?.takeIf { it.isNotEmpty() }?.also {
                require(it.length >= MIN_KEY_LENGTH) { "KITCHENLAB_BACKUP_KEY must have at least $MIN_KEY_LENGTH characters. Make one with: openssl rand -hex 32" }
            },
        )

        private fun parseKeys(text: String): Map<String, SpaceKey> {
            val entries = text.split(',').map { it.trim() }.filter { it.isNotEmpty() }
            require(entries.isNotEmpty()) { "Set KITCHENLAB_KEYS, for example to app:${SpaceKey.random()}" }
            val pairs = entries.map { entry ->
                val name = entry.substringBefore(':')
                val key = entry.substringAfter(':', "")
                require(NAME.matches(name)) { "Each of KITCHENLAB_KEYS must look like name:key, with a name of small letters, digits and dashes" }
                require(key.length >= MIN_KEY_LENGTH) { "The key of $name must have at least $MIN_KEY_LENGTH characters, for example ${SpaceKey.random()}" }
                name to key
            }
            require(pairs.distinctBy { it.first }.size == pairs.size) { "KITCHENLAB_KEYS has the same name twice" }
            require(pairs.distinctBy { it.second }.size == pairs.size) { "KITCHENLAB_KEYS has the same key twice" }
            return pairs.associate { (name, key) -> name to SpaceKey(key) }
        }

        private val NAME = Regex("[a-z0-9-]{1,32}")
        private const val MIN_KEY_LENGTH = 32
    }
}
