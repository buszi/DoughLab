package io.buszi.kitchenlab.server.config

import java.security.MessageDigest
import java.security.SecureRandom

/** Keeps only the hash of a key. */
class SpaceKey(key: String) {
    private val hash = hash(key)

    /** Takes equally long for every wrong key, so that the time says nothing about the right one. */
    fun matches(key: String): Boolean = MessageDigest.isEqual(hash, hash(key))

    companion object {
        private fun hash(key: String) = MessageDigest.getInstance("SHA-256").digest(key.toByteArray())

        fun random(): String = ByteArray(32).also(SecureRandom()::nextBytes).toHexString()
    }
}
