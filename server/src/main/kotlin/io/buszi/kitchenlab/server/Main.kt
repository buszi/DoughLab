package io.buszi.kitchenlab.server

import io.buszi.kitchenlab.server.config.ServerConfig
import io.buszi.kitchenlab.server.document.DocumentStore
import io.buszi.kitchenlab.server.photo.PhotoStore
import io.ktor.server.cio.CIO
import io.ktor.server.engine.embeddedServer
import java.io.File
import java.io.IOException
import java.sql.SQLException
import kotlin.system.exitProcess
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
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
    val documents = DocumentStore(File(config.dataFolder, "kitchenlab.db"), Clock.System)
    when {
        args.isEmpty() -> serve(config, documents)
        args.size == 1 && args[0] == "deleted" -> printDeleted(documents)
        args.size == 3 && args[0] == "restore" -> restore(documents, space = args[1], id = args[2])
        else -> fail("Commands: deleted | restore <name of the key> <id>")
    }
}

private fun serve(config: ServerConfig, documents: DocumentStore) {
    val photos = PhotoStore(File(config.dataFolder, "photos"))
    val cleanUp = CleanUp(documents, photos, config.spaces.keys, Clock.System)
    val log = LoggerFactory.getLogger("KitchenLab")
    embeddedServer(CIO, port = config.port) {
        syncApi(config.spaces, documents, photos)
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

private fun fail(message: String): Nothing {
    System.err.println(message)
    exitProcess(1)
}
