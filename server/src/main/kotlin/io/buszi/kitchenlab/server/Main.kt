package io.buszi.kitchenlab.server

import io.buszi.kitchenlab.server.backup.CopyFolder
import io.buszi.kitchenlab.server.backup.CopyLock
import io.buszi.kitchenlab.server.backup.DailyCopy
import io.buszi.kitchenlab.server.backup.Recovery
import io.buszi.kitchenlab.server.config.ServerConfig
import io.buszi.kitchenlab.server.document.DocumentStore
import io.buszi.kitchenlab.server.photo.PhotoStore
import io.ktor.server.cio.CIO
import io.ktor.server.engine.embeddedServer
import java.io.File
import java.io.IOException
import java.sql.SQLException
import java.time.LocalDate
import java.time.format.DateTimeParseException
import kotlin.system.exitProcess
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.slf4j.LoggerFactory

/** Without arguments, runs the server. The commands work while it is running. */
fun main(args: Array<String>) {
    val config = try {
        ServerConfig.from(System.getenv())
    } catch (e: IllegalArgumentException) {
        fail(e.message.orEmpty())
    }
    config.dataFolder.mkdirs()
    if (!config.dataFolder.canWrite()) fail("Can't write to the data folder ${config.dataFolder}")
    if (config.backupKey != null && !config.backupFolder.canWrite()) {
        fail("Can't write to the folder for the copies ${config.backupFolder}. Add it to the volumes in compose.yaml")
    }
    // Before anything opens the database, which would create an empty one.
    if (args.firstOrNull() == "recover" && args.size <= 2) return recover(config, date = args.getOrNull(1))
    val documents = DocumentStore(config.database, Clock.System)
    when {
        args.isEmpty() -> serve(config, documents)
        args.size == 1 && args[0] == "deleted" -> printDeleted(documents)
        args.size == 3 && args[0] == "restore" -> restore(documents, space = args[1], id = args[2])
        else -> fail("Commands: deleted | restore <name of the key> <id> | recover [date of the copy]")
    }
}

private fun serve(config: ServerConfig, documents: DocumentStore) {
    val photos = PhotoStore(config.photoFolder)
    val cleanUp = CleanUp(documents, photos, config.spaces.keys, Clock.System)
    val copies = config.copies
    val dailyCopy = copies?.let { DailyCopy(documents, photos, it, config.workFolder, Clock.System) }
    val log = LoggerFactory.getLogger("KitchenLab")
    if (dailyCopy == null) log.warn("Making no copies, because KITCHENLAB_BACKUP_KEY isn't set")
    embeddedServer(CIO, port = config.port) {
        syncApi(config.spaces, documents, photos, copies)
        launch {
            while (true) {
                try {
                    val (versions, files) = cleanUp.run()
                    log.info("Cleaned up $versions old versions and $files photos")
                } catch (e: SQLException) {
                    log.error("Couldn't clean up", e)
                } catch (e: IOException) {
                    log.error("Couldn't clean up", e)
                }
                delay(1.days)
            }
        }
        if (dailyCopy != null) launch {
            while (true) {
                try {
                    dailyCopy.run()?.let {
                        log.info("Made ${it.name} and copied ${it.copiedPhotos} photos, deleted ${it.deletedCopies} old copies and ${it.deletedPhotos} photos")
                    }
                } catch (e: SQLException) {
                    log.error("Couldn't make today's copy, so the old ones stay", e)
                } catch (e: IOException) {
                    log.error("Couldn't make today's copy, so the old ones stay", e)
                }
                // Tries again soon after a failure. It does nothing once today's copy is made.
                delay(1.hours)
            }
        }
    }.start(wait = true)
}

private fun printDeleted(documents: DocumentStore) = runBlocking {
    val items = documents.deletedItems()
    if (items.isEmpty()) println("Nothing deleted in the last ${CleanUp.KEPT_FOR.inWholeDays} days")
    for (item in items) println("${item.deletedAt}  ${item.space} ${item.id}  ${item.kind}  ${item.title.orEmpty()}")
}

private fun restore(documents: DocumentStore, space: String, id: String) = runBlocking {
    val restored = documents.restore(space, id)
    if (restored.isEmpty()) fail("Nothing to bring back with this id")
    println("Brought back: ${restored.joinToString()}")
}

private fun recover(config: ServerConfig, date: String?) = runBlocking {
    val copies = config.copies ?: fail("Set KITCHENLAB_BACKUP_KEY to the key the copies were made with")
    try {
        val day = date?.let(LocalDate::parse)
        val result = Recovery(copies, config.database, config.photoFolder, config.workFolder).run(day)
        println("Filled the server from ${result.name} with ${result.photos} photos")
        if (result.missingPhotos > 0) println("${result.missingPhotos} photos had no copy that opens. The phone sends those it still has")
    } catch (_: DateTimeParseException) {
        fail("The date must look like 2026-12-31")
    } catch (e: IOException) {
        fail(e.message.orEmpty())
    }
}

private val ServerConfig.database get() = File(dataFolder, "kitchenlab.db")
private val ServerConfig.photoFolder get() = File(dataFolder, "photos")

/** On the same disk as the data, so that files can be moved, and never where the copies are. */
private val ServerConfig.workFolder get() = File(dataFolder, "copying")
private val ServerConfig.copies get() = backupKey?.let { CopyFolder(backupFolder, CopyLock(it)) }

private fun fail(message: String): Nothing {
    System.err.println(message)
    exitProcess(1)
}
