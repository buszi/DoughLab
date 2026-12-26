package io.buszi.kitchenlab.server.backup

import kage.Age
import kage.crypto.scrypt.ScryptIdentity
import kage.crypto.scrypt.ScryptRecipient
import kage.errors.CryptoException
import kage.errors.ParseException
import java.io.File
import java.io.IOException
import java.io.OutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.DigestOutputStream
import java.security.MessageDigest

/** Encrypts files in the open `age` format, so that its usual tool opens them too, with [key] as the passphrase. */
class CopyLock(key: String) {
    private val recipients = listOf(ScryptRecipient(key.toByteArray(), WORK_FACTOR))
    private val identities = listOf(ScryptIdentity(key.toByteArray()))

    /** Writes [plain] encrypted into [target], which appears or is replaced only once it was read back and is the same. */
    fun lock(plain: File, target: File) {
        target.parentFile.mkdirs()
        val unfinished = File(target.path + UNFINISHED)
        try {
            unfinished.outputStream().use { output ->
                plain.inputStream().use { Age.encryptReader(recipients, it).copyTo(output) }
                output.fd.sync()
            }
            val readBack = sha256().also { digest -> unlock(unfinished, DigestOutputStream(OutputStream.nullOutputStream(), digest)) }
            val original = sha256().also { digest -> plain.inputStream().use { it.copyTo(DigestOutputStream(OutputStream.nullOutputStream(), digest)) } }
            if (!MessageDigest.isEqual(readBack.digest(), original.digest())) throw IOException("${target.name} isn't the same after reading it back")
            Files.move(unfinished.toPath(), target.toPath(), StandardCopyOption.ATOMIC_MOVE)
        } finally {
            unfinished.delete()
        }
    }

    /**
     * Decrypts [locked] into [target] and closes it.
     *
     * @throws CannotUnlockException if it has another key or is damaged. Part of it may already be written by then.
     */
    fun unlock(locked: File, target: OutputStream) = target.use {
        reading(locked) { locked.inputStream().use { input -> Age.decryptStream(identities, input, target) } }
    }

    /** Reads only the start of [locked], so it says nothing about damage further on. */
    fun opens(locked: File): Boolean = try {
        reading(locked) { locked.inputStream().use { Age.decryptHeader(Age.extractHeader(it), identities) } }
        true
    } catch (_: CannotUnlockException) {
        false
    }

    private fun <T> reading(locked: File, block: () -> T): T = try {
        block()
    } catch (e: CryptoException) {
        throw CannotUnlockException(locked, e)
    } catch (e: ParseException) {
        throw CannotUnlockException(locked, e)
    }

    private fun sha256() = MessageDigest.getInstance("SHA-256")

    companion object {
        const val UNFINISHED = ".tmp"

        /**
         * Makes guessing a passphrase slow. The key is random and long, so it can't be guessed anyway, and more would only
         * cost time and memory for every photo.
         */
        private const val WORK_FACTOR = 10
    }
}
