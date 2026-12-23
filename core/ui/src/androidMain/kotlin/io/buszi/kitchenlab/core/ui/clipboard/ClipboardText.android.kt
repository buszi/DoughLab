package io.buszi.kitchenlab.core.ui.clipboard

import android.content.ClipData
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard

actual suspend fun Clipboard.readText(): String? {
    val clip = getClipEntry()?.clipData ?: return null
    return (0 until clip.itemCount).firstNotNullOfOrNull { clip.getItemAt(it).text?.toString() }
}

actual suspend fun Clipboard.writeText(text: String) = setClipEntry(ClipEntry(ClipData.newPlainText(null, text)))
