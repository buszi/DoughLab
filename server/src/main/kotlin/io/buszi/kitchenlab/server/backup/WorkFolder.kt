package io.buszi.kitchenlab.server.backup

import java.io.File
import java.io.IOException

/** Runs [block] with an empty [folder] and deletes it afterwards. */
internal inline fun <T> withWorkFolder(folder: File, block: () -> T): T {
    if (!folder.deleteRecursively() || !folder.mkdirs()) throw IOException("Can't write to $folder")
    return try {
        block()
    } finally {
        folder.deleteRecursively()
    }
}
